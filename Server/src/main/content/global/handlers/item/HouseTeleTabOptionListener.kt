package content.global.handlers.item

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.link.TeleportManager
import core.game.node.item.Item
import org.rs09.consts.Items

class HouseTeleTabOptionListener : InteractionListener {
    override fun defineListeners() {
        on(Items.TELEPORT_TO_HOUSE_8013, IntType.ITEM, "break") { player, node ->
            val hasHouse = player.houseManager.location.exitLocation != null
            if (!hasHouse) {
                sendMessage( player, "You must have a house to teleport to before attempting that.")
                return@on false
            }
            closeInterface(player)
            lock(player, 4)
            if (inInventory(player, node.id)) {
                player.houseManager.constructInstance(false)
                val location = player.houseManager.getEnterLocation()!!
                if (teleport(player, location, TeleportManager.TeleportType.TELETABS)) {
                    removeItem(player, Item(node.id, 1))
                    queueScript(player, 4, QueueStrength.SOFT) { _ ->
                        player.houseManager.enter(player, false)
                        return@queueScript stopExecuting(player)
                    }
                }
            }
            return@on true
        }
    }
}
