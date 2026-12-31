package content.region.wilderness.handlers

import content.region.misthalin.lumbridge.handlers.DoomsayerWarningToggle
import content.region.wilderness.handlers.WildernessInterface.Companion.ATTR_DITCH
import core.api.face
import core.api.openInterface
import core.api.queueScript
import core.api.setAttribute
import core.api.stopExecuting
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import org.rs09.consts.Components
import org.rs09.consts.Scenery

class WildernessDitchListener : InteractionListener {
    override fun defineListeners() {
        on(Scenery.WILDERNESS_DITCH_23271, IntType.SCENERY, "cross") { player, node ->
            queueScript(player, 1) { _ ->
                handleDitch(player, node)
                return@queueScript stopExecuting(player)
            }
            return@on true
        }
    }

    /**
     * Handles the wilderness ditch jumping.
     * @param player The player.
     * @param node The ditch object.
     */
    fun handleDitch(player: Player, node: Node) {
        face(player, node)
        val ditch = node.asScenery()
        setAttribute(player, ATTR_DITCH, ditch)

        // skip interface if player has disabled it at the doomsayer. only open the interface if the player is on the non-wildy side.
        if (DoomsayerWarningToggle.isWarningEnabled(player, DoomsayerWarningToggle.WILDY_WARN_VB)) {
            if (ditch.direction == Direction.NORTH || ditch.direction == Direction.SOUTH) {
                // the main wildy ditch running east/west
                if (player.location.y <= node.location.y) {
                    openInterface(player, Components.WILDERNESS_WARNING_382)
                    return
                }
            } else {
                // the vertical-running ditch by black knight fortress
                if (player.location.x > node.location.x) {
                    openInterface(player, Components.WILDERNESS_WARNING_382)
                    return
                }
            }
        }

        // jump the ditch
        WildernessInterface.jumpWildyDitch(player)
    }


}