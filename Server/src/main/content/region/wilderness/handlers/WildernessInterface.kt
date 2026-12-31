package content.region.wilderness.handlers

import content.region.misthalin.lumbridge.handlers.DoomsayerWarningToggle
import core.api.closeInterface
import core.api.forceMove
import core.api.getAttribute
import core.api.handleAutowalkDoor
import core.api.playAudio
import core.api.removeAttribute
import core.game.interaction.InterfaceListener
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.world.map.Direction
import core.game.world.map.Location
import org.rs09.consts.Components
import org.rs09.consts.Sounds

/**
 * The wilderness entry interface used at the wilderness ditch and in the Edgeville dungeon
 */

class WildernessInterface : InterfaceListener {

    // this interface is used on the wilderness ditch and the gate to the wilderness dungeon below edgeville
    override fun defineInterfaceListeners() {
        on(Components.WILDERNESS_WARNING_382) { player, _, _, buttonID, _, _ ->
            closeInterface(player)
            if (buttonID != ENTER_BUTTON) {
                return@on true
            }
            if (getAttribute<Scenery?>(player, ATTR_DITCH, null) != null) {
                jumpWildyDitch(player)
            } else if (getAttribute<Scenery?>(player, ATTR_GATE, null) != null) {
                walkWildyGate(player)
            }
            return@on true
        }

        // increment the varbit that tracks if you've been to the wildy enough times to disable the toggle
        onOpen(Components.WILDERNESS_WARNING_382) { player, _ ->
            DoomsayerWarningToggle.incrementWarningCounter(player, DoomsayerWarningToggle.WILDY_WARN_VB)
            return@onOpen true
        }
    }

    companion object {

        private const val ENTER_BUTTON = 18
        private const val JUMP_WILDY_DITCH = 6132
        const val ATTR_DITCH = "wildy_ditch"
        const val ATTR_GATE = "wildy_gate"

        // the wilderness ditch north of edgeville/varrock
        fun jumpWildyDitch(player: Player) {
            val ditch = getAttribute<Scenery?>(player, ATTR_DITCH, null) ?: return
            removeAttribute(player, ATTR_DITCH)
            val l = ditch.location
            val x = player.location.x
            val y = player.location.y
            if (ditch.direction == Direction.NORTH || ditch.direction == Direction.SOUTH) {
                if (y <= l.y) {
                    forceMove(player, Location(x, l.y - 1, 0), Location(x, l.y + 2, 0), 0, 60, anim = JUMP_WILDY_DITCH)
                } else {
                    forceMove(player, Location(x, l.y + 2, 0), Location(x, l.y - 1, 0), 0, 60, anim = JUMP_WILDY_DITCH)
                }
            } else {
                if (x > l.x) {
                    forceMove(player, Location(l.x + 2, y, 0), Location(l.x - 1, y, 0), 0, 60, anim = JUMP_WILDY_DITCH)
                } else {
                    forceMove(player, Location(l.x - 1, y, 0), Location(l.x + 2, y, 0), 0, 60, anim = JUMP_WILDY_DITCH)
                }
            }
            playAudio(player, Sounds.JUMP2_2462, 10, 30)
        }

        // the gate in edgeville dungeon
        fun walkWildyGate(player: Player) {
            // get scenery, remove attribute, move player
            val gate = getAttribute<Scenery?>(player, ATTR_GATE, null) ?: return
            removeAttribute(player, ATTR_GATE)
            handleAutowalkDoor(player, gate)
        }
    }
}
