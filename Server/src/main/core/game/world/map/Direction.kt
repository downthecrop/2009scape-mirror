package core.game.world.map

import core.api.log
import core.game.node.scenery.Scenery
import core.game.world.map.RegionManager.getClippingFlag
import core.game.world.map.path.ClipMaskSupplier
import core.game.world.map.path.Pathfinder
import core.tools.Log
import kotlin.math.abs

/**
 * Enumerates directions such as north and west.
 * @author Emperor
 * @author Bishop (Kotlin conversion)
 */

enum class Direction(val stepX: Int, val stepY: Int, val value: Int, private vararg var traversal: Int) {
    /**
     * Reference compass
     *     N
     * 7   0   4
     *  \  |  /
     * 3 - . - 1
     *  /  |  \
     * 6   2   5
     */
    NORTH_WEST(-1, 1,  7, Pathfinder.PREVENT_WEST, Pathfinder.PREVENT_NORTH, Pathfinder.PREVENT_NORTHWEST),
    NORTH     (0,  1,  0, Pathfinder.PREVENT_NORTH),
    NORTH_EAST(1,  1,  4, Pathfinder.PREVENT_EAST, Pathfinder.PREVENT_NORTH, Pathfinder.PREVENT_NORTHEAST),
    WEST      (-1, 0,  3, Pathfinder.PREVENT_WEST),
    EAST      (1,  0,  1, Pathfinder.PREVENT_EAST),
    SOUTH_WEST(-1, -1, 6, Pathfinder.PREVENT_WEST, Pathfinder.PREVENT_SOUTH, Pathfinder.PREVENT_SOUTHWEST),
    SOUTH     (0,  -1, 2, Pathfinder.PREVENT_SOUTH),
    SOUTH_EAST(1,  -1, 5, Pathfinder.PREVENT_EAST, Pathfinder.PREVENT_SOUTH, Pathfinder.PREVENT_SOUTHEAST);

    /**
     * The direction rotated 180 degrees from the one supplied.
     */
    val opposite: Direction
        get() = rotate(value, 4)

    /**
     * Checks if traversal is permitted for a given location, for a direction.
     */
    fun canMove(location: Location): Boolean {
        val flag = getClippingFlag(location.z, location.x, location.y)
        for (f in traversal) {
            if ((flag and f) != 0) {
                return false
            }
        }
        return true
    }

    /**
     * Checks if a given spot can be moved from, for a direction.
     */
    fun canMoveFrom(x: Int, y: Int, z: Int, clipMaskSupplier: ClipMaskSupplier): Boolean {
        var dx: Int
        var dy: Int
        var activeDir: Direction
        for (f in traversal) {
            activeDir = when (f) {
                Pathfinder.PREVENT_NORTHWEST -> NORTH_WEST
                Pathfinder.PREVENT_NORTH     -> NORTH
                Pathfinder.PREVENT_NORTHEAST -> NORTH_EAST
                Pathfinder.PREVENT_EAST      -> EAST
                Pathfinder.PREVENT_SOUTHEAST -> SOUTH_EAST
                Pathfinder.PREVENT_SOUTH     -> SOUTH
                Pathfinder.PREVENT_SOUTHWEST -> SOUTH_WEST
                Pathfinder.PREVENT_WEST      -> WEST
                else                         -> return false
            }
            dx = activeDir.stepX
            dy = activeDir.stepY
            val flag = clipMaskSupplier.getClippingFlag(z, x + dx, y + dy)
            if ((flag and f) != 0) {
                return false
            }
        }
        return true
    }

    companion object {

        /**
         * Returns the direction for a given value.
         * @param dirValue the value to be looked up
         * @return the corresponding direction
         */
        @JvmStatic
        fun get(dirValue: Int): Direction {
            for (dir in values()) {
                if (dir.value == dirValue) {
                    return dir
                }
            }
            throw IllegalArgumentException("Invalid direction value - $dirValue")
        }

        /**
         * Returns the point in a given direction.
         * @param direction the direction to generate a point towards
         * @return the resulting point
         */
        @JvmStatic
        fun getWalkPoint(direction: Direction): Point {
            return Point(direction.stepX, direction.stepY)
        }

        /**
         * Returns the direction between two points.
         * @param startLoc the location to start moving from
         * @param endLoc the location to arrive at
         * @return the direction to head in
         */
        @JvmStatic
        fun getDirection(startLoc: Location, endLoc: Location): Direction {
            return getDirection(endLoc.x - startLoc.x, endLoc.y - startLoc.y)
        }

        /**
         * Return the logical direction for a difference between two points.
         * @param diffX the east-west distance between the points
         * @param diffY the north-south distance between the points
         * @return the direction to head in
         */
        @JvmStatic
        fun getDirection(diffX: Int, diffY: Int): Direction {
            return when {
                diffX < 0 && diffY < 0 -> SOUTH_WEST
                diffX < 0 && diffY > 0 -> NORTH_WEST
                diffX < 0              -> WEST
                diffX > 0 && diffY < 0 -> SOUTH_EAST
                diffX > 0 && diffY > 0 -> NORTH_EAST
                diffX > 0              -> EAST
                diffY < 0              -> SOUTH
                else                   -> NORTH
            }
        }

        /**
         * Consts for forObject function.
         */
        private const val WALK_FLAG_MASK = 0xf
        private const val WALK_FLAG_BIT_COUNT = 4
        private const val WALK_BIT_WEST = 0x8
        private const val WALK_BIT_EAST = 0x2
        private const val WALK_BIT_SOUTH = 0x4
        private const val WALK_BIT_NORTH = 0x1

        /**
         * Returns the direction corresponding to a given traversal-use object
         * @param obj the object to look up
         * @return the corresponding cardinal direction
         */
        @JvmStatic
        fun forObject(obj: Scenery): Direction? {
            val rotation = obj.rotation.ordinal
            var flag = obj.definition.walkingFlag
            if (rotation != 0) {
                flag = (flag shl rotation and WALK_FLAG_MASK) + (flag shr WALK_FLAG_BIT_COUNT - rotation)
            }
            if (flag > 0) {
                return when {
                    (flag and WALK_BIT_WEST) == 0 -> WEST
                    (flag and WALK_BIT_EAST) == 0 -> EAST
                    (flag and WALK_BIT_SOUTH) == 0 -> SOUTH
                    (flag and WALK_BIT_NORTH) == 0 -> NORTH
                    else -> null
                }
            }
            return null
        }

        /**
         * Returns the most logical cardinal direction between two points.
         * @param startLoc the location to start moving from
         * @param endLoc the location to arrive at
         * @return the most logical cardinal direction to head in
         */
        @JvmStatic
        fun getLogicalDirection(startLoc: Location, endLoc: Location): Direction {
            val offsetX = abs(endLoc.x - startLoc.x)
            val offsetY = abs(endLoc.y - startLoc.y)
            return when {
                offsetX > offsetY && endLoc.x > startLoc.x -> EAST
                offsetX > offsetY                          -> WEST
                endLoc.y < startLoc.y                      -> SOUTH
                else                                       -> NORTH
            }
        }

        /**
         * Direction values arranged in an array, for easily moving between them 45 degrees at a time.
         */
        val dirKey = intArrayOf(
            SOUTH.value, SOUTH_WEST.value, WEST.value, NORTH_WEST.value,
            NORTH.value, NORTH_EAST.value, EAST.value, SOUTH_EAST.value,
        )

        /**
         * Rotates a given direction 45 degrees clockwise a given number of times.
         * @param dirValue the value of the direction to start from
         * @param rot45degCW the amount of times to rotate the dirValue 45 degrees clockwise
         * @return the rotated direction
         */
        fun rotate(dirValue: Int, rot45degCW: Int) : Direction {
            return Direction.get(dirKey[(dirKey.indexOf(dirValue) + rot45degCW) % dirKey.size])
        }

        /**
         * Gets the direction.
         * @param rotation The rotation.
         * @return The direction.
         */
        fun get(rotation: Rotation): Direction {
            return get(rotation.ordinal)
        }

        /**
         * Method used to get the direction to a rotation.
         * @return the integer.
         */
        fun Direction.toRotation(): Rotation {
            var v: Int = this.value
            if (v >= 4) {
                log(this::class.java, Log.ERR, "Incorrect non-cardinal rotation direction specified ($v)")
                v /= 2
            }
            return Rotation.values()[v]
        }

    }
}