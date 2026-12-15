package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_HARO
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_INTRO_VELIAF
import core.api.getQuestStage
import core.api.setAttribute
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Harold Evans, In Search of the Myreque quest.
 * A member of the Myreque.
 */

class HaroldEvansDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.HAROLD_EVANS_1571), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, HaroldEvansDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class HaroldEvansDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // while you talk to everyone
                ROUTE_INTRO_VELIAF -> loadLabel(player, "afterveli")

                // harold dies during the cutscene, so not much dialogue here
                else -> loadLabel(player, "beforeveli")
            }
        }

        // before speaking to veliaf
        label("beforeveli")
        npc("Hail and well met, friend! You'd better go and introduce yourself to Veliaf. But after come and have a chat if you've a mind to.")
        goto("end")

        // after speaking to veliaf
        label("afterveli")
        npc("Well met, friend! My name's Harold... nice to meet a fellow soldier. Just joined us have you?")
        exec { player, _ ->
            setAttribute(player, ATTR_HARO, true)
        }
        player("Not exactly! I am @name. I'd like to ask a few questions if that's okay.")
        npc("Sure, go ahead. I'll answer as best I can.")
        options(
            DialogueOption("beach", "What's your job here?"),
            DialogueOption("squad goals", "What can you tell me about your squad?"),
            DialogueOption("what up", "What's your grasp of the situation, soldier?"),
            DialogueOption("do you know you're about to get demolished by a vampyre", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("beach")
        npc("I generally do what Veliaf orders. Taking a bridge, defending a tactical retreat... you name it, I'm usually in the thick of it. It's funny, I seem to cheat death most of the time.")
        options(
            DialogueOption("squad goals", "What can you tell me about your squad?"),
            DialogueOption("what up", "What's your grasp of the situation, soldier?"),
            DialogueOption("do you know you're about to get demolished by a vampyre", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("squad goals")
        npc("They're all good soldiers, though they're pretty much a bunch of irregulars. I consider them a good squad, ready to leap into the fray if needed, but we're seriously outnumbered by the Drakans and their brood.")
        npc("Most fights we have to improvise but this bunch are very", "good at that. That young lad over there, Ivan Strom, he", "saved our bacon in the last encounter by his faith in", "Saradomin... he weakened the Juves and we ran for it!")
        player("Juves? What are they?")
        npc("It's short for 'juvenile', that's the stage that those vampyres were at in the forest. They've only recently become vampyric and they're pretty inexperienced.")
        npc("However, they're stronger and faster than many well trained militia men, and twice as bloodthirsty.")
        options(
            DialogueOption("beach", "What's your job here?"),
            DialogueOption("what up", "What's your grasp of the situation, soldier?"),
            DialogueOption("do you know you're about to get demolished by a vampyre", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("what up")
        npc("The situation is grave, it would be dangerous to think", "differently. We're really up against it here, but we", "have no choice: this is a battle for our right to exist", "and we need to employ any tactics to achieve our goal.")
        options(
            DialogueOption("beach", "What's your job here?"),
            DialogueOption("squad goals", "What can you tell me about your squad?"),
            DialogueOption("do you know you're about to get demolished by a vampyre", "Have you heard any rumours?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("do you know you're about to get demolished by a vampyre")
        npc("Yes, I hear them all the time. Thankfully, I don't pay any attention to them.")
        options(
            DialogueOption("beach", "What's your job here?"),
            DialogueOption("squad goals", "What can you tell me about your squad?"),
            DialogueOption("what up", "What's your grasp of the situation, soldier?"),
            DialogueOption("end", "Ok, thanks."),
        )
    }
}