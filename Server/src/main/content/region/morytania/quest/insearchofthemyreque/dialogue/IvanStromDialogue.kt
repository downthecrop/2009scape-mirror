package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_IVAN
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
 * Ivan Strom, In Search of the Myreque quest.
 * A member of the Myreque.
 */

class IvanStromDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.IVAN_STROM_1574), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, IvanStromDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class IvanStromDialogueFile : DialogueLabeller() {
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
        npc("Oh--er... hello... greetings that is... sorry... you need to speak to Veliaf first. I'm not sure if I'm supposed to be talking to you.")
        goto("end")

        // after speaking to veliaf
        label("afterveli")
        player("Greetings! My name is @name.", "Veliaf said that I should introduce myself", "to all members of the Myreque.")
        exec { player, _ ->
            setAttribute(player, ATTR_IVAN, true)
        }
        npc("Veliaf says it's okay for me to talk to you. My name is Ivan, nice to meet you.")
        player("Would you mind if I ask you a few questions?")
        npc("Yeah, I suppose so, but I don't know how much I can help.")
        options(
            DialogueOption("wat", "What are you doing here?"),
            DialogueOption("myq", "What can you tell me about the Myreque?"),
            DialogueOption("mory", "What do you know about Morytania?"),
            DialogueOption("tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("wat")
        npc("I'm not sure really. I should really be at the temple to Saradomin, but Veliaf says that the trip's too dangerous. I am a trainee cleric of Saradomin. I hope one day to serve him as faithfully as all his priests.")
        options(
            DialogueOption("myq", "What can you tell me about the Myreque?"),
            DialogueOption("mory", "What do you know about Morytania?"),
            DialogueOption("tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("myq")
        npc("Well, they're certainly brave and they're prepared to put up a fight against the evil of the Drakan clan. I'm proud to be associated with them, but with my poor skills I worry that I will let them down.")
        options(
            DialogueOption("wat", "What are you doing here?"),
            DialogueOption("mory", "What do you know about Morytania?"),
            DialogueOption("tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("mory")
        npc("It's a lost land ruled by the evil Drakans. People cling to each other in fear every week when the blood tithes are to be paid. With Saradomin's help we'll bring light back to this dark land.")
        options(
            DialogueOption("wat", "What are you doing here?"),
            DialogueOption("myq", "What can you tell me about the Myreque?"),
            DialogueOption("tea", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tea")
        npc("I'm sorry my friend, but I spend most of my free time in prayer to Saradomin. I prefer to cleanse my soul in case he should wish that I serve him closer.")
        options(
            DialogueOption("wat", "What are you doing here?"),
            DialogueOption("myq", "What can you tell me about the Myreque?"),
            DialogueOption("mory", "What do you know about Morytania?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("dead")
        npc("Oh, thank Saradomin you managed to kill that awful beast! It was so horrible seeing Sani and Harold killed right in front of my own eyes!")
        player("I'm so sorry for your loss. If there's anything I can do, please let me know.")
        npc("I think you've done enough already, bringing that monster Vanstrom here.") // wow, fuck.
        goto("end")
    }
}