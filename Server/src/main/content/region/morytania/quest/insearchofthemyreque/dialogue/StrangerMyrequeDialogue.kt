package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import core.api.finishQuest
import core.api.isQuestComplete
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.FacialExpression
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Stranger, In Search of the Myreque quest.
 * Replaces the spot in the inn where Vanstrom Klause was.
 */

class StrangerMyrequeDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.STRANGER_1576), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, StrangerMyrequeDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class StrangerMyrequeDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            if (isQuestComplete(player, Quests.IN_SEARCH_OF_THE_MYREQUE)) {
                loadLabel(player, "fck u")
            } else {
                loadLabel(player, "hi")
            }
        }

        // during quest
        label("hi")
        npc("Hello friend? What can I do for you?")
        player("Oh, sorry, I thought you were someone else.")
        npc(FacialExpression.ASKING, "Who did you think I was?")
        player("I thought you were that dirty murderer Vanstrom.")
        npc(FacialExpression.AMAZED, "Woah, it sounds like you've got a score to settle!")
        player(FacialExpression.ANGRY, "I definitely have!")
        exec { player, _ ->
            // quest complete!
            finishQuest(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
        }
        goto("end")


        // after quest
        label("fck u")
        npc("I think we've been through this before, haven't we?")
        goto("end")
    }

}