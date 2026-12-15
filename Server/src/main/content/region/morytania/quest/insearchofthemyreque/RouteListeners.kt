package content.region.morytania.quest.insearchofthemyreque

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ANSWERED_CURPILE
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_TUNNELS
import core.api.*
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import org.rs09.consts.Animations
import org.rs09.consts.Items
import org.rs09.consts.Scenery

class RouteListeners : InteractionListener {
    override fun defineListeners() {
        // doors from The Hollows to the Meiyerditch Tunnels
        on(Scenery.WOODEN_DOORS_30265, IntType.SCENERY, "open") { player, node ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_ANSWERED_CURPILE) {
                // open doors and travel
                lock(player, 3)
                replaceScenery(node.asScenery(), Scenery.WOODEN_DOORS_30266, 5)
                animate(player, Animations.HUMAN_OPEN_CHEST_536)
                queueScript(player, 2) {
                    teleport(player, Location(3500, 9812))
                }

                // advance quest
                if (stage <= ROUTE_ANSWERED_CURPILE) setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_ENTERED_TUNNELS)
            } else {
                sendMessage(player, "There seems to be a strange combination on the door.")
                sendMessage(player, "It would take ages to work it out.")
            }
            return@on true
        }

        // rope bridge destination locations
        val SOUTH_TREE_DOWN = Location(3502, 3425, 0)
        val SOUTH_TREE_UP =   Location(3502, 3427, 0)
        val NORTH_TREE_DOWN = Location(3503, 3431, 0)
        val NORTH_TREE_UP =   Location(3502, 3430, 0)

        // locations on the rope bridge
        val BRIDGE_1 = Location(3502, 3427, 0)
        val BRIDGE_2 = Location(3502, 3428, 0)
        val BRIDGE_3 = Location(3502, 3429, 0)
        val BRIDGE_4 = Location(3502, 3430, 0)

        // varbit value for the bridge
        val FIXED = 1

        // anim and movement helper for rope bridge
        fun repairBridge(player: Player, node : core.game.node.scenery.Scenery, varbit : Int) {
            setVarbit(player, varbit, FIXED, true)
            queueScript(player, 0, QueueStrength.SOFT) { stage ->
                when (stage) {
                    0 -> {
                        animate(player, Animations.HUMAN_ANVIL_HAMMER_SMITHING_898)
                        return@queueScript delayScript(player, Animation(Animations.HUMAN_ANVIL_HAMMER_SMITHING_898).duration)
                    }

                    1 -> {
                        forceMove(player, player.location, node.location, 0, 30)
                        return@queueScript delayScript(player, 1)
                    }
                }
                return@queueScript stopExecuting(player)
            }
        }

        // rope bridge in The Hollows - climbing up
        on(Scenery.TREE_5005, IntType.SCENERY, "climb up") { player, _ ->
            when (player.location) {
                SOUTH_TREE_DOWN -> ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, SOUTH_TREE_UP)
                SOUTH_TREE_UP -> sendMessage(player, "You're already on the bridge.")
                NORTH_TREE_DOWN -> ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, NORTH_TREE_UP)
                NORTH_TREE_UP -> sendMessage(player, "You're already on the bridge.")
            }
            return@on true
        }

        // rope bridge in The Hollows - climbing down
        on(Scenery.TREE_5005, IntType.SCENERY, "climb down") { player, _ ->
            when (player.location) {
                SOUTH_TREE_DOWN -> sendMessage(player, "You're already on the ground.")
                SOUTH_TREE_UP -> ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, SOUTH_TREE_DOWN)
                NORTH_TREE_DOWN -> sendMessage(player, "You're already on the ground.")
                NORTH_TREE_UP -> ClimbActionHandler.climb(player, ClimbActionHandler.CLIMB_UP, NORTH_TREE_DOWN)
            }
            return@on true
        }

        // rope bridge in The Hollows - walking across
        on(Scenery.ROPE_BRIDGE_5002, IntType.SCENERY, "walk-here") { player, node ->
            val bridge3428Fixed = getVarbit(player, InSearchOfTheMyreque.BRIDGE_3428) == FIXED
            val bridge3429Fixed = getVarbit(player, InSearchOfTheMyreque.BRIDGE_3429) == FIXED
            val bridge3430Fixed = getVarbit(player, InSearchOfTheMyreque.BRIDGE_3430) == FIXED

            if (node.location == player.location) return@on true

            when (node.location) {
                BRIDGE_1 -> forceMove(player, player.location, node.location, 0, 30)
                BRIDGE_2 -> {
                    if (bridge3428Fixed) forceMove(player, player.location, node.location, 0, 30)
                    else sendMessage(player, "The bridge looks pretty old. The wooden boards break apart beneath your feet.")
                }
                BRIDGE_3 -> {
                    if (bridge3429Fixed) forceMove(player, player.location, node.location, 0, 30)
                    else sendMessage(player, "The bridge looks pretty old. The wooden boards break apart beneath your feet.")
                }
                BRIDGE_4 -> {
                    if (bridge3430Fixed) forceMove(player, player.location, node.location, 0, 30)
                    else sendMessage(player, "The bridge looks pretty old. The wooden boards break apart beneath your feet.")
                }

            }
            return@on true
        }

        // rope bridge in The Hollows
        on(Scenery.ROPE_BRIDGE_5002, IntType.SCENERY, "repair") { player, node ->
            // check if that section of bridge is fixed
            val nodeFixed = when (node.location) {
                BRIDGE_2 -> getVarbit(player, InSearchOfTheMyreque.BRIDGE_3428) == FIXED
                BRIDGE_3 -> getVarbit(player, InSearchOfTheMyreque.BRIDGE_3429) == FIXED
                BRIDGE_4 -> getVarbit(player, InSearchOfTheMyreque.BRIDGE_3430) == FIXED
                else -> true // BRIDGE_1
            }

            // if you've already fixed the bridge
            if (nodeFixed) {
                sendMessage(player, "This bridge rung already looks fixed.")
            } else {
                // requires 1 plank and 75 steel nails to repair each section
                if (inInventory(player, Items.PLANK_960)
                    && inInventory(player, Items.STEEL_NAILS_1539, 25)
                    && inInventory(player, Items.HAMMER_2347)
                ) {
                    // remove items
                    if (removeItem(player,Items.PLANK_960)
                        && removeItem(player, Item(Items.STEEL_NAILS_1539, 25))
                    ) {
                        // repair bridge
                        when (node.location) {
                            BRIDGE_2 -> repairBridge(player, node.asScenery(), InSearchOfTheMyreque.BRIDGE_3428)
                            BRIDGE_3 -> repairBridge(player, node.asScenery(), InSearchOfTheMyreque.BRIDGE_3429)
                            BRIDGE_4 -> repairBridge(player, node.asScenery(), InSearchOfTheMyreque.BRIDGE_3430)
                        }
                    }
                } else sendDialogue(player, "You need 1 plank, 25 steel nails, and a hammer to repair this bridge.")
            }
            return@on true
        }
    }
}