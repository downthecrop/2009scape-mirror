package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_SANI
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_INTRO_VELIAF
import core.api.getQuestStage
import core.api.setAttribute
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Sani Piliu, In Search of the Myreque quest.
 * A member of the Myreque.
 */

class SaniPiliuDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.SANI_PILIU_1570), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, SaniPiliuDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class SaniPiliuDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // while you talk to everyone
                ROUTE_INTRO_VELIAF -> loadLabel(player, "afterveli")

                // sani dies during the cutscene, so not much dialogue here
                else -> loadLabel(player, "beforeveli")
            }
        }

        // before speaking to veliaf
        label("beforeveli")
        npc("Hi there... you're new here, aren't you? You'd best go and talk with Veliaf. But afterwards, I'd love to introduce myself properly.")
        goto("end")

        // after speaking to veliaf
        label("afterveli")
        npc("Hello... very nice to meet you! My name is Sani Piliu, what's yours?")
        player("I am known as @name; nice to meet you, Sani.")
        exec { player, _ ->
            setAttribute(player, ATTR_SANI, true)
        }
        npc("The pleasure's all mine! Excuse me for being forward, but you somehow seem different to other people, somehow more determined. I sense a powerful aura... sorry, that must seem really strange?") // aura farming
        player("Well, perhaps a little; but it's nice of you to say so in any case. I'd like to ask a few questions if that's alright.")
        npc("Sure, go ahead, I'll answer as best I can.")
        options(
            DialogueOption("girl u cute", "Tell me a bit about yourself."),
            DialogueOption("what up", "What can you tell me about the Myreque?"),
            DialogueOption("swamp lyf", "What's going on in Morytania?"),
            DialogueOption("can i get your address", "Is this your main camp?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("girl u cute")
        npc("There's not much to tell, really. I was about nine years", "old when my family was ripped to pieces by a vampyre", "attack. One day a happy member of a loving family,", "the next day an orphan living a hand to mouth existence.")
        npc("Somehow I managed to get by, eking out a living wherever", "I could. People took pity on me, I earned food by", "helping people out. Before too long I was quite adept", "at helping myself, other people appreciated my skills.")
        npc("I bumped into Veliaf in Canifis. He saw that I would be an", "asset to the resistance so I joined. I want to fight back", "against those killers who took my family. One day I", "may even escape to the west across the Salve! Who knows?")
        options(
            DialogueOption("what up", "What can you tell me about the Myreque?"),
            DialogueOption("swamp lyf", "What's going on in Morytania?"),
            DialogueOption("can i get your address", "Is this your main camp?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("what up")
        npc("As far as I know, Veliaf is one of two Lieutenants who report to another soldier called Calsidiu. While we don't advertise the fact, there are quite a lot of people in Morytania who want to put up a fight.")
        npc("Our current operations are merely trying to find a weakness in the Drakans' hierarchy and perhaps get a spy in there. We need to find out how to kill them before we then take the war to them.")
        player("You make it sound easy!")
        npc("With determination you can achieve great things. However, Veliaf always tells us not to underestimate the enemy. After those juvenile vampyres discovered us in the forest, it's a mistake I won't be making again.")
        options(
            DialogueOption("girl u cute", "Tell me a bit about yourself."),
            DialogueOption("swamp lyf", "What's going on in Morytania?"),
            DialogueOption("can i get your address", "Is this your main camp?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("swamp lyf")
        npc("Lowerniel Drakan and his siblings collect blood tithes", "from the locals as a way of controlling the population", "and keeping their brood happy. Sanguinesti and Castle", "Drakan hold sway over all the inhabitants of Morytania.")
        npc("We're nothing more than an ill-organised rabble, but we're determined to fight against these evil monsters. We won't just offer our family members to the Drakans for a weekly snack, we're going to fight back!")
        options(
            DialogueOption("girl u cute", "Tell me a bit about yourself."),
            DialogueOption("what up", "What can you tell me about the Myreque?"),
            DialogueOption("can i get your address", "Is this your main camp?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("can i get your address")
        npc("It's our only camp! At least, I don't know of any others.")
        options(
            DialogueOption("girl u cute", "Tell me a bit about yourself."),
            DialogueOption("what up", "What can you tell me about the Myreque?"),
            DialogueOption("swamp lyf", "What's going on in Morytania?"),
            DialogueOption("end", "Ok, thanks."),
        )
    }
}