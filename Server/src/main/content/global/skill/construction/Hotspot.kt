package content.global.skill.construction

/**
 * Represents a hotspot.
 * @author Emperor
 */
class Hotspot(val hotspot: BuildHotspot, val chunkX: Int, val chunkY: Int, var chunkX2: Int, var chunkY2: Int) {
    constructor(hotspot: BuildHotspot, chunkX: Int, chunkY: Int) : this(hotspot,chunkX,chunkY,-1,-1)

    /**
     * The chunk x coordinate.
     */
    var currentX: Int = chunkX

    /**
     * The chunk y coordinate.
     */
    var currentY: Int = chunkY

    /**
     * The current decoration index.
     */
    var decorationIndex = -1

    /**
     * Copies the hotspot.
     * @return The hotspot.
     */
    fun copy(): Hotspot {
        return Hotspot(hotspot, chunkX, chunkY, chunkX2, chunkY2)
    }
}