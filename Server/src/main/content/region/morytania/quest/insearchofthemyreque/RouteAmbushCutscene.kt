package content.region.morytania.quest.insearchofthemyreque

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AMBUSH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_START_CUTSCENE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.startHellhoundFight
import core.api.*
import core.game.activity.Cutscene
import core.game.dialogue.FacialExpression
import core.game.node.entity.player.Player
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.game.world.update.flag.context.Graphics
import org.rs09.consts.Animations
import org.rs09.consts.Graphics as G
import org.rs09.consts.NPCs

class RouteAmbushCutscene(player: Player) : Cutscene(player) {

    override fun setup() {
        setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_START_CUTSCENE)
        loadRegion(13977)
        teleport(player, 51, 46)

        // the entrance to the Myreque hideout, in the tunnels
        setExit(Location(3507, 9838, 0))

        addNPC(NPCs.VELIAF_HURTZ_1569, 50, 46, Direction.SOUTH)
        addNPC(NPCs.HAROLD_EVANS_1571, 48, 45, Direction.SOUTH)
        addNPC(NPCs.SANI_PILIU_1570, 52, 45, Direction.SOUTH)
        addNPC(NPCs.POLMAFI_FERDYGRIS_1573, 54, 50, Direction.SOUTH)
        addNPC(NPCs.IVAN_STROM_1574, 57, 48, Direction.SOUTH)
        addNPC(NPCs.RADIGAD_PONFIT_1572, 56, 41, Direction.SOUTH)
    }

    override fun runStage(stage: Int) {
        when (stage) {
            0 -> {
                fadeFromBlack()
                timedUpdate(6)
            }

            1 -> {
                moveCamera(52, 44, 400)
                rotateCamera(50, 46, 100)
                face(player, getNPC(NPCs.VELIAF_HURTZ_1569)!!.location)
                dialogueUpdate(NPCs.VELIAF_HURTZ_1569, FacialExpression.ANGRY, "Hey, what's that mist coming through the door? TEAM, WE HAVE A VAMPYRE IN THE ROOM!")
            }

            2 -> {
                moveCamera(49, 53, 700)
                rotateCamera(50, 41, 300)
                addNPC(NPCs.HAZE_1537, 49, 40, Direction.NORTH)
                timedUpdate(1)
            }

            3 -> {
                move(getNPC(NPCs.HAZE_1537)!!, 50, 44)
                timedUpdate(8)
            }

            4 -> {
                transformNpc(getNPC(NPCs.HAZE_1537)!!, NPCs.VANSTROM_KLAUSE_1579, 1000)
                face(getNPC(NPCs.HAZE_1537)!!, player)

                sendMessage(player, "Vanstrom Klause: Ha...ha...ha...you took me straight to them!")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1579, FacialExpression.ANGRY, "Ha...ha...ha...you took me straight to them!")
            }

            5 -> {
                sendMessage(player, "Vanstrom Klause: The little dears are going to wonder which side you're on!") // no cap all this dialogue gets sent 3 different ways. holy shit.
                sendChat(getNPC(NPCs.HAZE_1537)!!, "The little dears are going to wonder which side you're on!")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1579, FacialExpression.ANGRY, "The little dears are going to wonder which side you're on!")
            }

            6 -> {
                moveCamera(55, 46, 300)
                rotateCamera(22, 36, 300)
                face(getNPC(NPCs.HAZE_1537)!!, getNPC(NPCs.SANI_PILIU_1570)!!)
                face(player, getNPC(NPCs.SANI_PILIU_1570)!!)

                sendMessage(player, "Sani Piliu: It's Vanstrom...we're dead...")
                sendChat(getNPC(NPCs.SANI_PILIU_1570)!!, "It's Vanstrom...we're dead...")
                dialogueUpdate(NPCs.SANI_PILIU_1570, FacialExpression.SCARED, "It's Vanstom...we're dead...")

            }

            7 -> {
                visualize(getNPC(NPCs.HAZE_1537)!!, Animations.HUMAN_THROW_THROWING_KNIFE_929, Graphics(G.STEEL_KNIFE_START_221, 96))
                sendGraphics(Graphics(G.STEEL_KNIFE_PROJ_214, 96, 0), location(52, 45, 0))

                sendMessage(player, "Vanstrom Klause: Quite right....")
                sendChat(getNPC(NPCs.HAZE_1537)!!, "Quite right....")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1579, FacialExpression.ANGRY, "Quite right....")
            }

            8 -> {
                face(getNPC(NPCs.HAZE_1537)!!, getNPC(NPCs.HAROLD_EVANS_1571)!!)
                visualize(getNPC(NPCs.HAZE_1537)!!, Animations.HUMAN_THROW_THROWING_KNIFE_929, Graphics(G.STEEL_KNIFE_START_221, 96))
                sendGraphics(Graphics(G.STEEL_KNIFE_PROJ_214, 96, 0), location(48, 45, 0))

                impact(getNPC(NPCs.SANI_PILIU_1570)!!, 30)
                sendChat(getNPC(NPCs.SANI_PILIU_1570)!!, "Ahhhhh!")

                sendMessage(player, "Vanstrom Klause: Sorry, Harold, you too!")
                sendChat(getNPC(NPCs.HAZE_1537)!!, "Sorry, Harold, you too!")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1579, FacialExpression.ANGRY, "Sorry, Harold, you too!")
            }

            9 -> {
                transformNpc(getNPC(NPCs.HAZE_1537)!!, NPCs.VANSTROM_KLAUSE_1580, 1000)

                impact(getNPC(NPCs.HAROLD_EVANS_1571)!!, 30)
                sendChat(getNPC(NPCs.HAROLD_EVANS_1571)!!, "Ahhhhh!")

                sendMessage(player, "Vanstrom Klause: And... now I'm going to finish the rest of them off...") // just sending a message in case you missed it the other two times...
                sendChat(getNPC(NPCs.HAZE_1537)!!, "And... now I'm going to finish the rest of them off...")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1580, FacialExpression.OLD_DEFAULT, "And... now I'm going to finish the rest of them off...")
            }

            10 -> {
                animate(getNPC(NPCs.HAZE_1537)!!, Animations.MYREQUE_VANSTROM_RISE_1500)
                timedUpdate(animationDuration(Animation(Animations.MYREQUE_VANSTROM_RISE_1500)))
            }

            11 -> {
                transformNpc(getNPC(NPCs.HAZE_1537)!!, NPCs.VANSTROM_KLAUSE_1581, 1000)
                face(getNPC(NPCs.HAZE_1537)!!, player)

                sendMessage(player, "Vanstrom Klause: With my little pet!")
                sendChat(getNPC(NPCs.HAZE_1537)!!, "With my little pet!")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1580, FacialExpression.OLD_DEFAULT, "With my little pet!")
            }

            12 -> {
                visualize(getNPC(NPCs.HAZE_1537)!!, Animations.MYREQUE_VANSTROM_ATTACK_1502, G.MYREQUE_VANSTROM_SPELL_311)

                sendMessage(player, "Vanstrom Klause: Ha ha ha ha ha")
                sendChat(getNPC(NPCs.HAZE_1537)!!, "Ha ha ha ha ha")
                dialogueUpdate(NPCs.VANSTROM_KLAUSE_1580, FacialExpression.OLD_DEFAULT, "Ha ha ha ha ha") // authentic no period
            }

            13 -> {
                transformNpc(getNPC(NPCs.HAZE_1537)!!, NPCs.HAZE_1537, 1000)
                move(getNPC(NPCs.HAZE_1537)!!, 49, 40)
                timedUpdate(4)
            }

            14 -> {
                endWithoutFade {
                    setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_AMBUSH)
                    startHellhoundFight(player)
                }
            }
        }
    }
}