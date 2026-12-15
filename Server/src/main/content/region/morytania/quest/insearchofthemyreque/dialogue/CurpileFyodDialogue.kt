package content.region.morytania.quest.insearchofthemyreque.dialogue

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ANSWERED_CURPILE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_HOLLOWS
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_FOUND_CURPILE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_QUESTIONS_CORRECT
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_REPAIRED_CYREG
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import core.api.getQuestStage
import core.api.getVarbit
import core.api.setQuestStage
import core.api.setVarbit
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import org.rs09.consts.NPCs

/**
 * Curpile Fyod, In Search of the Myreque quest.
 * Guards the door to the hideout in The Hollows.
 */

class CurpileFyodDialogue : InteractionListener {
    override fun defineListeners() {
        on(intArrayOf(NPCs.CURPILE_FYOD_1568), IntType.NPC, "talk-to") { player, node ->
            DialogueLabeller.open(player, CurpileFyodDialogueFile(), node.asNpc())
            return@on true
        }
    }
}

class CurpileFyodDialogueFile : DialogueLabeller() {
    override fun addConversation() {

        // select the dialogue start point
        exec { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            when (stage) {
                // before reaching the correct point in the quest
                in ROUTE_UNSTARTED..ROUTE_REPAIRED_CYREG -> loadLabel(player, "before")

                // convincing him to let you in
                in ROUTE_ENTERED_HOLLOWS..ROUTE_FOUND_CURPILE -> loadLabel(player, "wat")

                // after you convinced him
                else -> loadLabel(player, "after")
            }
        }

        // before his point in the quest
        label("before")
        npc("Hey... you's trespassin'! Be off wiv ya.")
        goto("end")

        // after passing the quiz
        label("after")
        npc("Hey, leave me be. I'm guardin' this place.")
        goto("end")

        // before passing the quiz
        label("wat")
        npc("Hey...what're you doin' here?")
        options(
            DialogueOption("checkweapons", "I've come to help the Myreque, I've brought weapons."),
            DialogueOption("fk off", "I don't have to answer to you!"),
            DialogueOption("no rsn", "No reason!"),
            DialogueOption("lost", "I'm lost, can you show me the way out?"),
            DialogueOption("end", "I have to go."),
        )

        label("checkweapons")
        exec { player, _ ->
            if (InSearchOfTheMyreque.checkWeapons(player)) {
                loadLabel(player, "weapons")
            } else {
                loadLabel(player, "noweapons")
            }
        }

        label("noweapons")
        npc("It doesn't look as if you have the right weapons to me. Get out of here, you fake.")
        goto("end")

        label("weapons")
        npc("Ok, I see ya got da weapons...but how'd I know you're not gonna use 'em against my friends?")
        player("But I just want to help deliver these weapons.")
        npc("Well, dat's as maybe, and I'm not doubting your sincerity here, you seems all sincered up to me...it's choking me up right here, you're making me cry...but hey, I's godda do my job or da kids don't get fed! Ok,")
        npc("so say I asks you a few questions and you were to answer them all correct and so on, well that'd make me believe you's...I'd get to feeling that you was the real deal an all. How's dat sound?")
        player("Sounds fine to me...go ahead, shoot!")
        exec { player, _ ->
            setVarbit(player, ROUTE_QUESTIONS_CORRECT, 0)
            setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_FOUND_CURPILE)
        }
        npc("Hey...don't tempt me! You's dicing wiv death here my friend!")
        npc("Ok, first question. Who is the youngest member of the Myreque?")
        options(
            DialogueOption("q1-fail", "Sani Piliu"),
            DialogueOption("q1-success", "Ivan Strom"), // correct answer
            DialogueOption("q1-fail", "Veliaf Hurtz"),
            DialogueOption("q1-fail", "Radigad Ponfit"),
            DialogueOption("q1-fail", "Don't know!"),
            title = "Who is the youngest member of the Myreque?",
            wideTitle = true
        )

        label("q1-success")
        npc("Ok, interesting answer. First question answered.")
        exec { player, _ ->
            val correct = getVarbit(player, ROUTE_QUESTIONS_CORRECT)
            setVarbit(player, ROUTE_QUESTIONS_CORRECT, correct + 1)
        }
        npc("Ok, second question. What family is rumored to rule Morytania?")
        goto("q2")

        label("q1-fail")
        npc("Ok, interesting answer. First question answered.")
        npc("Ok, second question. What family is rumored to rule Morytania?")
        goto("q2")

        label("q2")
        options(
            DialogueOption("q2-fail", "Drunken"),
            DialogueOption("q2-success", "Drakan"), // correct answer
            DialogueOption("q2-fail", "Draynor"),
            DialogueOption("q2-fail", "Praymore"),
            DialogueOption("q2-fail", "I don't know!"),
            title = "What family is rumored to rule Morytania?",
            wideTitle = true
        )

        label("q2-success")
        npc("An interesting response. Second question answered.")
        exec { player, _ ->
            val correct = getVarbit(player, ROUTE_QUESTIONS_CORRECT)
            setVarbit(player, ROUTE_QUESTIONS_CORRECT, correct + 1)
        }
        npc("Ok, third and final question. Who is the leader of the Myreque?")
        goto("q3")

        label("q2-fail")
        npc("An interesting response. Second question answered.")
        npc("Ok, third and final question. Who is the leader of the Myreque?")
        goto("q3")

        label("q3")
        options(
            DialogueOption("q3-fail", "Sani Piliu"),
            DialogueOption("q3-fail", "Ivan Strom"),
            DialogueOption("q3-success", "Veliaf Hurtz"), // correct answer
            DialogueOption("q3-fail", "Radigad Ponfit"),
            DialogueOption("q3-fail", "Don't know!"),
            title = "Who is the leader of the Myreque?",
            wideTitle = true
        )

        label("q3-success")
        npc("Hmmm, a calculated retort. Third question answered.")
        exec { player, _ ->
            val correct = getVarbit(player, ROUTE_QUESTIONS_CORRECT)
            setVarbit(player, ROUTE_QUESTIONS_CORRECT, correct + 1)
        }
        goto("check")


        label("q3-fail")
        npc("Hmmm, a calculated retort. Third question answered.")
        goto("check")

        label("check")
        exec { player, _ ->
            val correct = getVarbit(player, ROUTE_QUESTIONS_CORRECT)
            when (correct) {
                0 -> loadLabel(player, "epicfail")
                1 -> loadLabel(player, "1correct")
                2 -> loadLabel(player, "2correct")
                3 -> {
                    setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_ANSWERED_CURPILE)
                    loadLabel(player, "greatsuccess")
                }
            }
        }

        // TODO: If you fail, he might punch you and tele back to Mort'ton. Find a video source.
        // 0 correct
        label("epicfail")
        npc("I'm sorry, but you got them all wrong! Go on, get outta here.")
        goto("end")

        // 1 correct
        label("1correct")
        npc("I'm sorry, but you only got one question correct! Go on, get outta here.")
        goto("end")

        // 2 correct
        label("2correct")
        npc("I'm sorry, but you only got 2 questions correct! Go on, get outta here.")
        goto("end")

        // 3 correct
        label("greatsuccess")
        npc("Ok, I believes ya...you can go on.")
        player("What's the combination to the door?")
        npc("Oh, there isn't one. I'll unlock it for you.")
        goto("end")

        label("fk off")
        npc("You do if you know what's good for you!")
        goto("end")

        label("no rsn")
        npc("Come on... speak up! I may be able to help you. However, you's gotta know that you's trespassing and that, by rights, I should slap you around a bit. You know: just like as a warning.")
        goto("end")

        label("lost")
        npc("You got yourself in here, now get yourself out. And quickly, if I were you.")
        goto("end")
    }
}