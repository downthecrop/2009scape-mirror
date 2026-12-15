package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_RADI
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
 * Radigad Ponfit, In Search of the Myreque quest.
 * A member of the Myreque.
 */

class RadigadPonfitDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.RADIGAD_PONFIT_1572), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, RadigadPonfitDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class RadigadPonfitDialogueFile : DialogueLabeller() {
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
        npc("Greetings, friend! Once you've introduced yourself to Veliaf please feel free to chat with me...")
        goto("end")

        // after speaking to veliaf
        label("afterveli")
        npc("Ah, it's @name. I see you've introduced yourself to Veliaf, good! Now, how can I be of service to you?")
        exec { player, _ ->
            setAttribute(player, ATTR_RADI, true)
        }
        player("Do you mind if I ask a few questions?")
        npc("Sure, go ahead. I'll answer as best I can.")
        options(
            DialogueOption("jerb", "What's your job here?"),
            DialogueOption("myr", "What can you tell me about the Myreque?"),
            DialogueOption("dreams", "What're your plans for the future?"),
            DialogueOption("rumor", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("jerb")
        npc("I'm a bit of an all-rounder and help Veliaf where I can. I've relied on his sword arm many a time, and I like to think that he can rely on mine.")
        options(
            DialogueOption("myr", "What can you tell me about the Myreque?"),
            DialogueOption("dreams", "What're your plans for the future?"),
            DialogueOption("rumor", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("myr")
        npc("We're just developing the resistance against the Drakans", "and the rest of the Vampyric entourage. We're seriously", "outnumbered. Veliaf doesn't like to hear us saying", "'hopeless' but that's our situation at the minute.")
        options(
            DialogueOption("jerb", "What's your job here?"),
            DialogueOption("dreams", "What're your plans for the future?"),
            DialogueOption("rumor", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("dreams")
        npc("I'm not really sure. I guess Veliaf might know that,", "however I hope that more people will join the ranks and", "take the fight to the dead hearts of our vampyric foe", "so that we might one day reclaim our right to exist.")
        options(
            DialogueOption("jerb", "What's your job here?"),
            DialogueOption("myr", "What can you tell me about the Myreque?"),
            DialogueOption("rumor", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("rumor")
        npc("I have. Something you might find interesting is that our enigmatic leader 'Safalaan' has connections inside the Drakan Clan. I'm not sure how true that is but it would be great!")
        options(
            DialogueOption("jerb", "What's your job here?"),
            DialogueOption("myr", "What can you tell me about the Myreque?"),
            DialogueOption("dreams", "What're your plans for the future?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("dead")
        player("Are you alright?")
        npc("Yeah, I'm fine, thanks. You certainly proved yourself against that unearthly monster that Vanstrom conjured. I'm sorry I can't be more upbeat, but I'm very sad about Harold and Sani.")
        npc("It's terrible to see your comrades cut down in combat, especially those two. They were still so very young.")
        goto("end")

    }

}