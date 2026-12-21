package core.game.world.update

import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.repository.Repository
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

class MapChunkRendererTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }

    private fun viewedRegions(player: Player): Set<Region> {
        return player.playerFlags.lastViewport.flatMap { it.filterNotNull() }.map { it.currentBase.region }.toSet()
    }

    @Test fun renderShouldMarkViewportRegionsAsViewed() {
        val p = TestUtils.getMockPlayer("chunkrender-view")
        p.use { p ->
            p.location = Location.create(3222, 3218, 0)
            MapChunkRenderer.render(p)
            val regions = viewedRegions(p)
            Assertions.assertTrue(regions.isNotEmpty())
            for (region in regions) {
                Assertions.assertTrue(region.viewingPlayers.contains(p.name), "Region ${region.id} should be viewed by the player")
            }
        }
    }

    @Test fun logoutShouldStopViewingRegions() {
        val p = TestUtils.getMockPlayer("chunkrender-logout")
        try {
            p.location = Location.create(3222, 3218, 0)
            MapChunkRenderer.render(p)
            val regions = viewedRegions(p)
            Assertions.assertTrue(regions.isNotEmpty())

            p.finishClear()
            // The player stays in the renderable list until the end of the tick, so the update sequence renders them once more
            MapChunkRenderer.render(p)

            for (region in regions) {
                Assertions.assertFalse(region.viewingPlayers.contains(p.name), "Region ${region.id} is still viewed by a logged-out player")
            }
        } finally {
            Repository.removePlayer(p)
            UpdateSequence.renderablePlayers.remove(p)
        }
    }

    @Test fun reconnectShouldReleaseOldViewportAndRenderAgain() {
        val p = TestUtils.getMockPlayer("chunkrender-reconnect")
        p.use { p ->
            p.location = Location.create(3222, 3218, 0)
            MapChunkRenderer.render(p)
            val regions = viewedRegions(p)

            p.initReconnect()
            for (region in regions) {
                Assertions.assertFalse(region.viewingPlayers.contains(p.name), "Region ${region.id} is still viewed after reconnect reset")
            }

            p.playerFlags.lastSceneGraph = p.location
            MapChunkRenderer.render(p)
            for (region in viewedRegions(p)) {
                Assertions.assertTrue(region.viewingPlayers.contains(p.name), "Region ${region.id} should be viewed again after re-rendering")
            }
        }
    }
}
