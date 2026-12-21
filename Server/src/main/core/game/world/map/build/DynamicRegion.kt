package core.game.world.map.build

import content.global.skill.summoning.familiar.Familiar
import core.api.queueScript
import core.api.restartScript
import core.api.stopExecuting
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.link.music.MusicZone
import core.game.node.item.GroundItemManager
import core.game.world.map.Location
import core.game.world.map.Location.Companion.create
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager.addRegion
import core.game.world.map.RegionManager.forId
import core.game.world.map.RegionManager.move
import core.game.world.map.Rotation
import core.game.world.map.zone.RegionZone
import core.game.world.map.zone.ZoneBorders
import core.game.world.map.zone.impl.MultiwayCombatZone

/**
 * Represents a dynamically constructed region.
 */
class DynamicRegion(override val regionId: Int, x: Int, y: Int): Region(x, y) {
    /**
     * The zone borders.
     */
    var borders: ZoneBorders? = null

    /**
     * If the dynamic region is a multiway combat zone.
     */
    var isMulticombat: Boolean = false

    /**
     * If the region is permanent.
     */
    var isPermanent: Boolean = false

    /**
     * An array of linked regions.
     */
    private var linked: List<DynamicRegion> = listOf()

    /**
     * The parent region (used for linking regions).
     */
    var parent: DynamicRegion? = null
        private set

    /**
     * The NPCs present in this region.
     */
    var npcs: ArrayList<NPC> = ArrayList(10)

    /**
     * Any non-standard scenegraph anchor for this region.
     */
    var sceneAnchor: Location? = null

    /**
     * Constructs a new `DynamicRegion` `Object`.
     * @param regionId The region id of the region to copy.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    init {
        // Reset any stale flags at this region's chunk coordinates
        for (chunkX in 0 until RegionChunk.SIZE) {
            for (chunkY in 0 until RegionChunk.SIZE) {
                for (cz in 0 until PLANES) {
                    val chunk = chunks[chunkX][chunkY][cz] ?: continue
                    for (chunkOffsetX in 0 until SIZE / RegionChunk.SIZE) {
                        for (chunkOffsetY in 0 until SIZE / RegionChunk.SIZE) {
                            chunk.clippingFlags.invalidateFlag(chunkOffsetX, chunkOffsetY)
                            chunk.projectileFlags.clearFlag(chunkOffsetX, chunkOffsetY)
                        }
                    }
                }
            }
        }
    }

    constructor(borders: ZoneBorders) : this(-1, borders.southWestX shr 6, borders.southWestY shr 6) {
        this.borders = borders
        addRegion(id, this)
    }

    /**
     * Links regions with this region as parent region.
     * @param regions The regions to link.
     * @warning This region will be flagged as active!
     */
    fun link(regions: List<DynamicRegion>) {
        for (r in regions) {
            r.parent = this
        }
        linked = regions
        flagActive()
    }

    /**
     * Toggles the multiway combat flag.
     */
    fun toggleMulticombat() {
        if (isMulticombat) {
            val it = regionZones.iterator()
            while (it.hasNext()) {
                if (it.next()!!.zone === MultiwayCombatZone.getInstance()) {
                    it.remove()
                }
            }
            isMulticombat = false
            return
        }
        regionZones.add(RegionZone(MultiwayCombatZone.getInstance(), borders))
        isMulticombat = true
    }

    /**
     * Sets the music id for this region.
     * @param musicId The music id.
     */
    fun setMusicId(musicId: Int) {
        musicZones.add(MusicZone(musicId, borders))
    }

    /**
     * Replaces a region chunk.
     * Note: this does not copy over players or NPCs. It should be obvious why we don't clone players into the target
     * region. For NPCs, the issue is that some cutscenes (e.g. the Goblin Diplomacy changing booth scene) copy from the
     * live overworld, so if we would copy over NPCs, this would also copy live players' kittens, random events, etc.
     * into the cutscene.
     * @param z The plane.
     * @param x The x-coordinate of the chunk. (0-7)
     * @param y The y-coordinate of the chunk. (0-7)
     * @param replacement The destination chunk to replace into.
     * @param source The source chunk to replace from.
     */
    fun replaceChunk(z: Int, x: Int, y: Int, replacement: RegionChunk, source: RegionChunk) {
        load(this)
        val old = chunks[x][y][z]
        chunks[x][y][z] = replacement
        replacement.currentBase = baseLocation.transform(x shl 3, y shl 3, z)
        replacement.rebaseClippingFlags()
        replacement.rebuildClippingFlags(source)
        // NOTE: cross-chunk clipping (e.g. doors on a chunk edge) is written to the shared flag storage by absolute
        // coordinates, so it survives later replacements within this region. Writes into a neighboring region that
        // has not been created yet (multi-region create()) are still lost; deferring object flagging until all regions
        // exist would fix that.
        source.referenceObjects.map { it.toScenery(replacement.currentBase) }.forEach {
            LandscapeParser.flagScenery(replacement, it.location.chunkOffsetX, it.location.chunkOffsetY, it, true)
        }
        old?.clear()
    }

    override fun flagInactive(force: Boolean): Boolean {
        if (!isPermanent) {
            if (parent != null && parent!!.isActive) {
                parent!!.checkInactive()
                return false
            }
            if (!linked.isEmpty()) {
                for (r in linked) {
                    if (!r.isInactive(false)) {
                        return false
                    }
                }
            }
            if (!super.flagInactive(force)) {
                return false
            }
            for (x in 0 until RegionChunk.SIZE) {
                for (y in 0 until RegionChunk.SIZE) {
                    for (z in 0 until PLANES) {
                        val chunk = chunks[x][y][z] ?: continue
                        for (npc in chunk.npcs.toList()) {
                            if (npc is Familiar) {
                                val locOwner = npc.owner.location
                                npc.isInvisible = true
                                move(npc, npc.location, locOwner)
                                npc.location = locOwner
                                queueScript(npc, 0, QueueStrength.STRONG, false) { _ ->
                                    if (npc.call()) {
                                        npc.walkingQueue.update()
                                        return@queueScript stopExecuting(npc)
                                    }
                                    return@queueScript restartScript(npc)
                                }
                            } else {
                                npc.clear()
                            }
                        }
                        chunk.items.toList().forEach { GroundItemManager.destroy(it) }
                    }
                }
            }
            if (parent == null || parent!!.borders !== borders) {
                /**
                 * A linked region skips release only when it shares its parent's reservation. When the parent tears
                 * itself down from inactivity, it will also tear down its children through flagInactive(force), which
                 * also removes the child's reservation.
                 */
                RESERVED_AREAS.remove(borders)
            }
            if (isMulticombat) {
                toggleMulticombat()
            }
            val allLinkedInactive = linked.isEmpty() || linked.none { it.flagInactive(force) }
            return allLinkedInactive
        } else {
            return true
        }
    }

    fun clear() {
        for (n in npcs) {
            n.clear()
        }
        npcs.clear()
    }

    companion object {
        /**
         * The reserved areas.
         */
        private val RESERVED_AREAS: MutableList<ZoneBorders> = ArrayList(20)

        /**
         * Creates a dynamic region copy of the region id.
         * @param regionId The region id.
         * @return The dynamic region.
         */
        @JvmStatic
        fun create(regionId: Int): DynamicRegion {
            val x = (regionId shr 8) shl 6
            val y = (regionId and 0xFF) shl 6
            return create(ZoneBorders(x, y, x + SIZE, y + SIZE))[0]
        }

        /**
         * Creates a dynamic region copy of two regions and everything in between.
         * @param regionOne The first region.
         * @param regionTwo The second/last region.
         * @return The new region.
         */
        fun create(regionOne: Int, regionTwo: Int): DynamicRegion {
            val x = (regionOne shr 8) shl 6
            val y = (regionOne and 0xFF) shl 6
            val x1 = (regionTwo shr 8) shl 6
            val y1 = (regionTwo and 0xFF) shl 6
            return create(ZoneBorders(x, y, x1 + SIZE, y1 + SIZE))[0]
        }

        /**
         * Copies the zone into a new dynamic region.
         * @param copy The zone to copy.
         * @return The dynamic region.
         */
        @JvmStatic
        fun create(copy: ZoneBorders): Array<DynamicRegion> {
            // Region grid bounds [baseX, endX), [baseY, endY) in 64x64 blocks.
            // E.g: [1, 2),[3, 4) covers 1 region = 64x64 squares.
            val baseX = copy.southWestX shr 6
            val baseY = copy.southWestY shr 6
            val endX = copy.northEastX + 63 shr 6
            val endY = copy.northEastY + 63 shr 6
            // RESERVED_AREAS must always be in blocks of 64x64 region size
            val border = reserveArea((endX - baseX) shl 3, (endY - baseY) shl 3)
            val l = create(border.southWestX, border.southWestY, 0)
            val regions: MutableList<DynamicRegion> = ArrayList(20)
            for (x in baseX until endX) {
                for (y in baseY until endY) {
                    val regionId = x shl 8 or y
                    val loc = l.transform((x - baseX) shl 6, (y - baseY) shl 6, 0)
                    val dest: DynamicRegion = copy(regionId, loc, copy)
                    dest.borders = border
                    regions.add(dest)
                }
            }
            if (regions.size > 1) {
                regions[0].link(regions.subList(1, regions.size).toList())
            }
            return regions.toTypedArray<DynamicRegion>()
        }

        /**
         * Finds and reserves borders for a new dynamic region area.
         * @param sizeX The x-size of the region (in chunks).
         * @param sizeY The y-size of the region (in chunks).
         * @return The zone borders.
         */
        fun reserveArea(sizeX: Int, sizeY: Int): ZoneBorders {
            val borders: ZoneBorders = findZoneBorders(sizeX, sizeY)
            RESERVED_AREAS.add(borders)
            return borders
        }

        /**
         * Finds free borders for a new dynamic region area.
         * @param sizeX The x-size of the region (in chunks).
         * @param sizeY The y-size of the region (in chunks).
         * @return The zone borders.
         */
        fun findZoneBorders(sizeX: Int, sizeY: Int): ZoneBorders {
            var x = 0
            var y = 0
            var count = 0
            var width = (sizeX shr 3) shl 6
            var height = (sizeY shr 3) shl 6
            if (width < SIZE) {
                width = SIZE
            }
            if (height < SIZE) {
                height = SIZE
            }
            while (true) {
                val endX = x + width
                val endY = y + height
                var reserved = false
                for (b in RESERVED_AREAS) {
                    if (b.insideBorder(x, y) || b.insideBorder(endX, endY) || b.insideBorder(x, endY) || b.insideBorder(endX, y)) {
                        reserved = true
                        break
                    }
                }
                if (!reserved) {
                    return ZoneBorders(x, y, endX, endY)
                }
                if (++count % 15 == 0) {
                    y += SIZE
                    x = 0
                } else {
                    x += SIZE
                }
            }
        }

        /**
         * Copies (but does not initialize) a region.
         * @param regionId The id of the region to copy.
         * @param to The location to copy the region to.
         * @return The `DynamicRegion` object.
         */
        fun copy(regionId: Int, to: Location, bounds: ZoneBorders): DynamicRegion {
            val regionX = ((regionId shr 8) and 0xFF) shl 6
            val regionY = (regionId and 0xFF) shl 6
            val region = DynamicRegion(regionId, to.regionX shr 3, to.regionY shr 3)
            addRegion(region.id, region)
            load(region)
            val base = forId(regionId)
            load(base)
            for (offsetX in 0 until SIZE/RegionChunk.SIZE) {
                for (offsetY in 0 until SIZE/RegionChunk.SIZE) {
                    val x = regionX + (offsetX shl 3)
                    val y = regionY + (offsetY shl 3)
                    for (plane in 0 until PLANES) {
                        // Check if this specific 8x8 chunk falls within the requested copy borders (non-inclusive max)
                        val withinBounds = x >= bounds.southWestX && x < bounds.northEastX && y >= bounds.southWestY && y < bounds.northEastY
                        val source = base.chunks[offsetX][offsetY][plane] // Get the existing chunk to be our new chunk
                        if (source == null || !withinBounds) { // If there is no chunk, or is not within bounds, create an empty chunk
                            val placeholder = RegionChunk(create(0, 0, plane), Rotation.NORTH)
                            placeholder.currentBase = region.baseLocation.transform(offsetX shl 3, offsetY shl 3, plane)
                            placeholder.rebaseClippingFlags()
                            region.chunks[offsetX][offsetY][plane] = placeholder
                        } else {
                            val dest = RegionChunk(source.base, source.rotation)
                            region.replaceChunk(plane, offsetX, offsetY, dest, source)
                            dest.rotation = Rotation.NORTH
                            dest.base = create(x, y, plane)
                        }
                    }
                }
            }
            return region
        }
    }
}
