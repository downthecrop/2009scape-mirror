package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_STARTED
import core.api.getQuestStage
import core.api.isQuestComplete
import core.api.sendDialogue
import core.api.sendMessage
import core.api.setQuestStage
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Vanstrom Klause, the Myreque quest series.
 * Start point for In Search of the Myreque.
 */

class VanstromKlauseDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.VANSTROM_KLAUSE_1577), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, VanstromKlauseDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class VanstromKlauseDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                ROUTE_UNSTARTED -> loadLabel(player, "start")
                else -> loadLabel(player, "during quest")
            }
        }

        // before quest
        label("start")
        npc("Hello there, how goes it stranger?")
        player("Quite well thanks for asking, how about you?")
        npc("Hmm, well, I am a little concerned about some friends of mine, they're in dire need of some assistance, but I'm at a loss as to how I can help them.")
        options(
            DialogueOption("what friends", "What friends are these?"), // spoiler they are not his friends
            DialogueOption("why help", "Why do they need help? Are they in trouble?"), // they will be in trouble soon
            DialogueOption("end", "I wish I could help, but I'm busy at the moment."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("what friends")
        npc("It's a personal tragedy that I have yet to meet them in the flesh. But their exploits make mouth watering hero stories...the real meat and drink of high adventure and daring...so they say.")
        player("What does that mean exactly? I mean, I have some stories. I'm quite a hero myself, you may actually be talking about me?")
        npc("They're regarded as heroes in Morytania, though some people see them as vigilantes. The local villagers call them the 'Myreque'. Some people call them terrorists while others call them freedom fighters!")
        options(
            DialogueOption("why help", "Why do they need help? Are they in trouble?"),
            DialogueOption("end", "I wish I could help, but I'm busy at the moment."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("why help")
        npc("I should imagine that heroes of such high calibre are almost always in some sort of trouble, wouldn't you? There's always some evil heel ready to grind the face of humanity into the dirt?") // authentic ?, looks weird
        npc("However, the Myreque are almost certainly able to handle themselves...given the tools! I hear they're short of weapons, I was hoping to do it myself but I find that I'm rather short of time and ability!")
        player("What help do you hope to give to them?")
        npc("I'd have taken some weapons to them!")
        player("What kind of weapons do they need?")
        npc("Steel I believe. All six of them require steel weapons. I would have suggested a longsword, two shortswords, a dagger, a mace and a warhammer.")
        options(
            DialogueOption("end", "I wish I could help, but I'm busy at the moment."),
            DialogueOption("help", "Perhaps I could help you out here.", "Perhaps I could help you out here. Maybe I could take these weapons to the Myreque."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("help")
        npc("Oh yes, well that would be very nice of you! Are you sure you want to help out?")
        options(
            DialogueOption("what do", "What would I have to do?"),
            DialogueOption("what weapons", "What weapons do I need to get?"),
            DialogueOption("where weapons", "Where do I need to take the weapons?"),
            DialogueOption("yes", "Yes, I'll do it!"),
            DialogueOption("end", "Sorry, I can't do it!"),
        )

        label("what do")
        npc("Well, some freedom fighters, called the Myreque, require some weapons. You'd need to get the weapons they require and give them to the freedom fighters.")
        options(
            DialogueOption("what weapons", "What weapons do I need to get?"),
            DialogueOption("where weapons", "Where do I need to take the weapons?"),
            DialogueOption("yes", "Yes, I'll do it!"),
            DialogueOption("end", "Sorry, I can't do it!"),
        )

        label("what weapons")
        npc("Well, I'm sure the following will be fine: a longsword, two swords, a dagger, a mace and a warhammer. All the items should be made of steel.")
        npc("You would also have to fund the costs of this yourself and once you've found them, I'll be sure to give you a nice surprise in return for your help.")
        options(
            DialogueOption("what do", "What would I have to do?"),
            DialogueOption("where weapons", "Where do I need to take the weapons?"),
            DialogueOption("yes", "Yes, I'll do it!"),
            DialogueOption("end", "Sorry, I can't do it!"),
        )

        label("where weapons")
        npc("I believe there's a boatman in Mort'ton who can show you the way. I'm sure if you use your powers of persuasion you can get some information out of him! The Myreque have a lot of sympathisers.")
        options(
            DialogueOption("what do", "What would I have to do?"),
            DialogueOption("what weapons", "What weapons do I need to get?"),
            DialogueOption("yes", "Yes, I'll do it!"),
            DialogueOption("end", "Sorry, I can't do it!"),
        )

        label("yes")
        exec { player, _ ->
            if (isQuestComplete(player, Quests.NATURE_SPIRIT)) {
                setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_STARTED)
                loadLabel(player, "req")
            } else {
                loadLabel(player, "noreq")
            }
        }

        label("req")
        npc("That's great news my friend, really great news! Perhaps the many peoples of Morytania now have an additional hero that they can come to rely upon?")
        goto("end")

        label("noreq")
        exec { player, _ ->
            end()
            sendMessage(player, "You do not meet the requirements to start : 'In Search of the Myreque'.")
            sendDialogue(player, "You do not meet the requirements to start : 'In Search of the Myreque'.")
        }

        // during quest (he disappears after, and his NPC becomes "STRANGER_1576")
        label("during quest")
        npc("Hello again, how's the quest going?")
        player("What am I supposed to do again?")
        npc("You've forgotten already? Ha! That's funny! But I do understand, my memory isn't what it was!")
        npc("It would be great if you could get some steel weapons and take them to the Myreque, the boatman in Mort'ton should be able to help you find them. But you may need to be a bit persuasive!")
        goto("end")
    }
}