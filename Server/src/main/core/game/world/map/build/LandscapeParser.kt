package core.game.world.map.build

import core.cache.misc.buffer.ByteBufferUtils.getBigSmart
import core.cache.misc.buffer.ByteBufferUtils.getSmart
import core.game.node.scenery.MiniScenery
import core.game.node.scenery.Scenery
import core.game.world.map.Location.Companion.create
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager.forId
import core.game.world.map.RegionManager.getRegionChunk
import core.game.world.map.Rotation
import core.game.world.update.flag.chunk.ObjectUpdateFlag
import java.nio.ByteBuffer

/**
 * A utility class used for parsing landscapes.
 */
object LandscapeParser {
    /**
     * Parses the landscape.
     * @param r The region.
     * @param mapscape The mapscape data.
     */
    fun parse(r: Region, chunks: Array<Array<Array<RegionChunk?>>>, mapscape: Array<Array<ByteArray?>?>, buffer: ByteBuffer) {
        var objectId = -1
        while (true) {
            var offset = getBigSmart(buffer)
            if (offset == 0) {
                break
            }
            objectId += offset
            var location = 0
            while (true) {
                offset = getSmart(buffer)
                if (offset == 0) {
                    break
                }
                location += offset - 1
                val localY = location and 0x3f
                val localX = location shr 6 and 0x3f
                val configuration = buffer.get().toInt() and 0xff
                val rotation = configuration and 0x3
                val type = configuration shr 2
                var z = location shr 12
                if ((mapscape[1]!![localX]!![localY].toInt() and 0x2) == 2) {
                    z--
                }
                if (z in 0 until Region.PLANES) {
                    val loc = create((r.x shl 6) + localX, (r.y shl 6) + localY, z)
                    val chunk = chunks[loc.chunkX][loc.chunkY][z] ?: continue
                    val obj = Scenery(objectId, loc, type, Rotation.values()[rotation])
                    flagScenery(chunk, loc.chunkOffsetX, loc.chunkOffsetY, obj, true)
                }
            }
        }
    }

    /**
     * Adds a static piece of scenery (doesn't have options beyond examine).
     * @param obj The object to add.
     */
    fun addScenery(obj: MiniScenery, chunk: RegionChunk) {
        chunk.add(obj)
        val promoted = obj.toScenery(chunk.currentBase)
        flagScenery(chunk, obj.chunkOffsetX, obj.chunkOffsetY, promoted, false)
    }

    /**
     * Adds a dynamic piece of scenery (has options beyond examine).
     * @param obj The object to add.
     */
    @JvmStatic
    fun addScenery(obj: Scenery) {
        val l = obj.location
        flagScenery(getRegionChunk(l), l.chunkOffsetX, l.chunkOffsetY, obj, false)
    }

    /**
     * Flags a scenery on the plane's clipping flags.
     */
    fun flagScenery(chunk: RegionChunk, chunkOffsetX: Int, chunkOffsetY: Int, obj: Scenery, stat: Boolean) {
        val r = chunk.region
        Region.load(r)
        obj.isActive = true
        obj.isRenderable = true
        if (stat) {
            chunk.addRefDyn(obj)
        } else {
            chunk.add(obj)
        }
        flagLandscape(chunk, chunkOffsetX, chunkOffsetY, obj, true)
    }

    /**
     * Flags a scenery on the plane's clipping flags.
     */
    fun flagLandscape(chunk: RegionChunk, chunkOffsetX: Int, chunkOffsetY: Int, obj: Scenery, flag: Boolean): Boolean {
        val def = obj.definition
        val sizeX = obj.getSizeX()
        val sizeY = obj.getSizeY()
        when (obj.type) {
            22 -> { // Tile
                chunk.clippingFlags.landscape[chunkOffsetX][chunkOffsetY] = true
                if (def.interactable != 0 || def.clipType == 1 || def.secondBool) {
                    if (def.clipType == 1) {
                        if (flag) {
                            chunk.clippingFlags.flagTileObject(chunkOffsetX, chunkOffsetY)
                        } else {
                            chunk.clippingFlags.unflagTileObject(chunkOffsetX, chunkOffsetY)
                        }
                        if (def.isProjectileClipped) {
                            if (flag) {
                                chunk.projectileFlags.flagTileObject(chunkOffsetX, chunkOffsetY)
                            } else {
                                chunk.projectileFlags.unflagTileObject(chunkOffsetX, chunkOffsetY)
                            }
                        }
                    }
                }
            }
            in 9..21 -> { // Default objects
                if (def.clipType != 0) {
                    if (flag) {
                        chunk.clippingFlags.flagSolidObject(chunkOffsetX, chunkOffsetY, sizeX, sizeY, def.projectileClipped)
                    } else {
                        chunk.clippingFlags.unflagSolidObject(chunkOffsetX, chunkOffsetY, sizeX, sizeY, def.projectileClipped)
                    }
                    if (def.isProjectileClipped) {
                        if (flag) {
                            chunk.projectileFlags.flagSolidObject(chunkOffsetX, chunkOffsetY, sizeX, sizeY, def.projectileClipped)
                        } else {
                            chunk.projectileFlags.unflagSolidObject(chunkOffsetX, chunkOffsetY, sizeX, sizeY, def.projectileClipped)
                        }
                    }
                }
            }
            in 0..3 -> { // Doors/walls
                if (def.clipType != 0) {
                    if (flag) {
                        chunk.clippingFlags.flagDoorObject(chunkOffsetX, chunkOffsetY, obj.rotation, obj.type, def.projectileClipped)
                    } else {
                        chunk.clippingFlags.unflagDoorObject(chunkOffsetX, chunkOffsetY, obj.rotation, obj.type, def.projectileClipped)
                    }
                    if (def.isProjectileClipped) {
                        if (flag) {
                            chunk.projectileFlags.flagDoorObject(chunkOffsetX, chunkOffsetY, obj.rotation, obj.type, def.projectileClipped)
                        } else {
                            chunk.projectileFlags.unflagDoorObject(chunkOffsetX, chunkOffsetY, obj.rotation, obj.type, def.projectileClipped)
                        }
                    }
                }
            }
            else -> return false
        }
        return true
    }

    /**
     * Removes a scenery.
     * @param obj The object.
     * @return The removed scenery.
     */
    @JvmStatic
    fun removeScenery(obj: Scenery): Scenery? {
        if (!obj.isRenderable) {
            return null
        }
        // Get and remove the object
        val rid = obj.location.regionId
        val chunkX = obj.location.chunkX
        val chunkY = obj.location.chunkY
        val chunkOffsetX = obj.location.chunkOffsetX
        val chunkOffsetY = obj.location.chunkOffsetY
        val z = obj.location.z
        val region = forId(rid)
        Region.load(region)
        val chunk = region.chunks[chunkX][chunkY][z]!!
        if (!chunk.objects.remove(obj)) {
            return null
        }
        obj.isActive = false // needed for update to flag a ClearScenery // TODO: investigate necessity
        chunk.flagUpdate(ObjectUpdateFlag(obj, true))
        // Remove its clipping flags
        flagLandscape(chunk, chunkOffsetX, chunkOffsetY, obj, false)
        return obj
    }

    /**
     * Removes MiniScenery.
     * @param obj the object
     * @param chunk the chunk
     * @return the object
     */
    fun removeScenery(obj: MiniScenery, chunk: RegionChunk): MiniScenery {
        chunk.staticObjects.remove(obj)
        val promoted = obj.toScenery(chunk.currentBase)
        chunk.flagUpdate(ObjectUpdateFlag(promoted, true))
        flagLandscape(chunk, obj.chunkOffsetX, obj.chunkOffsetY, promoted, false)
        return obj
    }
}
