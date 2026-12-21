package core.game.world.map

import core.api.getAttribute
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.GroundItem
import core.game.node.item.Item
import core.game.node.scenery.MiniScenery
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager.forId
import core.game.world.map.RegionManager.getClippingFlag
import core.game.world.map.Rotation.Companion.addRotation
import core.game.world.map.build.ChunkFlags
import core.game.world.map.build.LandscapeParser
import core.game.world.update.ChunkDirtyListener
import core.game.world.update.flag.UpdateFlag
import core.game.world.update.flag.ViewRecord
import core.game.world.update.flag.chunk.ItemUpdateFlag
import core.game.world.update.flag.chunk.ObjectUpdateFlag
import core.net.packet.out.UpdateAreaPosition
import org.rs09.consts.Items
import kotlin.collections.forEach

/**
 * Represents a region chunk.
 */
class RegionChunk(var base: Location, var rotation: Rotation = Rotation.NORTH) {
    /** The current base location. */
    var currentBase: Location = base
    /** The parent region. */
    val region: Region get() = forId(currentBase.regionId)
    /** The players on this chunk. */
    var players: MutableList<Player> = ArrayList()
        private set
    /** The NPCs on this chunk. */
    var npcs: MutableList<NPC> = ArrayList()
        private set
    /** The items in this chunk. */
    var items: ArrayList<GroundItem> = ArrayList()
    /**
     * The cached objects in this chunk. Only used as a reference, do not act on these unless you are the landscape-
     * parsing code.
     * The game protocol requires us to send separate updates for dynamically added scenery and dynamically
     * removed scenery. We implement this by maintaining three lists: one of reference scenery, which contains the
     * default state obtained from the cache, and two of live sceneries, which is the actual current state of the
     * sceneries on a chunk. This means that during landscape-parsing (and, crucially, only then), we need to add
     * objects to both the reference list and the relevant dynamic list. All object interactions in the game, however,
     * only use the dynamic list (hence why that is just called 'objects').
     */
    var referenceObjects: ArrayList<MiniScenery> = ArrayList()
    /** The noninteractable live objects in this chunk. */
    var staticObjects: ArrayList<MiniScenery> = ArrayList()
    /** The interactable live objects in this chunk. */
    var objects: ArrayList<Scenery> = ArrayList()
    /** The chunk clipping flags. */
    var clippingFlags: ChunkFlags
    /** The chunk projectile flags. */
    var projectileFlags: ChunkFlags
    /** The ephemeral update flags. These are processed and then cleared every tick. */
    val updateFlags: MutableList<UpdateFlag<*>> = ArrayList()

    init {
        clippingFlags = ChunkFlags(base.x, base.y, base.z)
        projectileFlags = ChunkFlags(base.x, base.y, base.z, true)
    }

    /**
     * Adds MiniScenery to the static object list.
     * @param obj The object to add.
     */
    fun add(obj: MiniScenery) {
        staticObjects.add(obj)
        val flag = ObjectUpdateFlag(obj.toScenery(currentBase), false)
        flagUpdate(flag)
    }

    /**
     * Adds scenery to the dynamic object list.
     * @param obj The object to add.
     */
    fun add(obj: Scenery) {
        objects.add(obj)
        obj.isRenderable = true
        obj.isActive = true
        val flag = ObjectUpdateFlag(obj, false)
        flagUpdate(flag)
    }

    /**
     * Adds scenery to the reference and dynamic object lists. You never want this unless you are the landscape-parsing
     * code.
     * @param obj The object to add.
     */
    fun addRefDyn(obj: Scenery) {
        /**
         * If we already have the object, bail. Yes, this would only happen if the cache has an illegally, unsupported
         * by the authentic engine, duplicate copy of a same-layered tile. Well, guess what, go pay a visit to the POH
         * oubliette template room and take a look at the building tiles using a suitably-modified version of ::objects.
         */
        if (referenceObjects.any { obj.location.chunkOffsetX == it.chunkOffsetX && obj.location.chunkOffsetY == it.chunkOffsetY && obj.layer == it.layer }) {
            return
        }
        referenceObjects.add(obj.toMiniScenery())
        if (obj.definition.getChildObject(null).hasActions()) {
            objects.add(obj.transform(obj.id)) // copy so that active/renderable flags don't synchronize across multiple copies of e.g. a POH
        } else {
            staticObjects.add(obj.toMiniScenery())
        }
    }

    /**
     * Adds an NPC to this chunk.
     * @param npc The NPC to add.
     */
    fun add(npc: NPC) {
        npcs.add(npc)
    }

    /**
     * Adds a player to this chunk.
     * @param player The player.
     */
    fun addPlayer(player: Player) {
        players.add(player)
        currentBase.region.flagActive()
    }

    /**
     * Adds an item to this region.
     * @param item The item.
     */
    fun add(item: GroundItem) {
        items.add(item)
        flagUpdate(ItemUpdateFlag(item, ItemUpdateFlag.CONSTRUCT_TYPE))
    }

    /** Clears the region chunk. Does not clear items because nothing would put them back when the region is reloaded.
     * This is fine because ground items expire naturally if they need to. */
    fun clear() {
        updateFlags.clear()
        referenceObjects.clear()
        staticObjects.clear()
        objects.clear()
    }

    val ATTRIBUTE_CHUNK_DRAW = "chunkdraw"
    val ATTRIBUTE_REGION_DRAW = "regiondraw"
    val ATTRIBUTE_CLIPPING_DRAW = "clippingdraw"
    fun visibleItems(player: Player): List<GroundItem> {
        val drawList = items.toMutableList()
        if (getAttribute(player, ATTRIBUTE_CHUNK_DRAW, false)) {
            val l = currentBase
            for (x in 0 until SIZE) {
                for (y in 0 until SIZE) {
                    var add = false
                    if (y == 0 || y == SIZE - 1) {
                        add = true
                    }
                    else if (x == 0 || x == SIZE - 1) {
                        add = true
                    }
                    if (add) {
                        drawList.add(GroundItem(Item(Items.ABYSSAL_WHIP_13444), l.transform(x, y, 0), player))
                    }
                }
            }
        }
        if (getAttribute(player, ATTRIBUTE_REGION_DRAW, false)) {
            val l = currentBase
            val localX = l.localX
            val localY = l.localY
            for (x in 0 until SIZE) {
                for (y in 0 until SIZE) {
                    var add = false
                    if (localY == 0 || localY == 56) {
                        if (localY == 0 && y == 0) {
                            add = true
                        } else if (localY == 56 && y == SIZE - 1) {
                            add = true
                        }
                    }
                    if (localX == 0 || localX == 56) {
                        if (localX == 0 && x == 0) {
                            add = true
                        } else if (localX == 56 && x == SIZE - 1) {
                            add = true
                        }
                    }
                    if (add) {
                        drawList.add(GroundItem(Item(Items.ABYSSAL_WHIP_13444), l.transform(x, y, 0), player))
                    }
                }
            }
        }
        if (getAttribute(player, ATTRIBUTE_CLIPPING_DRAW, false)) {
            val l = currentBase
            for (x in 0 until SIZE) {
                for (y in 0 until SIZE) {
                    val flag = getClippingFlag(l.z, l.x + x, l.y + y)
                    if (flag > 0) {
                        drawList.add(GroundItem(Item(flag), l.transform(x, y, 0), player))
                    }
                }
            }
        }
        return drawList.filter { it.isActive && it.location != null && (!it.isPrivate || it.droppedBy(player)) }
    }

    /**
     * Registers an update flag that is consumed at the end of the tick.
     * @param flag The flag.
     */
    fun flagUpdate(flag: UpdateFlag<*>) {
        updateFlags.add(flag)
        dirtyListener.onFlagged(this)
    }

    /**
     * Rebuilds the clipping flags based on those of a source chunk (used when a chunk is being replaced).
     * @param from The region plane to get the new clipping flags from.
     */
    fun rebuildClippingFlags(from: RegionChunk) {
        for (x in 0 until SIZE) {
            for (y in 0 until SIZE) {
                // Import the landscape flags from the template chunk to the new chunk
                clippingFlags.landscape[x][y] = from.clippingFlags.landscape[x][y]
                projectileFlags.landscape[x][y] = from.projectileFlags.landscape[x][y]
            }
        }
    }

    /**
     * Removes an NPC from this chunk.
     * @param npc The NPC.
     */
    fun remove(npc: NPC?) {
        npcs.remove(npc)
    }

    /**
     * Removes an item from this chunk.
     * @param item The ground item.
     */
    fun remove(item: GroundItem) {
        if (!items.remove(item)) {
            return
        }
        flagUpdate(ItemUpdateFlag(item, ItemUpdateFlag.REMOVE_TYPE))
    }

    /**
     * Removes a player from this chunk.
     * @param player The player.
     */
    fun removePlayer(player: Player?) {
        players.remove(player)
        currentBase.region.checkInactive()
    }

    /** Prepares new clipping flags against the chunk's current base; used when copying the chunk into a dynamic region. */
    fun rebaseClippingFlags() {
        clippingFlags = ChunkFlags(currentBase.x, currentBase.y, currentBase.z)
        projectileFlags = ChunkFlags(currentBase.x, currentBase.y, currentBase.z, true)
    }

    /**
     * Rotates the chunk.
     * @param target The target rotation.
     */
    fun rotate(target: Rotation) {
        fun rotateObject(obj: Scenery): Scenery {
            val oldX = obj.location.chunkOffsetX
            val oldY = obj.location.chunkOffsetY
            val pos: IntArray = getRotatedPosition(oldX, oldY, obj.definition.getSizeX(), obj.definition.getSizeY(), obj.rotation, rotation)
            val newX = pos[0]
            val newY = pos[1]
            val obj = obj.transform(obj.id, addRotation(obj.rotation, rotation.ordinal), obj.location.transform(newX - oldX, newY - oldY, 0))
            return obj
        }
        fun rotateObject(obj: MiniScenery) = rotateObject(obj.toScenery(currentBase)).toMiniScenery()

        // Unflag old clipping
        fun unflag(obj: Scenery) = LandscapeParser.flagLandscape(this, obj.location.chunkOffsetX, obj.location.chunkOffsetY, obj, false)
        objects.forEach { unflag(it) }
        staticObjects.forEach { unflag(it.toScenery(currentBase)) }

        /**
         * Rotate the zone. If you are like me, you may be wondering why we are also rotating the reference object list.
         * You may be wondering how that is legal, because the reference object list is holy doctrine given by the cache
         * and something that the client therefore expects to never change. You may think, like I once did, that room
         * "rotation" doesn't really exist, and that it is just a convenient shorthand for "the room stays in place,
         * but we remove all the objects (including the walls) and put them back in a different spot with a different
         * orientation". Well, dear reader, for static chunks, you would be entirely correct. However, for chunks inside
         * a _dynamic_ region, rotation is in fact a real property, that we transmit to the client and that it very much
         * does understand. Consult BuildDynamicScene.java (which, as the name implies, is only used for _dynamic_
         * regions) if you require further reassurance of this fact.
         */
        rotation = target
        referenceObjects = referenceObjects.mapTo(ArrayList()) { rotateObject(it) }
        staticObjects = staticObjects.mapTo(ArrayList()) { rotateObject(it) }
        objects = objects.mapTo(ArrayList()) { rotateObject(it) }

        // Reflag clipping at the new positions
        fun reflag(obj: Scenery) = LandscapeParser.flagLandscape(this, obj.location.chunkOffsetX, obj.location.chunkOffsetY, obj, true)
        objects.forEach { reflag(it) }
        staticObjects.forEach { reflag(it.toScenery(currentBase)) }
    }

    /**
     * Synchronizes the region chunk for newly-arriving players, diffing the current state against a player's view record.
     * @param player The player.
     */
    fun synchronize(player: Player, record: ViewRecord) {
        val buffer = UpdateAreaPosition.getChunkUpdateBuffer(player, currentBase)
        val currentLocs   = HashSet(objects.map { it.toMiniScenery() } + staticObjects)
        val currentItems  = HashSet(visibleItems(player))
        val recordedLocs  = HashSet(record.objects)
        val recordedItems = HashSet(record.items)

        val removedLocs  = recordedLocs.filter { it !in currentLocs }
        val addedObjects = currentLocs.filter  { it !in recordedLocs }
        removedLocs.map  { ObjectUpdateFlag(it.toScenery(currentBase), true) }.forEach { it.writeDynamic(buffer, player) }
        addedObjects.map { ObjectUpdateFlag(it.toScenery(currentBase), false) }.forEach { it.writeDynamic(buffer, player) }

        val removedItems  = recordedItems.filter { it !in currentItems }
        val addedItems    = currentItems.filter  { it !in recordedItems }
        removedItems.forEach { ItemUpdateFlag(it, ItemUpdateFlag.REMOVE_TYPE).writeDynamic(buffer, player) }
        addedItems.forEach   { ItemUpdateFlag(it, ItemUpdateFlag.CONSTRUCT_TYPE).writeDynamic(buffer, player) }

        /** The client may hold kept items it hasn't drawn (rebuildMap only draws the current plane).
         * OBJ_COUNT with old == new amount leaves the stack untouched but redraws the tile. */
        val touchedItems = (removedItems + addedItems).map { it.location.chunkOffsetX to it.location.chunkOffsetY }
        recordedItems.filter { it in currentItems }
            .distinctBy { it.location.chunkOffsetX to it.location.chunkOffsetY }
            .filter { (it.location.chunkOffsetX to it.location.chunkOffsetY) !in touchedItems }
            .forEach { ItemUpdateFlag(it, ItemUpdateFlag.UPDATE_AMOUNT_TYPE).writeDynamic(buffer, player) }

        updateFlags.filter { it !is ObjectUpdateFlag && it !is ItemUpdateFlag }.forEach { it.writeDynamic(buffer, player) }
        player.session.write(buffer)
    }

    /** Sends all the update flags. */
    fun update(player: Player) {
        val buffer = UpdateAreaPosition.getChunkUpdateBuffer(player, currentBase)
        updateFlags.forEach { it.writeDynamic(buffer, player) }
        player.session.write(buffer)
    }

    companion object {
        /** The chunk size. */
        const val SIZE: Int = 8
        /** Notified whenever a chunk is flagged, so the rendering pipeline can reset only the chunks that were actually touched. */
        var dirtyListener: ChunkDirtyListener = ChunkDirtyListener { _: RegionChunk? -> }

        /**
         * Gets the new coordinates for an object/chunk tile when rotating.
         * @param x The current x-coordinate.
         * @param y The current y-coordinate.
         * @param sizeX The x-size of the object.
         * @param sizeY The y-size of the object.
         * @param rotation The object rotation.
         * @param chunkRotation The chunk rotation.
         * @return The new x-coordinate.
         */
        @JvmStatic
        fun getRotatedPosition(x: Int, y: Int, sizeX: Int, sizeY: Int, rotation: Rotation, chunkRotation: Rotation): IntArray {
            var sizeX = sizeX
            var sizeY = sizeY
            if (rotation.ordinal % 2 == 1) {
                val tmp = sizeX
                sizeX = sizeY
                sizeY = tmp
            }
            return when (chunkRotation) {
                Rotation.NORTH -> intArrayOf(x, y)
                Rotation.EAST  -> intArrayOf(y, SIZE - x - sizeX)
                Rotation.SOUTH -> intArrayOf(SIZE - x - sizeX, SIZE - y - sizeY)
                Rotation.WEST  -> intArrayOf(SIZE - y - sizeY, x)
            }
        }
    }
}
