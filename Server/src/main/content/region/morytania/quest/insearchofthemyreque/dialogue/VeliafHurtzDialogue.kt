package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_HARO
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_IVAN
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_POLM
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_RADI
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ATTR_SANI
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AMBUSH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_TUNNELS
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_INTRO_VELIAF
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_SAVED_MYREQUE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_START_CUTSCENE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_TOLD_EXIT
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.checkWeapons
import content.region.morytania.quest.insearchofthemyreque.RouteAmbushCutscene
import core.api.getAttribute
import core.api.getQuestStage
import core.api.openOverlay
import core.api.queueScript
import core.api.removeItem
import core.api.sendMessage
import core.api.setQuestStage
import core.api.stopExecuting
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.item.Item
import org.rs09.consts.Components
import org.rs09.consts.Items
import org.rs09.consts.NPCs

/**
 * Veliaf Hurtz, In Search of the Myreque quest.
 * Leader of the Myreque.
 */

class VeliafHurtzDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.VELIAF_HURTZ_1569), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, VeliafHurtzDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class VeliafHurtzDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // before introducing to all members
                in ROUTE_UNSTARTED..ROUTE_ENTERED_TUNNELS -> loadLabel(player, "obiwanhellothere")

                // while/after you talk to everyone
                ROUTE_INTRO_VELIAF -> {
                    if (getAttribute(player, ATTR_SANI, false)
                        && getAttribute(player, ATTR_HARO, false)
                        && getAttribute(player, ATTR_RADI, false)
                        && getAttribute(player, ATTR_POLM, false)
                        && getAttribute(player, ATTR_IVAN, false)
                    ) {
                        loadLabel(player, "madesmalltalk")
                    } else {
                        loadLabel(player, "justgotalk")
                    }
                }

                // during the hellhound fight
                in ROUTE_START_CUTSCENE..ROUTE_AMBUSH -> sendMessage(player, "Veliaf can't talk right now, he seems to be formulating a plan.")

                // after killing the hellhound
                else -> loadLabel(player, "theykilledkenny")
            }
        }

        // before introducing yourself
        label("obiwanhellothere")
        player("Hello there.")
        npc("Hello there...how did you get in here? Who are you?")
        player("I was asked to bring you some weapons..apparently you need them? Don't worry, I'm a friend!")
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage <= ROUTE_ENTERED_TUNNELS) setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_INTRO_VELIAF)
        }
        npc("Hmm, well, it's true we could do with some supplies. It's", "very good of you to bring them to us. I'm sorry but", "I'm a bit busy at the moment, please introduce yourself", "to the others, then we can talk about those weapons.")
        options(
            DialogueOption("leader", "So are you the leader?"),
            DialogueOption("org structure", "Can you tell me about your organization?"),
            DialogueOption("morytania", "What can you tell me about Morytania?"),
            DialogueOption("plans", "What are your plans for the future?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("leader")
        npc("Well, as much as anyone is, it's not official or anything. I guess the others just look up to me or something. I feel a certain responsibility for them so I guess that means I'm a leader of sorts.")
        options(
            DialogueOption("org structure", "Can you tell me about your organization?"),
            DialogueOption("morytania", "What can you tell me about Morytania?"),
            DialogueOption("plans", "What are your plans for the future?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("org structure")
        npc("Huh, organisation? That's rich! We're really not that organised, however, the Myreque are dedicated to mounting a resistance against the Drakans and the evil that they've brought to Morytania.")
        options(
            DialogueOption("leader", "So are you the leader?"),
            DialogueOption("morytania", "What can you tell me about Morytania?"),
            DialogueOption("plans", "What are your plans for the future?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("morytania")
        npc("I can tell you that it used to be a beautiful country before Lowerniel and his quarelling siblings arrived.")
        player("Lowerniel? Who's that?")
        npc("Lowerniel Vergidiyad Drakan - he's the head of the", "Drakan family and along with his brother Ranis and his", "sister Vanescula they play out their petty backstabbing", "games using the peoples of Morytania as their pawns.")
        player("You sound very bitter.")
        npc("So would you, if you lost everyone dear to you at the hands of such monsters.") // about to lose more lmao
        options(
            DialogueOption("leader", "So are you the leader?"),
            DialogueOption("org structure", "Can you tell me about your organization?"),
            DialogueOption("plans", "What are your plans for the future?"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("plans")
        npc("At the moment we're maintaining a low profile after we were spotted scouting out the Drakans' castle.")
        npc("The forest where we camped is infested with vampyres, and even though they're only juveniles in terms of experience, we only just managed to survive.")
        npc("After we've regrouped, we will try to recruit more people to our cause. At the minute we're hopelessly outnumbered.")
        options(
            DialogueOption("leader", "So are you the leader?"),
            DialogueOption("org structure", "Can you tell me about your organization?"),
            DialogueOption("morytania", "What can you tell me about Morytania?"),
            DialogueOption("end", "Ok, thanks."),
        )

        // before you talk to the rest of the myreque
        label("justgotalk")
        npc("Have you introduced yourself to the rest of the gang?")
        player("Not yet, I'll go do that now.")
        goto("end")

        // after introducing yourself
        label("madesmalltalk")
        npc("Hello again...so, You've introduced yourself to the team have you? Good. Now, let's have a look at those weapons you brought us.")
        exec { player, _ ->
            if (checkWeapons(player)) {
                loadLabel(player, "hasweapons")
            } else {
                loadLabel(player, "nohasweapons")
            }
        }

        // if you have all the weapons (ambush!)
        label("hasweapons")
        npc("These weapons look great! Many thanks.")
        exec { player, _ ->
            if (removeItem(player, Items.STEEL_LONGSWORD_1295)
                && removeItem(player, Item(Items.STEEL_SWORD_1281, 2))
                && removeItem(player, Items.STEEL_DAGGER_1207)
                && removeItem(player, Items.STEEL_MACE_1424)
                && removeItem(player, Items.STEEL_WARHAMMER_1339)
            ) {
                openOverlay(player, Components.FADE_TO_BLACK_120)
                queueScript(player, 6, QueueStrength.SOFT) { _ ->
                    RouteAmbushCutscene(player).start()
                    return@queueScript stopExecuting(player)
                }
            }
        }
        goto("end")

        // if you don't have all the weapons
        label("nohasweapons")
        npc("Well, you don't seem to have what we need in your inventory. We really need specific weapons, we each have our own specialisms.")
        player("Which weapons do you need?")
        npc("We need 1 steel longsword, 2 steel swords, 1 steel dagger, 1 steel mace, and 1 steel warhammer.")
        player("Ok, I'll go get them.")
        goto("end")

        // after killing the hellhound
        label("theykilledkenny")
        npc("That murder Vanstrom has killed Sani and Harold! He came in and killed them right in front of our eyes. And that beast he summoned probably would have killed the rest of us if it wasn't for you!")
        player("It was the least I could do! After all, I was the one he followed here, I'm sort of responsible.")
        npc("That is for your conscience to bear, but now perhaps you can understand why we fight for our freedom?")
        player("Yes, I think I understand now.")
        options(
            DialogueOption("join", "I want to join your organization."),
            DialogueOption("plan", "What do you plan to do now?"),
            DialogueOption("escape", "How do I get out of here?"),
            DialogueOption("revenge", "Let's get revenge on Vanstrom!"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("join")
        npc("Hmm, well, thanks for your support. But I'll need to talk to my superior first.")
        options(
            DialogueOption("plan", "What do you plan to do now?"),
            DialogueOption("escape", "How do I get out of here?"),
            DialogueOption("revenge", "Let's get revenge on Vanstrom!"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("plan")
        npc("Well, I guess Vanstrom will expect that we're dead. He's so arrogant that he doesn't really consider us a threat. I can understand that; if I was that powerful I would probably feel the same.")
        npc("I guess we'll regroup and then try to recruit more people. We first need to know how we can fight against these monsters, then we'll take the war to them!")
        options(
            DialogueOption("join", "I want to join your organization."),
            DialogueOption("escape", "How do I get out of here?"),
            DialogueOption("revenge", "Let's get revenge on Vanstrom!"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("escape")
        npc("If you go back into the main corridor which leads into this room, it goes down towards the basement of an Inn.")
        npc("If you search the wall, you'll find that it is in fact moveable. You should be able to get into the room, take the ladder to come out to the south of the 'Hair of the Dog Tavern' in Canifis.")
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage <= ROUTE_SAVED_MYREQUE) setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_TOLD_EXIT)
        }
        options(
            DialogueOption("join", "I want to join your organization."),
            DialogueOption("plan", "What do you plan to do now?"),
            DialogueOption("revenge", "Let's get revenge on Vanstrom!"),
            DialogueOption("end", "Ok, thanks."),
        )

        label("revenge")
        npc("Yes, of course, we'll certainly get our revenge on him and his superiors! Then they'll taste the bitter sorrow that we've had to endure so long!")
        options(
            DialogueOption("join", "I want to join your organization."),
            DialogueOption("plan", "What do you plan to do now?"),
            DialogueOption("escape", "How do I get out of here?"),
            DialogueOption("end", "Ok, thanks."),
        )
    }
}