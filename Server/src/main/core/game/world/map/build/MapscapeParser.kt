package core.game.world.map.build

import core.game.world.map.Region
import core.game.world.map.RegionChunk
import java.nio.ByteBuffer

/**
 * A utility class used for parsing mapscapes.
 * @author Emperor
 */
object MapscapeParser {
    /**
     * Parses the mapscape buffer.
     * @param r The region.
     * @param buffer The buffer.
     */
    fun parse(r: Region, mapscape: Array<Array<ByteArray?>?>, buffer: ByteBuffer) {
        // The cache is packed by region, so we need to parse it along the local-x/y coordinates
        for (z in 0 until Region.PLANES) {
            for (localX in 0 until Region.SIZE) {
                for (localY in 0 until Region.SIZE) {
                    val chunkX = localX shr 3
                    val chunkY = localY shr 3
                    val chunkOffsetX = localX and 7
                    val chunkOffsetY = localY and 7
                    val chunk = r.chunks[chunkX][chunkY][z] ?: continue
                    val landscape: Array<BooleanArray> = chunk.clippingFlags.landscape
                    while (true) {
                        val op = buffer.get().toUByte().toInt()
                        var payload: Int
                        when (op) {
                            0 -> break // Ends the tile
                            1 -> { // Height (server doesn't care but does have to read it)
                                buffer.get()
                                break
                            }
                            in 2..49 -> { // Overlay data
                                payload = buffer.get().toUByte().toInt()
                            }
                            in 50..81 -> { // Settings (shape/rot = op - 2)
                                payload = op - 49
                                mapscape[z]!![localX]!![localY] = payload.toByte()
                                continue
                            }
                            else -> { // Underlay data
                                payload = op - 81
                            }
                        }
                        if (payload > 0) {
                            landscape[chunkOffsetX][chunkOffsetY] = true
                        }
                    }
                }
            }
        }
    }

    /**
     * Clips the mapscape.
     * @param r The region.
     * @param mapscape The mapscape.
     */
    fun clipMapscape(r: Region, chunks: Array<Array<Array<RegionChunk?>>>, mapscape: Array<Array<ByteArray?>?>) {
        for (z in 0 until Region.PLANES) {
            for (chunkX in 0 until RegionChunk.SIZE) {
                for (chunkY in 0 until RegionChunk.SIZE) {
                    val chunk = chunks[chunkX][chunkY][z] ?: continue
                    for (x in 0 until RegionChunk.SIZE) {
                        for (y in 0 until RegionChunk.SIZE) {
                            chunk.clippingFlags.flagEmptyTile(x, y)
                            val chunkOffsetX = chunkX * RegionChunk.SIZE + x
                            val chunkOffsetY = chunkY * RegionChunk.SIZE + y
                            if ((mapscape[z]!![chunkOffsetX]!![chunkOffsetY].toInt() and 0x1) == 1) {
                                var plane = z
                                if ((mapscape[1]!![chunkOffsetX]!![chunkOffsetY].toInt() and 0x2) == 2) {
                                    plane--
                                }
                                if (plane > -1) {
                                    val chunkToFlag = r.chunks[chunkX][chunkY][plane] ?: continue
                                    chunkToFlag.clippingFlags.flagSolidTile(x, y)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
