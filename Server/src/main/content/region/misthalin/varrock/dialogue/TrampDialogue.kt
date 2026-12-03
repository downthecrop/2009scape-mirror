package content.region.misthalin.varrock.dialogue

import core.api.*
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.system.timer.RSTimer
import core.game.world.repository.Repository.getPlayerByUid
import org.rs09.consts.Items
import org.rs09.consts.NPCs

/**
 * Dialogue for the Tramp who wanders Varrock and is not named Charlie.
 * @author Bishop
 */

class TrampDialogue : InteractionListener {
    override fun defineListeners() {
        on(NPCs.TRAMP_11, IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, TrampDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

private var hatedPlayerUid = 0

class TrampDialogueFile : DialogueLabeller() {

    companion object {
        private const val ATTRIBUTE_TRAMP = "tramp:rejected"
        private fun registerHatedPlayer(player: Player, npc: NPC) {
            hatedPlayerUid = player.details.uid
            getOrStartTimer<TrampSlanderTimer>(npc)
            setAttribute(player, ATTRIBUTE_TRAMP, true)
        }
    }

    override fun addConversation() {
        exec { player, _ ->
            if (getAttribute(player, ATTRIBUTE_TRAMP, false)) {
                loadLabel(player, "second_chance")
            }
        }
        npc("Got any spare change, mate?")
        goto("money_check")

        label("second_chance")
            npc("I know I've asked you before, but have you any spare change this time?")
            goto("money_check")

        label("money_check")
            exec { player, npc ->
                if (!inInventory(player, Items.COINS_995)) {
                    registerHatedPlayer(player, npc)
                    loadLabel(player, "broke")
                }
            }
            goto("menu")

        label("menu")
            options(
                DialogueOption("yes", "Yes, I can spare a little money."),
                DialogueOption("no",  "Sorry, you'll have to earn it yourself, just like I did."),
                title = "What would you like to say?"
            )

        label("yes")
            exec { player, npc ->
                if (!removeItem(player, Items.COINS_995)) {
                    registerHatedPlayer(player, npc)
                    loadLabel(player, "end")
                } else {
                    removeTimer<TrampSlanderTimer>(npc)
                }
            }
            npc("Thanks, mate!")

        label("no")
            exec { player, npc ->
                registerHatedPlayer(player, npc)
            }
            npc("Please yourself.")

        label("broke")
            player("I haven't got any.")
            npc("Yeah, right, they all say that.")
    }

}

class TrampSlanderTimer : RSTimer(25, "tramp-slander") {
    override fun run(entity: Entity): Boolean {
        if (entity !is NPC) return false
        val target = getPlayerByUid(hatedPlayerUid) ?: return false
        val gender = if (target.isMale) "he's" else "she's"
        listOf(
            "Don't ask ${target.username} for anything - $gender stingy!",
            "I hate ${target.username}!",
            "${target.username} is mean!"
        ).random().let {
            sendChat(entity, it)
        }
        return true
    }
}