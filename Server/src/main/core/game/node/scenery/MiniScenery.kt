package core.game.node.scenery

import core.game.node.scenery.Layer.Companion.getLayer
import core.game.world.map.Location
import core.game.world.map.Rotation

/**
 * The absolute minimum information needed to be able to add and remove scenery, packed into a single int.
 */
class MiniScenery(id: Int, x: Int, y: Int, type: Int, rotation: Rotation) {
    private val data: Int = id or (x shl X_SHIFT) or (y shl Y_SHIFT) or (type shl TYPE_SHIFT) or (rotation.ordinal shl ROTATION_SHIFT)

    val id get() = data and ID_MASK
    val chunkOffsetX get() = (data ushr X_SHIFT) and X_MASK
    val chunkOffsetY get() = (data ushr Y_SHIFT) and Y_MASK
    val type get() = (data ushr TYPE_SHIFT) and TYPE_MASK
    val rotation get() = ROTATIONS[(data ushr ROTATION_SHIFT) and ROTATION_MASK]
    val layer get() = getLayer(type)

    /* Creates a copy. */
    fun copy(): MiniScenery {
        return MiniScenery(id, chunkOffsetX, chunkOffsetY, type, rotation)
    }

    /*
     * Promotes MiniScenery to Scenery.
     * @param base the current base Location.
     */
    fun toScenery(base: Location): Scenery {
        return Scenery(id, base.transform(chunkOffsetX, chunkOffsetY, 0), type, rotation)
    }

    override fun equals(other: Any?) = other is MiniScenery && other.data == data

    override fun hashCode() = data

    companion object {
        private const val ID_BITS = 16
        private const val X_BITS = 3
        private const val Y_BITS = 3
        private const val TYPE_BITS = 5
        private const val ROTATION_BITS = 4

        private const val ID_SHIFT = 0
        private const val X_SHIFT = ID_SHIFT + ID_BITS
        private const val Y_SHIFT = X_SHIFT + X_BITS
        private const val TYPE_SHIFT = Y_SHIFT + Y_BITS
        private const val ROTATION_SHIFT = TYPE_SHIFT + TYPE_BITS

        private const val ID_MASK = (1 shl ID_BITS) - 1
        private const val X_MASK = (1 shl X_BITS) - 1
        private const val Y_MASK = (1 shl Y_BITS) - 1
        private const val TYPE_MASK = (1 shl TYPE_BITS) - 1
        private const val ROTATION_MASK = (1 shl ROTATION_BITS) - 1

        private val ROTATIONS = Rotation.values()
    }
}
