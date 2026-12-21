package core.game.world.update

import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.update.flag.ViewRecord
import core.net.packet.PacketRepository
import core.net.packet.context.ClearChunkContext
import core.net.packet.out.ClearRegionChunk

/**
 * Handles the rendering of the player's surrounding map chunks.
 */
object MapChunkRenderer {
    const val BUILD_AREA_DEPTH = 6
    const val BUILD_AREA_SIZE = 2 * BUILD_AREA_DEPTH + 1

    /**
     * Sends the map chunk rendering packet.
     * @param player The player.
     */
    @JvmStatic
    fun render(player: Player) {
        if (!player.isActive) {
            /**
             * The player has been cleared (logged out). Removals from the renderable player list only take effect at
             * the end of the tick, so a player cleared earlier in the tick is still updated once more; rendering them
             * would mark the regions released by releaseViewedRegions as viewed again, and nothing would release them
             * after that.
             */
            return
        }

        val last    = player.playerFlags.lastViewport
        val anchor  = player.playerFlags.lastSceneGraph ?: player.location
        val center  = Location(anchor.x, anchor.y, player.location.z) // z is correct: 530 does not support different planes than the current player plane
        val current = List(BUILD_AREA_SIZE) { x ->
            val dcx = x - BUILD_AREA_DEPTH // so it becomes -6..+6 instead of 0..12
            List(BUILD_AREA_SIZE) { y ->
                val dcy = y - BUILD_AREA_DEPTH
                center.transform(dcx * RegionChunk.SIZE, dcy * RegionChunk.SIZE, 0).chunk
            }
        }
        val viewRecords    = player.playerFlags.viewRecords
        val visibleChunks  = mutableSetOf<Pair<Int, Int>>()
        val viewing        = mutableSetOf<RegionChunk>()
        val viewingRegions = mutableSetOf<Region>()
        val viewed         = mutableSetOf<RegionChunk>()
        val viewedRegions  = mutableSetOf<Region>()

        for (x in 0 until BUILD_AREA_SIZE) {
            for (y in 0 until BUILD_AREA_SIZE) {
                val currentChunk = current[x][y]
                viewing.add(currentChunk)
                visibleChunks.add(currentChunk.currentBase.x to currentChunk.currentBase.y)
                viewingRegions.add(currentChunk.region)
                val lastChunk = last[x][y]
                if (lastChunk != null) {
                    viewed.add(lastChunk)
                    viewedRegions.add(lastChunk.region)
                }
                last[x][y] = currentChunk
            }
        }

        val leaving = viewed.filter { it !in viewing }
        val leavingRegions = mutableSetOf<Region>()
        for (chunk in leaving) {
            val xy = chunk.currentBase.x to chunk.currentBase.y
            if (xy in visibleChunks) { // don't send clears for z-only transitions
                val rec = ViewRecord(chunk.objects.map { it.toMiniScenery() } + chunk.staticObjects, chunk.visibleItems(player))
                viewRecords[chunk] = rec
            } else {
                PacketRepository.send(ClearRegionChunk::class.java, ClearChunkContext(player, chunk))
                viewRecords.keys.removeAll { (it.currentBase.x to it.currentBase.y) == xy } // all z levels, not just this one
            }
            leavingRegions.add(chunk.region)
        }

        for (chunk in viewing) {
            if (chunk in viewed) {
                if (!chunk.updateFlags.isEmpty()) {
                    chunk.update(player)
                }
            } else {
                val record = viewRecords.remove(chunk) ?: ViewRecord(chunk.referenceObjects, listOf())
                chunk.synchronize(player, record)
            }
        }

        leavingRegions.filter { it !in viewingRegions }.forEach {
            it.decrementViewAmount(player.name)
            if (it.isActive) {
                it.checkInactive()
            }
        }

        viewingRegions.forEach {
            if (it !in viewedRegions) {
                it.incrementViewAmount(player.name)
            }
            if (!it.isActive) {
                it.flagActive()
            }
        }
    }
}
