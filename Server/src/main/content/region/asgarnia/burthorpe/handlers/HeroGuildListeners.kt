package content.region.asgarnia.burthorpe.handlers

import content.data.EnchantedJewellery
import content.data.Quests
import content.global.skill.summoning.familiar.Familiar
import core.api.*
import core.game.global.action.DoorHelper
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.item.Item
import org.rs09.consts.Animations
import org.rs09.consts.Items
import org.rs09.consts.NPCs
import org.rs09.consts.Scenery

class HeroGuildListeners : InteractionListener {

    override fun defineDestinationOverrides() {
        setDest(IntType.SCENERY, intArrayOf(Scenery.DOOR_2624, Scenery.DOOR_2625)) { player, node ->
            return@setDest DoorHelper.getDestination(player, node.asScenery())
        }
    }

    override fun defineListeners() {
        on(intArrayOf(Scenery.DOOR_2624, Scenery.DOOR_2625), IntType.SCENERY, "open") { player, node ->
            if (isQuestComplete(player, Quests.HEROES_QUEST)) {
                handleDoor(player, node.asScenery())
            }
            return@on true
        }

        onUseWith(IntType.SCENERY, dragonstoneJewellery, Scenery.FOUNTAIN_OF_HEROES_36695, handler = ::recharge)

        onUseWith(IntType.NPC, glories, NPCs.GEYSER_TITAN_7339, NPCs.GEYSER_TITAN_7340, handler = ::recharge)
    }

    companion object {
        val glories = EnchantedJewellery.AMULET_OF_GLORY.ids + EnchantedJewellery.AMULET_OF_GLORY_T.ids
        val dragonstoneJewellery = glories + EnchantedJewellery.SKILLS_NECKLACE.ids + EnchantedJewellery.COMBAT_BRACELET.ids

        /**
         * Recharges dragonstone jewellery.
         * @param player the player whose jewellery to recharge.
         * @param used the jewellery item to recharge.
         * @param with the node that is facilitating the recharge.
         * @return true if the action was handled, false if not handled.
         */
        private fun recharge(player: Player, used: Node, with: Node): Boolean {
            if (used !is Item) return false
            if (used.id !in glories && !hasRequirement(player, Quests.LEGENDS_QUEST)) return true // TODO: remove non-glory functionality from the fountain when Legends' Quest is implemented
            val jewellery = EnchantedJewellery.idMap.getValue(used.id)
            val recharged = jewellery.ids[0].asItem()
            val name      = jewellery.getJewelleryName(used)
            lock(player, 1)
            if (with is Familiar) {
                if (!player.familiarManager.isOwner(with)) return false
                sendMessage(player, "Your titan recharges the ${name.lowercase()}.") // TODO: remove this inauthentic message once we add titan dialogue
                animate(with, Animations.GEYSER_TITAN_RECHARGE_7882)
                chargeAllGlories(player)
                // TODO: Add Titan dialogue https://www.youtube.com/watch?v=LdSiVKcPoDk
            } else {
                animate(player, Animations.HUMAN_TAKE_ITEM_832)
                sendMessage(player, "You dip the ${name.lowercase()} in the fountain...")
                if (used.id in glories) {
                    if (chargeAllGlories(player) > 1) {
                        sendItemDialogue(player, Items.AMULET_OF_GLORY_1704, "You feel a power emanating from the fountain as it recharges all your amulets. You can now rub the amulets to teleport and wear them to get more gems whilst mining.")
                    } else {
                        sendItemDialogue(player, Items.AMULET_OF_GLORY_1704, "You feel a power emanating from the fountain as it recharges your amulet. You can now rub the amulet to teleport and wear it to get more gems whilst mining.")
                    }
                } else { // TODO: This branch is vestigial after Legends' Quest totem is added
                    if (getItemFromContainerSlot(player, Container.INVENTORY, used.slot) != used) return true
                    replaceSlot(player, used.slot, recharged, used)
                }
            }
            return true
        }

        /**
         * Recharges all glories on a player's person.
         * @param player the player to recharge all the glories of.
         * @return the number of glories recharged.
         */
        private fun chargeAllGlories(player: Player): Int {
            var recharged: Item
            var count = 0
            for (item in player.inventory.toArray()) {
                if (item == null || item.id !in glories) continue
                recharged = EnchantedJewellery.idMap.getValue(item.id).ids[0].asItem()
                if (item.id != recharged.id) {
                    replaceSlot(player, item.slot, recharged)
                    count++
                }
            }
            if (anyInEquipment(player, *glories)) {
                val glory = getItemFromEquipment(player, EquipmentSlot.NECK)!!
                recharged = EnchantedJewellery.idMap.getValue(glory.id).ids[0].asItem()
                if (glory.id != recharged.id) {
                    replaceSlot(player, glory.slot, recharged, container = Container.EQUIPMENT)
                    count++
                }
            }
            return count
        }
    }
}