package content.region.fremennik.lunarisle.handlers

import core.game.global.action.ClimbActionHandler
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import org.rs09.consts.Scenery

/**
 * Listeners for Lunar Isle
 */

class LunarIsleListeners : InteractionListener {
    override fun defineListeners() {
        // Mine entrance
        on(Scenery.LADDER_36306, SCENERY, "climb-down") { player, _ ->
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_DOWN, Location(2329, 10353, 2))
            return@on true
        }

        // Mine exit
        on(Scenery.LADDER_16640, SCENERY, "climb-up") { player, _ ->
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, Location(2141, 3944, 0))
            return@on true
        }
    }
}