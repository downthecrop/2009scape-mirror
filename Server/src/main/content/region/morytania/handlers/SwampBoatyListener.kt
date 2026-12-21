package content.region.morytania.handlers

import content.data.Quests
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_ENTERED_HOLLOWS
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque.Companion.ROUTE_REPAIRED_CYREG
import content.region.morytania.quest.insearchofthemyreque.dialogue.CyregBoatDialogueFile
import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.interaction.QueueStrength
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.update.flag.context.Animation
import core.net.packet.PacketRepository
import core.net.packet.context.MinimapStateContext
import core.net.packet.context.MinimapStateContext.States
import core.net.packet.out.MinimapState
import org.rs09.consts.Animations
import org.rs09.consts.Components
import org.rs09.consts.Items
import org.rs09.consts.NPCs
import org.rs09.consts.Scenery

/**
 * The Swamp Boaty in the Morytania Swamp.
 * Travels between Mort'ton and The Hollows.
 */

class SwampBoatyListener : InteractionListener, InterfaceListener {

    override fun defineListeners() {

        // the boat from Mort'ton to The Hollows
        on(Scenery.SWAMP_BOATY_6969, IntType.SCENERY, "board") { player, _ ->
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_REPAIRED_CYREG) {
                openDialogue(player, CyregBoatDialogueFile(), NPC(NPCs.CYREG_PADDLEHORN_1567))
            } else sendDialogue(player, "It's probably not a good idea to use this boat without permission.")
            return@on true
        }

        // the boat from Mort'ton to The Hollows
        on(Scenery.SWAMP_BOATY_6969, IntType.SCENERY, "board ( pay 10 )") { player, _ -> // tf kind of option is this
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_REPAIRED_CYREG) {
                if (removeItem(player, Item(Items.COINS_995, 10))) {
                    travel(player, true)
                } else sendDialogue(player, "You need to pay 10 coins to use the boat.")
            } else sendDialogue(player, "It's probably not a good idea to use this boat without permission.")
            return@on true
        }

        // the boat from The Hollows to Mort'ton
        on(Scenery.SWAMP_BOATY_6970, IntType.SCENERY, "board") { player, _ ->
            travel(player, false)
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        onOpen(Components.SWAMP_BOATJOURNEY_321) { player, _ ->
            setInterfaceBackground(player, LIGHT_BROWN)
            return@onOpen true
        }

        onOpen(Components.SWAMP_BOATJOURNEY_BACK_322) { player, _ ->
            setInterfaceBackground(player, LIGHT_BROWN)
            return@onOpen true
        }
    }

    companion object {
        private const val BOATY_CHILD = 2

        // This is formatted as RRGGBB in hex. I read this from the interface 321/322 dump.
        private const val LIGHT_BROWN = 0x433621

        // handles the travel
        fun travel(player: Player, toHollows : Boolean) {
            val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
            if (stage >= ROUTE_REPAIRED_CYREG) {

                // advance quest
                if (stage == ROUTE_REPAIRED_CYREG && toHollows) {
                    setQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE, ROUTE_ENTERED_HOLLOWS)
                }

                // travel
                lock(player, 50)
                queueScript(player, 0, QueueStrength.SOFT) { stage ->
                    when (stage) {

                        // hide minimap, open and animate iface
                        0 -> {
                            closeAllInterfaces(player)
                            PacketRepository.send(MinimapState::class.java, MinimapStateContext(player, MinimapStateContext.States.BLANK))
                            if (toHollows) {
                                openInterface(player, Components.SWAMP_BOATJOURNEY_321)
                                sendAnimationOnInterface(player, Animations.SWAMP_BOATY_JOURNEY_1491, Components.SWAMP_BOATJOURNEY_321, BOATY_CHILD)
                                return@queueScript delayScript(player, animationDuration(Animation(Animations.SWAMP_BOATY_JOURNEY_1491)))
                            } else {
                                openInterface(player, Components.SWAMP_BOATJOURNEY_BACK_322)
                                sendAnimationOnInterface(player, Animations.SWAMP_BOATY_JOURNEY_BACK_1492, Components.SWAMP_BOATJOURNEY_BACK_322, BOATY_CHILD)
                                return@queueScript delayScript(player, animationDuration(Animation(Animations.SWAMP_BOATY_JOURNEY_BACK_1492)))
                            }
                        }

                        // move player, close iface, unhide minimap
                        1 -> {
                            if (toHollows) {
                                teleport(player, Location(3500, 3380, 0))
                            } else {
                                teleport(player, Location(3522, 3285, 0))
                            }
                            closeAllInterfaces(player)
                            PacketRepository.send(MinimapState::class.java, MinimapStateContext(player, States.FULLY_VISIBLE))
                            unlock(player)
                            return@queueScript delayScript(player, 1)
                        }

                        // end dialogue
                        2 -> {
                            if (toHollows) {
                                sendDialogue(player, "You arrive at the Hollows.")
                            } else {
                                sendDialogue(player, "You arrive at Mort'ton.")
                            }
                            return@queueScript stopExecuting(player)
                        }

                        else -> return@queueScript stopExecuting(player)
                    }
                }
            } else sendDialogue(player, "It's probably not a good idea to use this boat without permission.")
        }
    }
}