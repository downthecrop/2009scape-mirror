package core.game.node.entity.player.info.login

import content.data.Quests
import content.global.skill.farming.OfflineCatchup
import content.global.skill.farming.PatchType
import content.global.skill.farming.TreeState
import content.global.skill.farming.TreeState.Companion.changeTreeState
import content.global.skill.farming.TreeState.Companion.getTreeState
import content.global.skill.farming.timers.CropGrowth
import content.global.skill.herblore.Herbs
import content.global.skill.summoning.pet.Pets
import content.region.fremennik.diary.FremennikAchievementDiary.Companion.EasyTasks
import content.region.kandarin.quest.barbariantraining.BarbarianTraining
import content.region.morytania.quest.insearchofthemyreque.InSearchOfTheMyreque
import core.ServerConstants
import core.api.*
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.diary.DiaryType
import core.game.node.entity.player.link.emote.Emotes
import core.game.node.item.Item
import core.game.world.map.Location
import core.game.world.map.zone.ZoneBorders
import core.tools.Log
import org.rs09.consts.Items
import org.rs09.consts.Vars
import java.util.concurrent.TimeUnit

/**
 * Runs one-time save-version-related hooks.
 * @author Player Name
 */

class SaveVersionHooks : LoginListener {
    override fun login(player: Player) {
        if (player.version < ServerConstants.CURRENT_SAVEFILE_VERSION) {
            log(this::class.java, Log.FINE, "Upgrading ${player.name} from ${player.version} to ${ServerConstants.CURRENT_SAVEFILE_VERSION}")

            if (player.version < 1) { // GL !1811
                // Give out crafting hoods if the player bought any crafting capes when the hoods were not obtainable
                var hasHoods = 0
                var hasCapes = 0
                val searchSpace = arrayOf(player.inventory, player.bankPrimary, player.bankSecondary)
                for (container in searchSpace) {
                    for (hood in container.getAll(Item(Items.CRAFTING_HOOD_9782))) {
                        hasHoods += hood.amount
                    }
                    for (id in arrayOf(Items.CRAFTING_CAPE_9780, Items.CRAFTING_CAPET_9781)) {
                        for (cape in container.getAll(Item(id))) {
                            hasCapes += cape.amount
                        }
                    }
                }
                val need = hasCapes - hasHoods
                if (need > 0) {
                    sendMessage(player, "<col=CC6600>You are being given $need crafting hood(s), because we think you bought $need crafting cape(s) when the hoods were still unobtainable.</col>")
                    addItemOrBank(player, Items.CRAFTING_HOOD_9782, need)
                }

                // Unlock Surok's Theme if eligible
                if (getQuestStage(player, Quests.WHAT_LIES_BELOW) > 70) {
                    player.musicPlayer.unlock(250, false)
                }

                // Migrate random-event saved location attributes to the uniform naming scheme
                for (old in arrayOf("/save:drilldemon:original-loc","/save:evilbob:prevlocation","/save:freakyf:location","supexam:loc")) {
                    val oldloc = player.getAttribute(old, player.location)
                    if (oldloc != player.location) {
                        player.setAttribute("/save:original-loc", oldloc)
                    }
                    player.removeAttribute(old)
                }

                // Set the missing tutorial island varp if eligible
                if (getAttribute(player, "/save:tutorial:complete", false)) {
                    setVarp(player, 281, 1000, true)
                }
            }

            if (player.version < 2) { //GL !1799
                // Most of the migration for this MR happens in FamiliarManager.java, but we fix up any pet items here
                val pets = Pets.values()
                for (pet in pets) {
                    for (id in arrayOf(pet.babyItemId, pet.grownItemId, pet.overgrownItemId)) {
                        replaceAllItems(player, id, id)
                        // The trick here is that replaceAllItems ignores the item charge value, and will hence cause it to be lost, making all pets authentically stack again
                    }
                }
            }

            if (player.version < 3) {
                // Damage control on Plague city. There are a few varbits that should have been set for spawning
                when (getQuestStage(player, Quests.PLAGUE_CITY)){
                    in 6..98 -> setVarbit(player, Vars.VARBIT_QUEST_PLAGUE_CITY_EDMOND_TUNNELS_1783, 1) // Edmond is in the tunnel
                    in 99..100 ->setVarbit(player, Vars.VARBIT_QUEST_PLAGUE_CITY_RESCUE_ELENA_1784, 1)  // Elena is free
                }
            }

            if (player.version < 4) { //GL !2065
                replaceAllItems(player, Items.BLURBERRY_SPECIAL_9520, Items.BLURBERRY_SPECIAL_2064)
                replaceAllItems(player, Items.BLURBERRY_SPECIAL_9521, Items.BLURBERRY_SPECIAL_2065)
                replaceAllItems(player, Items.LAMP_6796, Items.LAMP_2528)
                replaceAllItems(player, Items.RUNE_SHIELDH1_10667, Items.RUNE_SHIELDH1_7336)
                replaceAllItems(player, Items.RUNE_SHIELDH2_10670, Items.RUNE_SHIELDH2_7342)
                replaceAllItems(player, Items.RUNE_SHIELDH3_10673, Items.RUNE_SHIELDH3_7348)
                replaceAllItems(player, Items.RUNE_SHIELDH4_10676, Items.RUNE_SHIELDH4_7354)
                replaceAllItems(player, Items.RUNE_SHIELDH5_10679, Items.RUNE_SHIELDH5_7360)
                replaceAllItems(player, Items.ADAMANT_SHIELDH1_10666, Items.ADAMANT_SHIELDH1_7334)
                replaceAllItems(player, Items.ADAMANT_SHIELDH2_10669, Items.ADAMANT_SHIELDH2_7340)
                replaceAllItems(player, Items.ADAMANT_SHIELDH3_10672, Items.ADAMANT_SHIELDH3_7346)
                replaceAllItems(player, Items.ADAMANT_SHIELDH4_10675, Items.ADAMANT_SHIELDH4_7352)
                replaceAllItems(player, Items.ADAMANT_SHIELDH5_10678, Items.ADAMANT_SHIELDH5_7358)
            }

            if (player.version < 5) {
                // Migrate barbarian heavy rod training attribute
                if (getAttribute(player, "/save:barbtraining:fishing", false)) {
                    removeAttribute(player, "/save:barbtraining:fishing")
                    setAttribute(player, BarbarianTraining.attributeRod, 1)
                    setVarbit(player, 3757, 1, true)
                    player.achievementDiaryManager.finishTask(player, DiaryType.FREMENNIK,0, EasyTasks.OTTO_GODBLESSED_LEARN_BARBARIAN_FISHING)
                }
                // Delete attribute for nonexistent barb hunting training
                if (getAttribute(player, "/save:barbtraining:hunting", false)) {
                    removeAttribute(player, "/save:barbtraining:hunting")
                }
            }

            if (player.version < 6) { // GL !2552
                // Replace inauthentic rings of wealth with their authentic counterpart
                val inauthenticRings = arrayOf(
                    Items.RING_OF_WEALTH_14638,  Items.RING_OF_WEALTH_14639,
                    Items.RING_OF_WEALTH1_14640, Items.RING_OF_WEALTH1_14641,
                    Items.RING_OF_WEALTH2_14642, Items.RING_OF_WEALTH2_14643,
                    Items.RING_OF_WEALTH3_14644, Items.RING_OF_WEALTH3_14645,
                    Items.RING_OF_WEALTH4_14646, Items.RING_OF_WEALTH4_14647,
                )
                for (ring in inauthenticRings) {
                    if (ring.asItem().definition.isUnnoted) {
                        replaceAllItems(player, ring, Items.RING_OF_WEALTH_2572)
                    } else {
                        replaceAllItems(player, ring, Items.RING_OF_WEALTH_2573)
                    }
                }
                // Change stronghold lamps to correct lamp ID (it was occupying the One Small Favour lamp ID before)
                replaceAllItems(player, Items.ANTIQUE_LAMP_4447, Items.ANTIQUE_LAMP_12627)
                // Unlock the Explore emote for players who have completed the Lumbridge diary
                if (player.achievementDiaryManager.isComplete(DiaryType.LUMBRIDGE)) {
                    player.emoteManager.unlock(Emotes.EXPLORE)
                }
            }

            if (player.version < 7) {
                // GL !2313
                val state = getOrStartTimer<CropGrowth>(player)
                for (patch in state.getPatches()) {
                    if (patch.nextGrowth == 0L) {
                        // make weeds grow, if any
                        patch.nextGrowth = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(20)
                    }
                    val p = patch.plantable ?: continue
                    var changed = false
                    if (TreeState.isTreePatch(patch) && patch.isGrown() && getTreeState(patch, p) == null) {
                        changeTreeState(patch, p, null, TreeState.CHOPPABLE)
                        changed = true
                    }
                    if (patch.patch.type == PatchType.FRUIT_TREE_PATCH) {
                        changeTreeState(patch, patch.plantable, TreeState.STUMP, TreeState.CHOPPABLE)
                        changed = true
                    }
                    if (changed) {
                        patch.updateBit()
                    }
                }
                OfflineCatchup.doOfflineCatchup(player) // propagate the weed changes

                // GL !2645
                migrateJunglePotion(player)
                // GL !2647
                replaceAllItems(player, Items.BLUE_HAT_740, Items.HAT_660)
                replaceAllItems(player, Items.SKULL_964, Items.GHOSTS_SKULL_553)
            }

            // If players are inside the Meiyerditch Tunnels before getting to that point in the In Search of the Myreque quest. GL !2384
            if (player.version < 8) {
                val tunnelArea = ZoneBorders(3470, 9804, 3504, 9847)
                val stage = getQuestStage(player, Quests.IN_SEARCH_OF_THE_MYREQUE)
                if (inBorders(player, tunnelArea) && stage < InSearchOfTheMyreque.ROUTE_ENTERED_TUNNELS) {
                    // Canifis
                    teleport(player, Location(3496, 3465, 0))
                }
            }

            // Finish up
            player.version = ServerConstants.CURRENT_SAVEFILE_VERSION
        }
    }

    companion object {
        fun migrateJunglePotion(player: Player) {
            val JUNGLE_POTION_HERBS = arrayOf(Herbs.SNAKE_WEED, Herbs.ARDRIGAL, Herbs.SITO_FOIL, Herbs.VOLENCIA_MOSS, Herbs.ROGUES_PURSE)
            val oldStage = getQuestStage(player, Quests.JUNGLE_POTION)
            val newStage = when (oldStage) {
                10, 20, 30, 40, 50 -> {
                    val herb = JUNGLE_POTION_HERBS[oldStage / 10 - 1]
                    val findStage = oldStage / 10 * 2 - 1
                    val hasHerb = intArrayOf(herb.herb.id, herb.product.id).any { inInventory(player, it) || inBank(player, it) }
                    if (hasHerb) findStage + 1 else findStage
                }
                60 -> 11
                else -> return
            }
            // The new stages are lower than the old ones, which setQuestStage would refuse
            val quest = player.questRepository.getQuest(Quests.JUNGLE_POTION)
            player.questRepository.setStageNonmonotonic(quest, newStage)
        }
    }
}
