package content.region.kandarin.dialogue

import content.global.activity.ttrail.CoordinateCluePlugin.Companion.hasCoordClue
import content.global.activity.ttrail.CoordinateClueScroll.Companion.ATTR_MURPH
import content.global.activity.ttrail.CoordinateClueScroll.Companion.ATTR_PROF
import core.api.*
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.entity.npc.NPC
import core.game.node.item.Item
import org.rs09.consts.Items
import org.rs09.consts.NPCs

class MurphyDialogue : InteractionListener {
    override fun defineListeners() {
        on(NPCs.MURPHY_464, IntType.NPC, "talk-to") { player, node ->
            // getting a sextant for Treasure Trails. Player must have a coord clue, talked to the observatory professor, and not have a sextant already.
            if (hasCoordClue(player) && getAttribute(player, ATTR_PROF, false) && !hasAnItem(player, Items.SEXTANT_2574).exists()) {
                openDialogue(player, MurphySextantDialogueFile(), node as NPC)
                return@on true
            } else {
                // normal dialogue
                openDialogue(player, MurphyTrawlerDialogueFile(), node as NPC)
                return@on true
            }
        }
    }
}

// dialogue for normal interactions (fishing trawler)
class MurphyTrawlerDialogueFile : DialogueLabeller() {
    override fun addConversation() {
        player("Good day to you sir.")
        npc("Well hello my brave adventurer.")
        player("What are you up to?")
        npc("Getting ready to go fishing of course. There's no time to waste!")
        npc("I've got all the supplies I need from the shop at the end of the pier. They sell good rope, although their bailing buckets aren't too effective.")
        exec { player, _ ->
            loadLabel(player, "options")
        }

        label("options")
        options(
            DialogueOption("fish", "What fish do you catch?"),
            DialogueOption("shit boat", "Your boat doesn't look too safe."),
            DialogueOption("help", "Could I help?")
        )

        label("fish")
        npc("I get all sorts, anything that lies on the sea bed, you never know what you're going to get until you pull up the net!")
        exec { player, _ ->
            loadLabel(player, "options")
        }

        label("shit boat")
        npc("That's because it's not, the darn thing's full of holes.")
        player("Oh, so I suppose you can't go out for a while?")
        npc("Oh no, I don't let a few holes stop an experienced sailor like me. I could sail these seas in a barrel, I'll be going out soon enough.")
        exec { player, _ ->
            loadLabel(player, "options")
        }

        label("help")
        npc("Well of course you can! I'll warn you though, the seas are merciless and without fishing experience you won't catch much.")
        npc("You need a fishing level of 15 or above to catch any fish on the trawler.")
        npc("On occasions the net rips, so you'll need some rope to repair it.")
        npc("Repairing the net is difficult in the harsh conditions so you'll find it easier with a higher Crafting level.")
        player("Right...ok.")
        npc("There's also a slight problem with leaks.")
        player("Leaks?!")
        npc("Nothing some swamp paste won't fix...")
        player("Swamp paste?")
        npc("Oh, and one more thing... I hope you're a good swimmer?")
        options(
            DialogueOption("leave", "Actually, I think I'll leave it."),
            DialogueOption("go", "I'll be fine, let's go."),
            DialogueOption("swamp", "What's swamp paste?")
        )

        label("leave")
        npc("Bloomin' land lovers!!!")

        label("go")
        npc("Aye aye! Meet me on board the trawler. I just need to get a few things together.")

        label("swamp")
        npc("Swamp tar mixed with flour which is then heated over a fire.")
        player("Where can I find swamp tar?")
        npc("Unfortunately the only supply of swamp tar is in the swamps below Lumbridge.") // fake news, bro has obv. has not done priest in peril
    }
}

// dialogue for treasure trails (obtaining sextant)
class MurphySextantDialogueFile : DialogueLabeller() {
    override fun addConversation() {
        exec { player, _ ->
            if (!getAttribute(player, ATTR_MURPH, false)) {
                // obtaining a sextant for the first time
                loadLabel(player, "hellothere")
            } else {
                // re-obtaining a sextant
                loadLabel(player, "lostit")
            }
        }

        label("hellothere")
        player("Ahoy there!")
        npc("Ahoy!")
        player("I'm trying to learn how to be a navigator.")
        npc("Well, you've come to the right place, m'hearty! What do you need to know?")
        player("The professor said that I need to have a sextant. Do you know where I can get one?")
        npc("Hmm. I used to have a sextant when I was a young fella.")
        player("Do you still have it?")
        npc("Aye.")
        player("Could I have it?")
        npc("Aye.")
        item(item = Item(Items.SEXTANT_2574), message = "Murphy has given you his old sextant.")
        exec { player, _ ->
            setAttribute(player, ATTR_MURPH, true)
            addItemOrDrop(player, Items.SEXTANT_2574)
        }
        player("Don't you still need it?")
        npc("I can tell from the taste of the sea spray where I am, m'hearty!")
        player("Wow!")

        label("lostit")
        player("I've lost that sextant you gave me.")
        npc("You're in luck, matey! I found a sextant in my net the last time I went out!")
        item(item = Item(Items.SEXTANT_2574), message = "Murphy has given a sextant.")
        exec { player, _ ->
            addItemOrDrop(player, Items.SEXTANT_2574)
        }
    }
}
