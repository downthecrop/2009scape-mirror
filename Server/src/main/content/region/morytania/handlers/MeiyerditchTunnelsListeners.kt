package content.region.morytania.handlers

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_AMBUSH
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_DISCOVERED_WALL
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_FOUND_EXIT
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_INTRO_VELIAF
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_START_CUTSCENE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_TOLD_EXIT
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_UNSTARTED
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.startHellhoundFight
import content.region.morytania.quest.insearchofthemyreque.RouteAmbushCutscene
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.world.map.Location
import org.rs09.consts.Components
import org.rs09.consts.Scenery

/**
 * Listeners for the shortcut tunnels below Canifis.
 * Connects Canifis, The Hollows, and Meiyerditch.
 * Used during the Myreque quest series.
 */

class MeiyerditchTunnelsListeners : InteractionListener {
    override fun defineListeners() {

        // Trapdoor behind Hair of the Dog tavern in Canifis
        on(Scenery.TRAPDOOR_5055, IntType.SCENERY, "open") { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_FOUND_EXIT) {
                teleport(player, Location(3477, 9845, 0))
            } else {
                sendMessage(player, "This trap door seems to be locked.")
            }
            return@on true
        }

        // ladder up to Canifis
        on(Scenery.LADDER_5054, IntType.SCENERY, "climb-up") { player, _ ->
            // climb ladder
            ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, Location(3496, 3465, 0), "You climb the ladder out into the outside.")
            sendMessage(player, "You emerge to the south of the 'Hair of the Dog' tavern in Canifis.")

            // advance quest
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage <= ROUTE_DISCOVERED_WALL) setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_FOUND_EXIT)

            return@on true
        }

        // secret wall
        on(Scenery.WALL_5052, IntType.SCENERY, "search") { player, node ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_TOLD_EXIT) {
                // go through wall
                sendMessage(player, "You search the wall and find the door which Veliaf told you about.")
                handleDoor(player, node.asScenery())
                sendMessage(player, "You walk through.")

                // advance quest
                if (stage <= ROUTE_TOLD_EXIT) setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_DISCOVERED_WALL)
            } else {
                sendMessage(player, "You see nothing interesting about this wall.")
            }
            return@on true
        }

        // stalagmites to the Myreque hideout
        on(Scenery.STALAGMITE_5050, IntType.SCENERY, "look") { player, _ ->
            sendDialogue(player, "It looks like an ordinary stalagmite, however, beyond it you can see that there is a small cave entrance.")
            return@on true
        }

        // stalagmites to the Myreque hideout
        on(Scenery.STALAGMITE_5050, IntType.SCENERY, "squeeze-past") { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            sendDialogue(player, "You try to squeeze past this stalagmite into a small cavern entrance.")
            lock(player, 2)
            queueScript(player, 1) {
                when (stage) {
                    // before you've given veliaf the weapons and are subsequently ambushed
                    in ROUTE_UNSTARTED..ROUTE_INTRO_VELIAF -> teleport(player, Location(3505, 9832, 2)) // cave at start of quest

                    // after the cutscene starts, but before you've seen it to the end
                    ROUTE_START_CUTSCENE -> {
                        lock(player, 6)
                        openOverlay(player, Components.FADE_TO_BLACK_120)
                        queueScript(player, 6, QueueStrength.SOFT) { _ ->
                            RouteAmbushCutscene(player).start()
                            return@queueScript stopExecuting(player)
                        }
                    }

                    // after the cutscene ends, but before you've beaten the hellhound
                    ROUTE_AMBUSH -> {
                        lock(player, 6)
                        openOverlay(player, Components.FADE_TO_BLACK_120)
                        queueScript(player, 6, QueueStrength.SOFT) { _ ->
                            startHellhoundFight(player)
                            closeOverlay(player)
                            return@queueScript stopExecuting(player)
                        }
                    }

                    // after you've killed the hellhound
                    else -> teleport(player, Location(3505, 9832, 0)) // cave after sani and harold are blasted
                }
                return@queueScript stopExecuting(player)
            }
            return@on true
        }

        // cave entrances
        on(Scenery.CAVE_ENTRANCE_5046, IntType.SCENERY, "enter") { player, _ ->
            when (player.location.x) {
                3481 -> teleport(player, Location(3466, 9820, 0)) // dest is north cave
                3466 -> teleport(player, Location(3481, 9824, 0)) // dest is main tunnel north
                3488 -> teleport(player, Location(3475, 9806, 0)) // dest is middle cave
                3475 -> teleport(player, Location(3488, 9815, 0)) // dest is main tunnel middle
                3492 -> teleport(player, Location(3477, 9799, 0)) // dest is south cave
                3477 -> teleport(player, Location(3492, 9809, 0)) // dest is main tunnel south
                3460 -> teleport(player, Location(3501, 9819, 3)) // dest is fairy ring cave (DLS)
                3501 -> teleport(player, Location(3460, 9813, 0)) // dest is north cave west
                3505 -> teleport(player, Location(3491, 9824, 0)) // dest is main tunnel, myreque exit
            }

            // the instanced version of the cave exit (cutscene and hellhound fight)
            if (player.location.y <= 2495) teleport(player, Location(3491, 9824, 0))

            return@on true
        }

        // doors to The Hollows
        on(intArrayOf(Scenery.WOODEN_DOORS_30261, Scenery.WOODEN_DOORS_30262), IntType.SCENERY, "open") { _, _ ->
            // These doors are actually not doors, so I can't use handleDoor :(
            val door1 = getScenery(Location(3500, 9813, 0))
            val door2 = getScenery(Location(3501, 9813, 0))
            if (door1 != null) replaceScenery(door1, Scenery.WOODEN_DOORS_30263, 10)
            if (door2 != null) replaceScenery(door2, Scenery.WOODEN_DOORS_30264, 10)
            return@on true
        }

        // doors to The Hollows
        on(intArrayOf(Scenery.WOODEN_DOORS_30263, Scenery.WOODEN_DOORS_30264), IntType.SCENERY, "walk-through") { player, _ ->
            teleport(player, Location(3509, 3448))
            return@on true
        }

        // used during In Aid of the Myreque, opening the entrance to Ivandis's Tomb
        /*onUseWith(IntType.SCENERY, Items.HAMMER_2347, Scenery.WOODEN_BOARDS_12773) { player, _, _ ->
            if (hasRequirement(player, Quests.IN_AID_OF_THE_MYREQUE)) {
                queueScript(player, 0) { stage ->
                    when (stage) {
                        0 -> {
                            animate(player, 1755) // reminder, make all these magic numbers constants!
                            return@queueScript delayScript(player, Animation(1755).duration + 1)
                        }

                        1 -> {
                            animate(player, 1755)
                            setVarbit(player, 1983, 1, true)
                            return@queueScript delayScript(player, Animation(1755).duration)
                        }

                        2 -> {
                            sendDialogue(player, "You use the hammer on the boards and smash them up.")
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
                return@onUseWith true
            } else return@onUseWith false
        }*/

        // used during In Aid of the Myreque, entrance to Ivandis's Tomb
        /*on(intArrayOf(Scenery.CAVE_ENTRANCE_12770, Scenery.CAVE_ENTRANCE_12771), IntType.SCENERY, "enter") { player, node ->
            when (node.id) {
                Scenery.CAVE_ENTRANCE_12770 -> teleport(player, Location(3461, 9821, 2))
                Scenery.CAVE_ENTRANCE_12771 -> teleport(player, Location(3483, 9832, 0))
            }

            return@on true
        }*/

        // used during Legacy of Seergaze, entrance to Blood Altar area from Ivandis's Tomb
        /*on(intArrayOf(Scenery.CAVE_ENTRANCE_30560, Scenery.CAVE_ENTRANCE_30561), IntType.SCENERY, "enter") { player, node ->
            when (node.id) {
                Scenery.CAVE_ENTRANCE_30560 -> teleport(player, Location(3462, 9807, 2))
                Scenery.CAVE_ENTRANCE_30561 -> teleport(player, Location(3511, 9811, 0))
            }
            return@on true
        }*/
    }
}