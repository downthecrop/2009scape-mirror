package core.game.world.map

enum class Rotation {
    /** The ordinal order corresponds to the game protocol, and is assumed to
     * be the below all throughout the codebase. Do not reorder. */
    NORTH,
    EAST,
    SOUTH,
    WEST;

    companion object {
        fun addRotation(rot: Rotation, add: Int): Rotation = Rotation.values()[(rot.ordinal + add) % NUMBER_OF_ROTATIONS]
        fun flipRotation(rot: Rotation) = addRotation(rot, 2)
        fun isOdd(rot: Rotation) = rot.ordinal % 2 == 1
    }
}

const val NUMBER_OF_ROTATIONS = 4