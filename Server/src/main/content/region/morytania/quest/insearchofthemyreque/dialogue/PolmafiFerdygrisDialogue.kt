package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_POLM
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AMBUSH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_TUNNELS
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_INTRO_VELIAF
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_START_CUTSCENE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import core.api.getQuestStage
import core.api.sendMessage
import core.api.setAttribute
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Polmafi Ferdygris, In Search of the Myreque quest.
 * A member of the Myreque.
 */

class PolmafiFerdygrisDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.POLMAFI_FERDYGRIS_1573), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, PolmafiFerdygrisDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class PolmafiFerdygrisDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // before talking to Veliaf
                in ROUTE_UNSTARTED..ROUTE_ENTERED_TUNNELS -> loadLabel(player, "beforeveli")

                // while you talk to everyone
                ROUTE_INTRO_VELIAF -> loadLabel(player, "afterveli")

                // during the hellhound fight
                in ROUTE_START_CUTSCENE..ROUTE_AMBUSH -> sendMessage(player, "This person isn't able to talk to you at this time.")

                // after the fight
                else -> loadLabel(player, "dead")
            }
        }

        // before speaking to veliaf
        label("beforeveli")
        npc("Good day. You should quickly introduce yourself to Veliaf - after that I'll be happy to have a chat with you.")
        goto("end")

        // after speaking to veliaf
        label("afterveli")
        npc("Good! Now that you've introduced yourself to Veliaf and observed proper protocol, I'll be happy to chat with you. Now, please tell me... what can I do for you?")
        exec { player, _ ->
            setAttribute(player, ATTR_POLM, true)
        }
        player("Do you mind if I ask a few questions?")
        npc("Not at all, I'm sure I'll be able to help; and if I can't, I'll tell you so.")
        options(
            DialogueOption("tf u doin here", "What are you doing here?"),
            DialogueOption("tf deez boiz doin", "What can you tell me about the Myreque?"),
            DialogueOption("tf is up w ths place", "What do you know about Morytania?"),
            DialogueOption("gimme dat tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tf u doin here")
        npc("I am the key advisor to Veliaf. He seeks my council on many issues before we engage the enemy. Not that we would be doing that any time soon... the situation is somewhat difficult and terrifying at the moment.")
        npc("However, we must always remember, 'All that is required for evil to survive is for good people to do nothing.'")
        options(
            DialogueOption("tf deez boiz doin", "What can you tell me about the Myreque?"),
            DialogueOption("tf is up w ths place", "What do you know about Morytania?"),
            DialogueOption("gimme dat tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tf deez boiz doin")
        npc("Well, we have a hierarchical chain of command. Veliaf reports to Calsidiu who is considered the head of the armed resistance against the Drakans.")
        npc("I've also heard people talking about a spiritual man who inspires many people to join the resistance. He's said to be very influential with supposed contacts within the Drakan clan.")
        options(
            DialogueOption("tf u doin here", "What are you doing here?"),
            DialogueOption("tf is up w ths place", "What do you know about Morytania?"),
            DialogueOption("gimme dat tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tf is up w ths place")
        npc("It has a rugged landscape, situated to the east of the River Salve. Primary occupants seem to be human in appearance, but are in fact large vampyric predators.")
        npc("They maintain a stock of human villages in the same way that humans keep cattle. Weekly blood tithes are paid to the Vampyric overlord Drakan in return for moderate safety.")
        options(
            DialogueOption("tf u doin here", "What are you doing here?"),
            DialogueOption("tf deez boiz doin", "What can you tell me about the Myreque?"),
            DialogueOption("gimme dat tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("gimme dat tea")
        npc("Yes, I hear them all the time, but they're usually neither correct nor even all that interesting. I suspect that we will be looking to make a strike against the human sympathisers some time soon.")
        options(
            DialogueOption("tf u doin here", "What are you doing here?"),
            DialogueOption("tf deez boiz doin", "What can you tell me about the Myreque?"),
            DialogueOption("tf is up w ths place", "What do you know about Morytania?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("dead")
        npc("I'm so sad since Sani and Harold were killed. The Myreque will be lonelier without them. Still, at least they didn't suffer.")
        player("My commiserations for your loss. I wish that there was something I could do to help.")
        npc("Don't worry. No one blames you. Anyone could have been tricked by Vanstrom. Whilst I mourn the loss of my comrades, it serves no useful purpose to blame anyone for it.")
        goto("end")
    }
}