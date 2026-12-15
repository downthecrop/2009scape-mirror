package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.handlers.SwampBoatyListener
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_MENTION_PLANK
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_MENTION_POUCH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AGREED_CYREG
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_HOLLOWS
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_REPAIRED_CYREG
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_SPOKE_CYREG
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_SPOKE_STRANGER
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_STARTED
import core.api.asItem
import core.api.getQuestStage
import core.api.inInventory
import core.api.removeItem
import core.api.setAttribute
import core.api.setQuestStage
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.node.item.Item
import org.rs09.consts.Items
import org.rs09.consts.NPCs

/**
 * Cyreg Paddlehorn, In Search of the Myreque quest.
 * Owns the Swamp Boaty.
 */

class CyregPaddlehornDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.CYREG_PADDLEHORN_1567), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, CyregPaddlehornDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

// cyreg's boat boarding dialogue
class CyregBoatDialogueFile : DialogueLabeller() {
    override fun addConversation() {
        exec { player, npc ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if ((stage == ROUTE_REPAIRED_CYREG
                        && inInventory(player, Items.HAMMER_2347)
                        && inInventory(player, Items.PLANK_960, 3)
                        && inInventory(player, Items.STEEL_NAILS_1539, 75))
                || stage >= ROUTE_ENTERED_HOLLOWS
            ) {
                loadLabel(player, "allaboard")
            } else {
                loadLabel(player, "missing")
            }
        }

        label("allaboard")
        npc("It costs 10 gold to cover the loan of the boat. Will you pay?")
        options(
            DialogueOption("boat", "Yes, I'll pay ten gold.", skipPlayer = true),
            DialogueOption("end", "No, I won't use the boat.", skipPlayer = true),
        )

        label("boat")
        exec { player, _ ->
            if (removeItem(player, Item(Items.COINS_995, 10))) {
                SwampBoatyListener.travel(player, true)
            } else {
                loadLabel(player, "poor")
            }
        }

        label("poor")
        player("Sorry, I don't have that much gold on me.")
        goto("end")

        label("missing")
        npc("I cannot let you pass unprepared. You'll need a hammer, 3 wooden planks, and I'd say around 75 steel nails to repair the bridge.")
        goto("end")
    }
}

// cyreg's in search of the myreque quest dialogue
class CyregPaddlehornDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // before starting quest
                ROUTE_UNSTARTED -> loadLabel(player, "noboats")

                // started quest, before giving weapons
                ROUTE_STARTED -> loadLabel(player, "weapons")

                // talked with all the weapons, and now asking where myreque are
                ROUTE_SPOKE_CYREG -> loadLabel(player, "wherearethey")

                // after you've convinced cyreg, and now need a druid pouch and planks to repair the boat
                ROUTE_AGREED_CYREG -> loadLabel(player, "convinced")

                // after quest complete
                ROUTE_SPOKE_STRANGER -> loadLabel(player, "done")

                // other interim quest dialogue
                else -> loadLabel(player, "chattylittlefucker")
            }
        }

        // before completing the quest
        label("noboats")
        npc("Hello there friend. I'm afraid all boat rides are out of service due to the high ghast activity in Mort Myre.")
        goto("end")

        // after completing the quest
        label("done")
        player("Thanks for your help in finding the Myreque.")
        npc("Well, I'd like to say that you're welcome. But I heard that you led Vanstrom straight to their hideout. I feel so guilty.")
        player("Hmm, yeah, I know how you feel.")
        goto("end")

        // during the quest - first time speaking
        label("weapons")
        npc("Hello there friend") // authentic lack of a period
        player("Hello there, I have some weapons for you to give to the 'Myreque'.")
        exec { player, _ ->
            if (InSearchOfTheMyreque.checkWeapons(player)) {
                loadLabel(player, "hasweapons")
            } else {
                loadLabel(player, "doesnthaveweapons")
            }
        }

        label("doesnthaveweapons")
        npc("Hmm, well, it doesn't look as if you've got the right sort of weapons to me!")
        goto("end")

        label("hasweapons")
        npc("Hmm, I'm sure I don't know what you're talking about.")
        player("Come on, I know you're in cahoots with them, just take these weapons to them.")
        npc("Ok, seriously, I did some work for them before, but now it's just too dangerous. I won't take the weapons to them, I'm sorry, it's just too dangerous.")
        exec { player, _ ->
            setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_SPOKE_CYREG)
        }
        goto("wherearethey")

        // trying to convince cyreg to tell you where the myreque are. You have to go through a few dialogue chains to get to the bottom
        label("wherearethey")
        player("Can you tell me how to find the Myreque?")
        npc("Their base is well hidden and I'm sorry but I can't reveal the directions. Sorry but I guess you're all out of luck.")
        options(
            DialogueOption("tell", "Oh come on, you can tell me!"),
            DialogueOption("die", "Well, I guess they'll just die without weapons."),
            DialogueOption("bribe", "I'll give you some cash if you tell me."),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tell")
        npc("I'm sorry, I can't. I just can't... people are watching... eyes everywhere!")
        options(
            DialogueOption("die", "Well, I guess they'll just die without weapons."),
            DialogueOption("bribe", "I'll give you some cash if you tell me."),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("die")
        npc("Hmm, you don't seem too concerned about their welfare... I'm glad I didn't tell you where they were...in any case they're resourceful, they can look after themselves.")
        player("What's that supposed to mean?")
        npc("They're resourceful folks, that's all I'm saying. Their leader, Veliaf looks after them well.")
        options(
            DialogueOption("tell", "Oh come on, you can tell me!"),
            DialogueOption("steel", "Resourceful enough to get their own steel weapons?"),
            DialogueOption("bribe", "I'll give you some cash if you tell me."),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("bribe")
        npc("You think you can buy me!")
        player("Er, no, I just want to compensate you for your trouble!")
        npc("You keep your money and I'll keep my secrets.") // alright then, keep your secrets :)
        options(
            DialogueOption("tell", "Oh come on, you can tell me!"),
            DialogueOption("die", "Well, I guess they'll just die without weapons."),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("help")
        npc("Aye, well, they may do... but it's just not safe and it's not likely to get safer any time soon. Though I do feel sorry for Ivan, the baby of the group. He's seen too few winters to be involved in such toil.")
        options(
            DialogueOption("tell", "Oh come on, you can tell me!"),
            DialogueOption("die", "Well, I guess they'll just die without weapons."),
            DialogueOption("bribe", "I'll give you some cash if you tell me."),
            DialogueOption("end", "Ok, thanks."),
        )

        // now into the talking about steel weapons stuff

        label("steel")
        npc("Maybe they are...what do you care anyway? They've been up against it ever since they got started. All of 'em have suffered more loss and heartache than you'll ever know. Now, leave me be!")
        options(
            DialogueOption("what", "What have they been up against?"),
            DialogueOption("loss", "What kind of loss and heartache?"),
            DialogueOption("death", "If you don't tell me, their deaths are on your head!"),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("what")
        npc("You're not from around here or you wouldn't be asking such foolish questions. Morytania is ruled by a cruel dark overlord by the name of Drakan. His reign over Morytania means we all live in fear.")
        options(
            DialogueOption("loss", "What kind of loss and heartache?"),
            DialogueOption("death", "If you don't tell me, their deaths are on your head!"),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("loss")
        npc("The worst kind, most have lost members of their family. Little Sani Piliu, she was orphaned overnight when a vampyre went on the rampage... Imagine that, losing your entire family in one night? Terrible!")
        player("It sounds awful... Who is Sani Piliu?")
        npc("She's the only female member of the Myreque. She's already proven herself with her agility and light fingers, if you know what I mean!")
        options(
            DialogueOption("what", "What have they been up against?"),
            DialogueOption("death", "If you don't tell me, their deaths are on your head!"),
            DialogueOption("help", "I just want to help them, I think they need help."),
            DialogueOption("end", "Ok, thanks."),
        )

        // now talking about death

        label("death")
        npc("There's death a plenty in this forsaken place...what do I care that some fool hardy vigilantes decided to go it alone against the drakans? Stupidity of youth is to blame, I shan't carry it on my shoulders!")
        options(
            DialogueOption("batman", "One mans vigilante is another mans freedom fighter!"), // authentic lack of apostrophes
            DialogueOption("drakan", "Who are the drakans?"),
            DialogueOption("care", "What kind of man are you to say that you don't care?"),
            DialogueOption("forsaken", "Why do you say that this place is 'forsaken'?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("batman")
        npc("Aye, you can see it from both sides I suppose. But many of us consider it fool hardy to fight for something we'll never get, even Polmafi, a scholar, such as he was, agrees that the chances are slim.")
        player("Polmafi? Who's he?")
        npc("Polmafi Ferdygris is one of the Myreque. He's a technical sort and advises on all sorts of things to Veliaf. He was a scholar before he became a renegade.")
        options(
            DialogueOption("drakan", "Who are the drakans?"),
            DialogueOption("care", "What kind of man are you to say that you don't care?"),
            DialogueOption("forsaken", "Why do you say that this place is 'forsaken'?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("drakan")
        npc("The Drakans are the family of overlords that rule Morytania. They're the ones to whom the blood tithes are paid. Too much I have told you already!")
        npc("Ignorance is better than these truths, I tell you! I can pretend once more that I am a free man, and some relief from this gloom can I feel again. Be gone with you now and leave me with my dreams.")
        options(
            DialogueOption("batman", "One mans vigilante is another mans freedom fighter!"), // authentic lack of apostrophes
            DialogueOption("care", "What kind of man are you to say that you don't care?"),
            DialogueOption("forsaken", "Why do you say that this place is 'forsaken'?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("forsaken")
        npc("All of these lands are forsaken of Saradomin's kindness, only cold death from the evil gods do we now feel. Those lucky ones to the west of the Salve little realise their fate if the river should one day become tainted.")
        options(
            DialogueOption("batman", "One mans vigilante is another mans freedom fighter!"), // authentic lack of apostrophes
            DialogueOption("drakan", "Who are the drakans?"),
            DialogueOption("care", "What kind of man are you to say that you don't care?"),
            DialogueOption("end", "Ok, thanks."),
        )

        // almost convinced

        label("care")
        npc("Don't dare to judge me young fool...what do you know of the heartache I carry? Can you not see the anchor of woe that holds me fast?")
        npc("Very well, if you would take your chance to help these strangers, who am I to stop you?")
        player("But will you help me? Will you take me to them?")
        exec { player, _ ->
            setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_AGREED_CYREG)
        }
        npc("No, I won't take you, but you can use my boat. You'll be going through Mort Myre though so I won't be letting you go unless you've got some defence against the Ghasts.")
        goto("pouchcheck")

        label("convinced")
        player("Will you still take me to the Myreque?")
        npc("I won't take you, but you can use my boat. You'll be going through Mort Myre, though, so I won't be letting you go unless you've some defence against the Ghasts.")
        goto("pouchcheck")

        label("pouchcheck")
        exec { player, _ ->
            setAttribute(player, ATTR_MENTION_POUCH, true)
            if (inInventory(player, Items.DRUID_POUCH_2958, 5)) {
                loadLabel(player, "pouched")
            } else {
                loadLabel(player, "unpouched")
            }
        }

        label("unpouched")
        player("I don't have anything which I can use against them at this time.")
        goto("end")

        label("pouched")
        item(Items.DRUID_POUCH_2957.asItem(), "You show the boatman your druid pouch.")
        player("I have this druid pouch! This turns Ghasts visible and I can kill them once I see them.")
        npc("Very well, You can go! But you'll need to bring me some wood planks first, I need three and you need three.") // authentic capitalised You
        goto("plankcheck")

        label("plankcheck")
        exec { player, _ ->
            setAttribute(player, ATTR_MENTION_PLANK, true)
            if (inInventory(player, Items.PLANK_960, 3)) {
                loadLabel(player, "planked")
            } else {
                loadLabel(player, "unplanked")
            }
        }

        label("planked")
        npc("The bridge you cross later is rotten and may need to be mended, so bring tools and steel metal fixers as well, you may find them useful. I see that you have some with you now, do you want to give them to me?")
        options(
            DialogueOption("gib", "Give wooden planks to Cyreg", skipPlayer = true),
            DialogueOption("end", "Don't give any wooden planks to Cyreg.", "Not just yet, sorry."),
            title = "Cyreg wants wooden planks!"
        )

        label("unplanked")
        player("I don't have enough, sorry.") // needs authentic dialogue
        goto("end")

        label("gib")
        exec { player, _ ->
            if (removeItem(player, Item(Items.PLANK_960, 3))) {
                setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_REPAIRED_CYREG)
                loadLabel(player, "why am i repairing your piece of shit boat again")
            } else {
                // this shouldn't be reachable, because you needed 3 planks in inventory to get here
                loadLabel(player, "bug")
            }
        }

        label("bug")
        player("Sorry, removing those planks from my inventory failed.")
        goto("end")

        label("why am i repairing your piece of shit boat again")
        // TODO: this item does not show in dialogue. No idea why. I've tried a number of fixes.
        item(Items.PLANK_960.asItem(), "The boatman takes 3 wooden planks from you.")
        npc("Very well, You can take the boat. Just jump in when you're ready to leave. When you get to the hollows, just keep going North and look for an unusual tree.")
        npc("The bridge you'll need to cross later is rotten and may need to be mended. You'll need three more planks as well as a hammer, and I'd say around 75 nails.")
        goto("end")

        // other quest dialogue for when you talk to cyreg any time after repairing the boat until after the quest
        label("chattylittlefucker")
        player("Can I ask some more questions?")
        npc("Sure you can.")
        options(
            DialogueOption("wheregohollows", "Where do I go after I get to the hollows?"),
            DialogueOption("tellmyreque", "Tell me about the 'Myreque.'"),
            DialogueOption("telldrakans", "Tell me about the Drakans."),
            DialogueOption("tellyourself", "Tell me about yourself."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("wheregohollows")
        npc("You should head north and look for an unusual tree. You look like you know a thing or two about exploring so I guess I don't need to tell you to keep your eyes peeled!")
        options(
            DialogueOption("tellmyreque", "Tell me about the 'Myreque.'"),
            DialogueOption("telldrakans", "Tell me about the Drakans."),
            DialogueOption("tellyourself", "Tell me about yourself."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tellmyreque")
        npc("Well, you have Radigad Ponfit... he's your average mercenary from Asgarnia, ready to slice anyone's head off for a price. He's got a personal score to settle")
        npc("with the Drakans, though no one knows what it is. Then there's Veliaf, he's the leader. and then there's Ivan, he's the baby of the group.")
        npc("There's Sani Piliu, she's a lovely girl, though a bit shady if you know what I mean. You've also got Harold Evans, he's a bit hot-headed, always straight into the fray.")
        npc("And the brains of the operation, reporting directly to Veliaf, is Polmafi Ferdygris; he used to be quite a clever scholar!")
        options(
            DialogueOption("wheregohollows", "Where do I go after I get to the hollows?"),
            DialogueOption("telldrakans", "Tell me about the Drakans."),
            DialogueOption("tellyourself", "Tell me about yourself."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("telldrakans")
        npc("Well it's rumoured that they're controlling the whole of", "Morytania. They live in the Sanguinesti region, but I've", "never been, like most villagers in Morytania, I'm afraid", "to leave the village and dread what lies beyond.")
        options(
            DialogueOption("wheregohollows", "Where do I go after I get to the hollows?"),
            DialogueOption("tellmyreque", "Tell me about the 'Myreque.'"),
            DialogueOption("tellyourself", "Tell me about yourself."),
            DialogueOption("end", "Ok, thanks."),
        )

        label("tellyourself")
        npc("I'm just a humble boatman, Cyreg Paddlehorn is my name. Like most of the Paddlehorns before me, I make my living by tacking the swamps of Mort Myre.")
        options(
            DialogueOption("wheregohollows", "Where do I go after I get to the hollows?"),
            DialogueOption("tellmyreque", "Tell me about the 'Myreque.'"),
            DialogueOption("telldrakans", "Tell me about the Drakans."),
            DialogueOption("end", "Ok, thanks."),
        )
    }
}