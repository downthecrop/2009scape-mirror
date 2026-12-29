package core.game.world.map.path

import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Point
import core.game.world.map.RegionManager
import core.game.world.map.build.ChunkFlags
import kotlin.math.abs

/**
 * Plots a straight line from a start tile to an end tile, evaluating
 * the clipping flags at every tile boundary along the way.
 *
 * Logic ported from RSMod.
 */
class ProjectilePathfinder : Pathfinder() {

    override fun find(
        start:            Location,
        size:             Int,             // Unused here
        end:              Location,
        sizeX:            Int,             // Unused here
        sizeY:            Int,             // Unused here
        rotation:         Int,             // Unused here
        type:             Int,             // Unused here
        walkingFlag:      Int,             // Unused here
        near:             Boolean,         // Unused here
        clipMaskSupplier: ClipMaskSupplier // Unused here
    ): Path {
        val path = Path().apply {
            setSuccesful(true)
        }

        val plane  = start.z
        val startX = start.x
        val startY = start.y
        val endX   = end.x
        val endY   = end.y

        if (startX == endX && startY == endY) return path

        if (sceneryBlocked(plane, startX, startY)) {
            path.setSuccesful(false)
            return path
        }

        val deltaX    = endX - startX
        val deltaY    = endY - startY
        val absDeltaX = abs(deltaX)
        val absDeltaY = abs(deltaY)

        val travelEast  = deltaX > 0
        val travelNorth = deltaY > 0

        val offsetX = if (travelEast)  1 else -1
        val offsetY = if (travelNorth) 1 else -1
        val xMask   = if (travelEast)  PREVENT_EAST  else PREVENT_WEST
        val yMask   = if (travelNorth) PREVENT_NORTH else PREVENT_SOUTH

        if (absDeltaX > absDeltaY) {
            var scaledY = (startY shl SCALE) + HALF_TILE + if (travelNorth) 0 else -1
            val tangent = (deltaY shl SCALE) / absDeltaX

            var currX = startX
            while (currX != endX) {
                currX += offsetX
                val currY = scaledY ushr SCALE

                val atDest = (currX == endX && currY == endY)
                if (isClipped(plane, currX, currY, xMask, atDest)) {
                    path.setSuccesful(false)
                    break
                }
                path.points.add(Point(currX, currY, if (travelEast) Direction.EAST else Direction.WEST))

                scaledY += tangent
                val nextY = scaledY ushr SCALE

                if (nextY != currY) {
                    val atDestY = (currX == endX && nextY == endY)
                    if (isClipped(plane, currX, nextY, yMask, atDestY)) {
                        path.setSuccesful(false)
                        break
                    }
                    path.points.add(Point(currX, nextY, if (travelNorth) Direction.NORTH else Direction.SOUTH))
                }
            }
        } else {
            var scaledX = (startX shl SCALE) + HALF_TILE + if (travelEast) 0 else -1
            val tangent = (deltaX shl SCALE) / absDeltaY

            var currY = startY
            while (currY != endY) {
                currY += offsetY
                val currX = scaledX ushr SCALE

                val atDest = (currX == endX && currY == endY)
                if (isClipped(plane, currX, currY, yMask, atDest)) {
                    path.setSuccesful(false)
                    break
                }
                path.points.add(Point(currX, currY, if (travelNorth) Direction.NORTH else Direction.SOUTH))

                scaledX += tangent
                val nextX = scaledX ushr SCALE

                if (nextX != currX) {
                    val atDestX = (nextX == endX && currY == endY)
                    if (isClipped(plane, nextX, currY, xMask, atDestX)) {
                        path.setSuccesful(false)
                        break
                    }
                    path.points.add(Point(nextX, currY, if (travelEast) Direction.EAST else Direction.WEST))
                }
            }
        }

        return path
    }

    companion object {
        private const val SCALE     = 16
        private const val HALF_TILE = (1 shl SCALE) / 2

        private fun isClipped(z: Int, x: Int, y: Int, mask: Int, exemptLoc: Boolean): Boolean {
            val pFlag = RegionManager.getProjectileFlag(z, x, y)
            if (exemptLoc) return pFlag and mask != 0
            return pFlag and mask != 0
                || pFlag and ChunkFlags.OBJ_10_PROJECTILE != 0
                || RegionManager.getClippingFlag(z, x, y) and ChunkFlags.OBJ_10_PROJECTILE != 0
        }

        private fun sceneryBlocked(z: Int, x: Int, y: Int): Boolean {
            return RegionManager.getProjectileFlag(z, x, y) and ChunkFlags.OBJ_10_PROJECTILE != 0
                || RegionManager.getClippingFlag(z, x, y)   and ChunkFlags.OBJ_10_PROJECTILE != 0
        }
    }
}