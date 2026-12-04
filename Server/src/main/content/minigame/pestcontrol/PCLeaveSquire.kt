package content.minigame.pestcontrol

import core.api.teleport
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import org.rs09.consts.NPCs

class PCLeaveSquire : InteractionListener {
    companion object {
        fun leaveGame(player: Player, node: Node): Boolean {
            val session: PestControlSession? = player.getExtension(PestControlSession::class.java)
            if (session != null) {
                val dock: Location = session.activity.getLeaveLocation()
                player.removeExtension(PestControlSession::class.java)
                player.fullRestore()
                teleport(player, dock)
                return true
            }
            return false
        }
    }

    override fun defineListeners() {
        on(NPCs.SQUIRE_3781, IntType.NPC, "leave", handler = Companion::leaveGame)
        on(NPCs.SQUIRE_3781, IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, PCLeaveSquireDialogue(), node.asNpc())
            return@on true
        }
    }

    class PCLeaveSquireDialogue : DialogueLabeller() {
        var lastOption = 0
        override fun addConversation() {
            npc("Be quick, we're under attack! ")
            goto("MainOptions")

            label("MainOptions")
            options(
                DialogueOption("Happening", "What's going on?", optionIf = { _, _ -> lastOption != 1 }),
                DialogueOption("Repair", "How do I repair things?", optionIf = { _, _ -> lastOption != 2 }),
                DialogueOption("Leave", "I want to leave."),
                DialogueOption("End", "I'd better get back to it then.")
            )

            label("Happening")
            npc(
                "This island is being invaded by outsiders and the Void",
                "Knight over there is using a ritual to unsummon their portals.",
                "We must defend the Void Knight at all costs, however",
                "if you get an opening you can destroy the portals yourself."
            )
            /*"This island is being invaded by outsiders and the Void",
            "Knight over there is using a ritual to unsummon their",
            "portals. We must defend the Void Knight at all costs.",
            "however if you get an opening you can destroy the portals."
            This is the original text from the SquireDialogue.java file
            currently used text is consistent with both rs3 and osrs transcripts
            TODO find source for authentic dialogue and line breaks from era
            */
            exec { _, _ -> lastOption = 1 }
            goto("MainOptions")

            label("Repair")
            npc("There are trees on the island. You'll need to chop them down for logs and use a hammer to repair the defences. Be careful tough, the trees here don't grow back very fast so your resources are limited!")
            exec { _, _ -> lastOption = 2 }
            goto("MainOptions")

            label("Leave")
            npc("Away you go then, the lander will take you back.")
            exec { player, node -> leaveGame(player, node) }
        }
    }
}