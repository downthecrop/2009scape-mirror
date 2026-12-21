package core.game.world.map.build

import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager
import core.game.world.map.RegionManager.addClippingFlag
import core.game.world.map.RegionManager.removeClippingFlag
import core.game.world.map.Rotation
import kotlin.math.max

/**
 * Holds a region's flags like clipping flags, members, ...
 * @author Emperor
 */
class ChunkFlags @JvmOverloads constructor(
    /**
     * The base x-coordinate.
     */
    private val baseX: Int,
    /**
     * The base y-coordinate.
     */
    private val baseY: Int,
    /**
     * The plane.
     */
    private val baseZ: Int,
    /**
     * If the flags are set for projectile clipping
     */
    private val projectile: Boolean = false
) {
    /**
     * The landscape data.
     */
    var landscape: Array<BooleanArray> = Array(RegionChunk.SIZE) { BooleanArray(RegionChunk.SIZE) }  // all false by default

    /**
     * Flags a solid tile.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    fun flagSolidTile(x: Int, y: Int) {
        flag(x, y, SOLID_TILE)
    }

    fun flagEmptyTile(x: Int, y: Int) {
        flag(x, y, EMPTY_TILE)
    }

    /**
     * Flags a tile object (object type 22).
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    fun flagTileObject(x: Int, y: Int) {
        flag(x, y, TILE_OBJECT)
    }

    /**
     * Unflags a tile object.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    fun unflagTileObject(x: Int, y: Int) {
        unflag(x, y, TILE_OBJECT)
    }

    /**
     * Flags a solid object (type 10/11).
     * @param x The x-coordinate
     * @param y The y-coordinate.
     * @param sizeX The x-size of the object.
     * @param sizeY The y-size of the object.
     * @param projectileClipped If the object is solid.
     */
    fun flagSolidObject(x: Int, y: Int, sizeX: Int, sizeY: Int, projectileClipped: Boolean) {
        var clipdata: Int = OBJ_10
        if (projectileClipped) {
            clipdata += OBJ_10_PROJECTILE
        }
        for (i in x until x + sizeX) {
            for (j in y until y + sizeY) {
                flag(i, j, clipdata)
            }
        }
    }

    /**
     * Adds a flag.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @param clipdata The clip data.
     */
    fun flag(x: Int, y: Int, clipdata: Int) {
        if (x > -1 && x < 8 && y > -1 && y < 8) {
            addFlag(x, y, clipdata)
        } else {
            addClippingFlag(baseZ, baseX + x, baseY + y, projectile, clipdata)
        }
    }

    /**
     * Unflags a solid object (type 10/11).
     * @param x The x-coordinate
     * @param y The y-coordinate.
     * @param sizeX The x-size of the object.
     * @param sizeY The y-size of the object.
     * @param projectileClipped If the object is solid.
     */
    fun unflagSolidObject(x: Int, y: Int, sizeX: Int, sizeY: Int, projectileClipped: Boolean) {
        var clipdata: Int = OBJ_10
        if (projectileClipped) {
            clipdata += OBJ_10_PROJECTILE
        }
        for (i in x until x + sizeX) {
            for (j in y until y + sizeY) {
                unflag(i, j, clipdata)
            }
        }
    }

    /**
     * Removes a flag.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @param clipdata The clip data.
     */
    fun unflag(x: Int, y: Int, clipdata: Int) {
        if (x >= 0 && x < RegionChunk.SIZE && y >= 0 && y < RegionChunk.SIZE) {
            removeFlag(x, y, clipdata)
        } else {
            removeClippingFlag(baseZ, baseX + x, baseY + y, projectile, clipdata)
        }
    }

    private fun getFlagIndex(x: Int, y: Int): Pair<Int?, Int?> {
        return Pair<Int?, Int?>((baseZ shl 22) or ((baseX shr 3) shl 11) or (baseY shr 3), (x * 8) + y)
    }

    fun getFlag(x: Int, y: Int): Int {
        val indices = getFlagIndex(x, y)
        return RegionManager.getFlags(indices.first!!, projectile)[indices.second!!]
    }

    fun addFlag(x: Int, y: Int, clipdata: Int) {
        val current = getFlag(x, y)
        val indices = getFlagIndex(x, y)
        RegionManager.getFlags(indices.first!!, projectile)[indices.second!!] = max(0, current) or clipdata
    }

    fun removeFlag(x: Int, y: Int, clipdata: Int) {
        var current = getFlag(x, y)
        val indices = getFlagIndex(x, y)
        if ((current and clipdata) == 0) return
        current = max(0, current) and clipdata.inv()

        RegionManager.getFlags(indices.first!!, projectile)[indices.second!!] = current
    }

    fun clearFlag(x: Int, y: Int) {
        val indices = getFlagIndex(x, y)
        RegionManager.getFlags(indices.first!!, projectile)[indices.second!!] = 0
    }

    fun invalidateFlag(x: Int, y: Int) {
        val indices = getFlagIndex(x, y)
        RegionManager.getFlags(indices.first!!, projectile)[indices.second!!] = -1
    }

    /**
     * Flags a door object (type 0-3).
     * @param x The x-coordinate
     * @param y The y-coordinate.
     * @param rotation The rotation.
     * @param type The type.
     * @param projectileClipped If the door is solid.
     */
    fun flagDoorObject(x: Int, y: Int, rotation: Rotation, type: Int, projectileClipped: Boolean) {
        when (type) {
            0 -> when (rotation) {
                Rotation.NORTH -> {
                    flag(x, y, 0x80)
                    flag(x - 1, y, 0x8)
                }

                Rotation.EAST -> {
                    flag(x, y, 0x2)
                    flag(x, y + 1, 0x20)
                }

                Rotation.SOUTH -> {
                    flag(x, y, 0x8)
                    flag(x + 1, y, 0x80)
                }

                Rotation.WEST -> {
                    flag(x, y, 0x20)
                    flag(x, y - 1, 0x2)
                }
            }

            1, 3 -> when (rotation) {
                Rotation.NORTH -> {
                    flag(x, y, 0x1)
                    flag(x - 1, y + 1, 0x10)
                }

                Rotation.EAST -> {
                    flag(x, y, 0x4)
                    flag(x + 1, y + 1, 0x40)
                }

                Rotation.SOUTH -> {
                    flag(x, y, 0x10)
                    flag(x + 1, y - 1, 0x1)
                }

                Rotation.WEST -> {
                    flag(x, y, 0x40)
                    flag(x - 1, y - 1, 0x4)
                }
            }

            2 -> when (rotation) {
                Rotation.NORTH -> {
                    flag(x, y, 0x82)
                    flag(x - 1, y, 0x8)
                    flag(x, y + 1, 0x20)
                }

                Rotation.EAST -> {
                    flag(x, y, 0xA)
                    flag(x, y + 1, 0x20)
                    flag(x + 1, y, 0x80)
                }

                Rotation.SOUTH -> {
                    flag(x, y, 0x28)
                    flag(x + 1, y, 0x80)
                    flag(x, y - 1, 0x2)
                }

                Rotation.WEST -> {
                    flag(x, y, 0xA0)
                    flag(x, y - 1, 0x2)
                    flag(x - 1, y, 0x8)
                }
            }
        }
        if (projectileClipped) {
            when (type) {
                0 -> when (rotation) {
                    Rotation.NORTH -> {
                        flag(x, y, 0x10000)
                        flag(x - 1, y, 0x1000)
                    }

                    Rotation.EAST -> {
                        flag(x, y, 0x400)
                        flag(x, y + 1, 0x4000)
                    }

                    Rotation.SOUTH -> {
                        flag(x, y, 0x1000)
                        flag(x + 1, y, 0x10000)
                    }

                    Rotation.WEST -> {
                        flag(x, y, 0x4000)
                        flag(x, y - 1, 0x400)
                    }
                }

                1, 3 -> when (rotation) {
                    Rotation.NORTH -> {
                        flag(x, y, 0x200)
                        flag(x - 1, y + 1, 0x2000)
                    }

                    Rotation.EAST -> {
                        flag(x, y, 0x800)
                        flag(x + 1, y + 1, 0x8000)
                    }

                    Rotation.SOUTH -> {
                        flag(x, y, 0x2000)
                        flag(x + 1, y - 1, 0x200)
                    }

                    Rotation.WEST -> {
                        flag(x, y, 0x8000)
                        flag(x - 1, y - 1, 0x800)
                    }
                }

                2 -> when (rotation) {
                    Rotation.NORTH -> {
                        flag(x, y, 0x10400)
                        flag(x - 1, y, 0x1000)
                        flag(x, y + 1, 0x4000)
                    }

                    Rotation.EAST -> {
                        flag(x, y, 0x1400)
                        flag(x, y + 1, 0x4000)
                        flag(x + 1, y, 0x10000)
                    }

                    Rotation.SOUTH -> {
                        flag(x, y, 0x5000)
                        flag(x + 1, y, 0x10000)
                        flag(x, y - 1, 0x400)
                    }

                    Rotation.WEST -> {
                        flag(x, y, 0x14000)
                        flag(x, y - 1, 0x400)
                        flag(x - 1, y, 0x1000)
                    }
                }
            }
        }
    }

    /**
     * Unflags a door object (type 0-3).
     * @param x The x-coordinate
     * @param y The y-coordinate.
     * @param rotation The rotation.
     * @param type The type.
     * @param projectileClipped If the door is solid.
     */
    fun unflagDoorObject(x: Int, y: Int, rotation: Rotation, type: Int, projectileClipped: Boolean) {
        when (type) {
            0 -> when (rotation) {
                Rotation.NORTH -> {
                    unflag(x, y, 0x80)
                    unflag(x - 1, y, 0x8)
                }

                Rotation.EAST -> {
                    unflag(x, y, 0x2)
                    unflag(x, y + 1, 0x20)
                }

                Rotation.SOUTH -> {
                    unflag(x, y, 0x8)
                    unflag(x + 1, y, 0x80)
                }

                Rotation.WEST -> {
                    unflag(x, y, 0x20)
                    unflag(x, y - 1, 0x2)
                }
            }

            1, 3 -> when (rotation) {
                Rotation.NORTH -> {
                    unflag(x, y, 0x1)
                    unflag(x - 1, y + 1, 0x10)
                }

                Rotation.EAST -> {
                    unflag(x, y, 0x4)
                    unflag(x + 1, y + 1, 0x40)
                }

                Rotation.SOUTH -> {
                    unflag(x, y, 0x10)
                    unflag(x + 1, y - 1, 0x1)
                }

                Rotation.WEST -> {
                    unflag(x, y, 0x40)
                    unflag(x - 1, y - 1, 0x4)
                }
            }

            2 -> when (rotation) {
                Rotation.NORTH -> {
                    unflag(x, y, 0x82)
                    unflag(x - 1, y, 0x8)
                    unflag(x, y + 1, 0x20)
                }

                Rotation.EAST -> {
                    unflag(x, y, 0xA)
                    unflag(x, y + 1, 0x20)
                    unflag(x + 1, y, 0x80)
                }

                Rotation.SOUTH -> {
                    unflag(x, y, 0x28)
                    unflag(x + 1, y, 0x80)
                    unflag(x, y - 1, 0x2)
                }

                Rotation.WEST -> {
                    unflag(x, y, 0xA0)
                    unflag(x, y - 1, 0x2)
                    unflag(x - 1, y, 0x8)
                }
            }
        }
        if (projectileClipped) {
            when (type) {
                0 -> when (rotation) {
                    Rotation.NORTH -> {
                        unflag(x, y, 0x10000)
                        unflag(x - 1, y, 0x1000)
                    }

                    Rotation.EAST -> {
                        unflag(x, y, 0x400)
                        unflag(x, y + 1, 0x4000)
                    }

                    Rotation.SOUTH -> {
                        unflag(x, y, 0x1000)
                        unflag(x + 1, y, 0x10000)
                    }

                    Rotation.WEST -> {
                        unflag(x, y, 0x4000)
                        unflag(x, y - 1, 0x400)
                    }
                }

                1, 3 -> when (rotation) {
                    Rotation.NORTH -> {
                        unflag(x, y, 0x200)
                        unflag(x - 1, y + 1, 0x2000)
                    }

                    Rotation.EAST -> {
                        unflag(x, y, 0x800)
                        unflag(x + 1, y + 1, 0x8000)
                    }

                    Rotation.SOUTH -> {
                        unflag(x, y, 0x2000)
                        unflag(x + 1, y - 1, 0x200)
                    }

                    Rotation.WEST -> {
                        unflag(x, y, 0x8000)
                        unflag(x - 1, y - 1, 0x800)
                    }
                }

                2 -> when (rotation) {
                    Rotation.NORTH -> {
                        unflag(x, y, 0x10400)
                        unflag(x - 1, y, 0x1000)
                        unflag(x, y + 1, 0x4000)
                    }

                    Rotation.EAST -> {
                        unflag(x, y, 0x1400)
                        unflag(x, y + 1, 0x4000)
                        unflag(x + 1, y, 0x10000)
                    }

                    Rotation.SOUTH -> {
                        unflag(x, y, 0x5000)
                        unflag(x + 1, y, 0x10000)
                        unflag(x, y - 1, 0x400)
                    }

                    Rotation.WEST -> {
                        unflag(x, y, 0x14000)
                        unflag(x, y - 1, 0x400)
                        unflag(x - 1, y, 0x1000)
                    }
                }
            }
        }
    }

    companion object {
        const val TILE_OBJECT: Int = 0x40000
        const val EMPTY_TILE: Int = 0
        const val SOLID_TILE: Int = 0x200000
        const val OBJ_10_PROJECTILE: Int = 0x20000
        const val OBJ_10: Int = 0x100
    }
}
