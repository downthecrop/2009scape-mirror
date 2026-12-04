package content.minigame.pestcontrol

import content.global.travel.ship.Ships
import core.api.playJingle
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import org.rs09.consts.Jingles
import org.rs09.consts.NPCs

class PCTravelSquire : InteractionListener {
    val squireIDs = intArrayOf(NPCs.SQUIRE_3800, NPCs.SQUIRE_3801)

    companion object {
        fun travel(player: Player, node: Node): Boolean {
            if (node.id == NPCs.SQUIRE_3800) {
                Ships.PEST_TO_PORT_SARIM.sail(player)
                playJingle(player, Jingles.SAILING_JOURNEY_172)
            } else {
                Ships.PORT_SARIM_TO_PEST_CONTROL.sail(player)
                playJingle(player, Jingles.SAILING_JOURNEY_172)
            }
            return true
        }
    }

    override fun defineListeners() {
        on(squireIDs, IntType.NPC, "travel", handler = Companion::travel)
        on(squireIDs, IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, PCTravelSquireDialogue(), node.asNpc())
            return@on true
        }
    }

    class PCTravelSquireDialogue : DialogueLabeller() {
        override fun addConversation() {
            npc("Hi, how can I help you?")
            options(
                DialogueOption("Who", "Who are you?", optionIf = { _, npc -> npc.id == NPCs.SQUIRE_3801 }),
                DialogueOption(
                    "Where",
                    "Where does this ship go?",
                    optionIf = { _, npc -> npc.id == NPCs.SQUIRE_3801 }),
                DialogueOption(
                    "ToVoid",
                    "I'd like to go to your outpost.",
                    optionIf = { _, npc -> npc.id == NPCs.SQUIRE_3801 }),
                DialogueOption(
                    "ToSarim",
                    "I'd like to go to Port Sarim.",
                    optionIf = { _, npc -> npc.id == NPCs.SQUIRE_3800 }),
                DialogueOption("End", "I'm fine thanks.")
            )

            label("Who")
            npc("I'm a squire for the Void Knights.")
            player("The who?")
            npc("The Void Knights, they are great warriors of balance who do Guthix's work here in Gielinor.")
            options(
                DialogueOption("Join", "Wow, can I join?"),
                DialogueOption("Work", "What kind of work?"),
                DialogueOption("Gielinor", "What's 'Gielinor'?"),
                DialogueOption("Sure", "Uh huh, sure."),
            )

            label("Where")
            npc("To the Void Knight outpost. It's a small island just off the coast of Karamja.")
            options(
                DialogueOption("ToVoid", "I'd like to go to your outpost."),
                DialogueOption("End", "That's nice."),
            )

            label("ToVoid")
            npc("Certainly, right this way.")
            exec { player, node -> travel(player, node) }

            label("ToSarim")
            npc("Ok, but please come back soon and help us.")
            exec { player, node -> travel(player, node) }

            label("Join")
            npc("Entry is strictly invite only, however we do need help continuing Guthix's work.")
            options(
                DialogueOption("Work", "What kind of work?"),
                DialogueOption("End", "Good luck with that."),
            )

            label("Work")
            npc("Ah well you see we try to keep Gielinor as Guthix intended, it's very challenging. Actually we've been having some problems recently, maybe you could help us?")
            options(
                DialogueOption("Problem", "What's the problem?"),
                DialogueOption("Gielinor", "What's 'Gielinor'?"),
                DialogueOption("End", "I'd rather not, sorry."),
            )

            label("Gielinor")
            npc("It is the name that Guthix gave to this world, so we honour him with its use.")

            label("Problem")
            npc(
                "Well the order has become quite diminished over the years,",
                "it's a very long process to learn the skills of a Void Knight.",
                "Recently there have been breaches into our realm",
                "from somewhere else, and strange creatures have been"
            )
            npc("pouring through. We can't let that happen, and we'd be very grateful if you'd help us.")
            options(
                DialogueOption("Help", "How can I help?"),
                DialogueOption("End", "Sorry, but I can't."),
            )

            label("Help")
            npc("We send launchers from our outpost to the nearby islands. If you go and wait in the lander there then that'd really help.")
        }
    }
}