package core.game.node.entity.player.info.login

import content.global.skill.summoning.familiar.BurdenBeast
import content.global.skill.summoning.pet.Pet
import core.ServerConstants
import core.api.PersistPlayer
import core.api.log
import core.game.container.Container
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.IronmanMode
import core.game.node.entity.skill.Skills
import core.game.world.map.Location
import core.tools.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.simple.JSONArray
import org.json.simple.JSONObject
import java.io.File
import java.io.FileWriter
import java.io.IOException
import javax.script.ScriptEngineManager
import java.util.*


/**
 * Class used for saving the player's data in JSON format.
 * Files are saved in the directory defined in ServerConstants.PLAYER_SAVE_PATH
 * @param player: the player to save for.
 * @author Ceikry
 */
class PlayerSaver(val player: Player) {
    companion object {
        val contentHooks = ArrayList<PersistPlayer>()
    }
    fun populate(): JSONObject {
        val saveFile = JSONObject()
        saveVersion(saveFile)
        saveCoreData(saveFile)
        saveSkills(saveFile)
        saveSettings(saveFile)
        saveQuests(saveFile)
        saveAppearance(saveFile)
        saveSpellbook(saveFile)
        saveSavedData(saveFile)
        saveAutocast(saveFile)
        saveMusicPlayer(saveFile)
        saveFamiliarManager(saveFile)
        saveBankPinData(saveFile)
        saveHouseData(saveFile)
        saveAchievementData(saveFile)
        saveIronManData(saveFile)
        saveEmoteData(saveFile)
        saveStatManager(saveFile)
        saveAttributes(saveFile)
        savePouches(saveFile)
        savePOHStorageRoom(saveFile)
        contentHooks.forEach { it.savePlayer(player, saveFile) }
        return saveFile
    }
    fun save() = runBlocking {
        if (!player.details.saveParsed) return@runBlocking
        val json: String
        if (ServerConstants.JAVA_VERSION < 11) {
            val manager = ScriptEngineManager()
            val scriptEngine = manager.getEngineByName("JavaScript")
            if (scriptEngine == null) {
                log(this::class.java, Log.ERR, "Cannot save: Failed to load ScriptEngineManager, this is a known issue on non Java-11 versions. Set your Java version to 11 to avoid further bugs!")
                return@runBlocking
            }
            scriptEngine.put("jsonString", populate().toJSONString())
            scriptEngine.eval("result = JSON.stringify(JSON.parse(jsonString), null, 2)")
            json = scriptEngine["result"] as String
        } else json = populate().toJSONString()

        try {
            if (!File("${ServerConstants.PLAYER_SAVE_PATH}${player.name}.json").exists()) {
                File("${ServerConstants.PLAYER_SAVE_PATH}").mkdirs()
                withContext(Dispatchers.IO) {
                    File("${ServerConstants.PLAYER_SAVE_PATH}${player.name}.json").createNewFile()
                }
            }
            withContext(Dispatchers.IO) {
                FileWriter("${ServerConstants.PLAYER_SAVE_PATH}${player.name}.json").use { file ->
                    file.write(json)
                    file.flush()
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun savePouches(root: JSONObject) {
        player.pouchManager.save(root)
    }

    fun savePOHStorageRoom(root: JSONObject) {
        root["pohstorage"] = player.getPOHStorageState().toJson()
    }

    fun saveVersion(root: JSONObject) {
        root["version"] = player.version
    }

    fun saveAttributes(root: JSONObject) {
        if (player.gameAttributes.savedAttributes.isNotEmpty()) {
            val attrs = JSONArray()
            for (key in player.gameAttributes.savedAttributes) {
                val value = player.gameAttributes.attributes[key]
                value ?: continue
                val isExpirable = player.gameAttributes.keyExpirations.containsKey(key)
                val attr = JSONObject()
                val type = when (value) {
                    is Int -> "int"
                    is Boolean -> "bool"
                    is Long -> "long"
                    is Short -> "short"
                    is String -> "str"
                    is Byte -> "byte"
                    is Location -> "location"
                    else -> "null".also { log(this::class.java, Log.WARN,  "Invalid attribute type for key: $key in PlayerSaver.kt Line 115") }
                }
                attr["type"] = type
                attr["key"] = key
                if (value is Byte) {
                    val asString = Base64.getEncoder().encodeToString(byteArrayOf(value))
                    attr["value"] = asString
                } else {
                    attr["value"] = value as? Boolean ?: value.toString()
                }
                if (isExpirable) {
                    attr["expirable"] = true
                    attr["expiration-time"] = player.gameAttributes.keyExpirations[key].toString()
                }
                attrs.add(attr)
            }
            root["attributes"] = attrs
        }
    }

    fun saveStatManager(root: JSONObject) {
        val statistics = JSONArray()
        root["statistics"] = statistics
    }

    fun saveEmoteData(root: JSONObject) {
        if (player.emoteManager.isSaveRequired) {
            val emoteData = JSONArray()
            player.emoteManager.emotes.forEach {
                emoteData.add(it.ordinal.toString())
            }
            root["emoteData"] = emoteData
        }
    }

    fun saveIronManData(root: JSONObject) {
        if (player.ironmanManager.mode != IronmanMode.NONE) {
            root["ironManMode"] = player.ironmanManager.mode.ordinal.toString()
        }
    }

    fun saveAchievementData(root: JSONObject) {
        val achievementData = JSONArray()
        player.achievementDiaryManager.diarys.forEach {
            val diary = JSONObject()
            val startedLevels = JSONArray()
            it.levelStarted.map { startedLevels.add(it) }
            diary["startedLevels"] = startedLevels
            val completedLevels = JSONArray()
            it.taskCompleted.forEach {
                val level = JSONArray()
                it.map { level.add(it) }
                completedLevels.add(level)
            }
            diary["completedLevels"] = completedLevels
            val rewardedLevels = JSONArray()
            it.levelRewarded.map { rewardedLevels.add(it) }
            diary["rewardedLevels"] = rewardedLevels
            val diaryCollector = JSONObject()
            diaryCollector[it.type.name] = diary
            achievementData.add(diaryCollector)
        }
        root["achievementDiaries"] = achievementData
    }

    fun saveHouseData(root: JSONObject) {
        val manager = player.houseManager
        val houseData = JSONObject()
        houseData["location"] = manager.location.ordinal.toString()
        houseData["style"] = manager.style.ordinal.toString()
        houseData["crest"] = manager.crest.ordinal.toString()
        if (manager.servant != null) {
            val servant = JSONObject()
            servant["type"] = manager.servant!!.type.ordinal.toString()
            servant["uses"] = manager.servant!!.uses.toString()
            if (manager.servant!!.item != null) {
                val item = JSONObject()
                item["id"] = manager.servant!!.item.id.toString()
                item["amount"] = manager.servant!!.item.amount.toString()
                servant["item"] = item
            }
            servant["greet"] = manager.servant!!.isGreet
            houseData["servant"] = servant
        }
        val rooms = JSONArray()
        for ((x, rx) in player.houseManager.rooms.withIndex()) {
            for ((y, ry) in rx.withIndex()) {
                for ((z, rz) in ry.withIndex()) {
                    if (rz != null) {
                        val r = JSONObject()
                        r["z"] = z.toString()
                        r["x"] = x.toString()
                        r["y"] = y.toString()
                        r["properties"] = rz.properties.ordinal.toString()
                        r["rotation"] = rz.rotation.ordinal.toString()
                        val hotspots = JSONArray()
                        var hotspotIndex = 0
                        rz.hotspots.forEach {
                            if (it.decorationIndex > -1) {
                                val hotspot = JSONObject()
                                hotspot["hotspotIndex"] = hotspotIndex.toString()
                                hotspot["decorationIndex"] = it.decorationIndex.toString()
                                hotspots.add(hotspot)
                            }
                            hotspotIndex++
                        }
                        r["hotspots"] = hotspots
                        rooms.add(r)
                    }
                }
            }
        }
        houseData["rooms"] = rooms
        root["houseData"] = houseData
    }

    fun saveBankPinData(root: JSONObject) {
        val bankPinManager = JSONObject()
        if (player.bankPinManager.hasPin()) {
            bankPinManager["pin"] = player.bankPinManager.pin.toString()
        }
        bankPinManager["longRecovery"] = player.bankPinManager.isLongRecovery
        if (player.bankPinManager.status.ordinal != 0) {
            bankPinManager["status"] = player.bankPinManager.status.ordinal.toString()
        }
        if (player.bankPinManager.pendingDelay != -1L && player.bankPinManager.pendingDelay > System.currentTimeMillis()) {
            bankPinManager["pendingDelay"] = player.bankPinManager.pendingDelay.toString()
        }
        if (player.bankPinManager.tryDelay > System.currentTimeMillis()) {
            bankPinManager["tryDelay"] = player.bankPinManager.tryDelay.toString()
        }
        root["bankPinManager"] = bankPinManager
    }

    fun saveFamiliarManager(root: JSONObject) {
        val familiarManager = JSONObject()
        val petDetails = JSONObject()
        player.familiarManager.petDetails.map {
            val petId = it.key
            val petData = JSONArray()
            for (v in it.value) {
                val pet = JSONObject()
                pet["hunger"] = v.hunger.toString()
                pet["growth"] = v.growth.toString()
                petData.add(pet)
            }
            petDetails.put(petId.toString(), petData)
        }
        familiarManager["petDetails"] = petDetails
        if (player.familiarManager.hasPet()) {
            familiarManager["currentPet"] = (player.familiarManager.familiar as Pet).itemId.toString()
        } else if (player.familiarManager.hasFamiliar()) {
            val familiar = JSONObject()
            familiar["originalId"] = player.familiarManager.familiar.originalId.toString()
            familiar["ticks"] = player.familiarManager.familiar.ticks.toString()
            familiar["specialPoints"] = player.familiarManager.familiar.specialPoints.toString()
            if (player.familiarManager.familiar.isBurdenBeast && !(player.familiarManager.familiar as BurdenBeast).container.isEmpty) {
                val familiarInventory = saveContainer((player.familiarManager.familiar as BurdenBeast).container)
                familiar["inventory"] = familiarInventory
            }
            familiar["lifepoints"] = player.familiarManager.familiar.skills.lifepoints
            familiarManager["familiar"] = familiar

        }
        root["familiarManager"] = familiarManager
    }

    fun saveMusicPlayer(root: JSONObject) {
        val unlockedMusic = JSONArray()
        player.musicPlayer.unlocked.values.forEach {
            unlockedMusic.add(it.id.toString())
        }
        root["unlockedMusic"] = unlockedMusic
    }

    fun saveAutocast(root: JSONObject) {
        player.properties.autocastSpell ?: return
        val spell = JSONObject()
        spell["book"] = player.properties.autocastSpell.book.ordinal.toString()
        spell["spellId"] = player.properties.autocastSpell.spellId.toString()
        root["autocastSpell"] = spell
    }

    fun saveSavedData(root: JSONObject) {
        saveActivityData(root)
        saveQuestData(root)
        saveGlobalData(root)
    }

    fun saveGlobalData(root: JSONObject) {
        val globalData = JSONObject()
        globalData["homeTeleportDelay"] = player.savedData.globalData.homeTeleportDelay.toString()
        globalData["lumbridgeRope"] = player.savedData.globalData.hasTiedLumbridgeRope()
        globalData["apprentice"] = player.savedData.globalData.hasSpokenToApprentice()
        globalData["assistTime"] = player.savedData.globalData.assistTime.toString()
        val assistExperience = JSONArray()
        player.savedData.globalData.assistExperience.map {
            assistExperience.add(it.toString())
        }
        globalData["assistExperience"] = assistExperience
        val strongholdRewards = JSONArray()
        player.savedData.globalData.strongHoldRewards.map {
            strongholdRewards.add(it)
        }
        globalData["strongHoldRewards"] = strongholdRewards
        globalData["chatPing"] = player.savedData.globalData.chatPing.toString()
        globalData["tutorClaim"] = player.savedData.globalData.tutorClaim.toString()
        globalData["luthasTask"] = player.savedData.globalData.isLuthasTask
        globalData["karamjaBananas"] = player.savedData.globalData.karamjaBananas.toString()
        globalData["silkSteal"] = player.savedData.globalData.silkSteal.toString()
        globalData["zafAmount"] = player.savedData.globalData.zaffAmount.toString()
        globalData["zafTime"] = player.savedData.globalData.zafTime.toString()
        globalData["fritzGlass"] = player.savedData.globalData.isFritzGlass
        globalData["wydinEmployee"] = player.savedData.globalData.isWydinEmployee
        globalData["geTutorial"] = player.savedData.globalData.isGeTutorial
        globalData["essenceTeleporter"] = player.savedData.globalData.essenceTeleporter.toString()
        globalData["recoilDamage"] = player.savedData.globalData.recoilDamage.toString()
        globalData["doubleExpDelay"] = player.savedData.globalData.doubleExpDelay.toString()
        globalData["joinedMonastery"] = player.savedData.globalData.isJoinedMonastery
        val readPlaques = JSONArray()
        player.savedData.globalData.readPlaques.map {
            readPlaques.add(it)
        }
        globalData["readPlaques"] = readPlaques
        globalData["forgingUses"] = player.savedData.globalData.forgingUses.toString()
        globalData["ectoCharges"] = player.savedData.globalData.ectoCharges.toString()
        globalData["dropDelay"] = player.savedData.globalData.dropDelay.toString()
        val abyssData = JSONArray()
        player.savedData.globalData.abyssData.map {
            abyssData.add(it)
        }
        globalData["abyssData"] = abyssData
        val rcDecays = JSONArray()
        player.savedData.globalData.rcDecays.map {
            rcDecays.add(it.toString())
        }
        globalData["rcDecays"] = rcDecays
        globalData["disableDeathScreen"] = player.savedData.globalData.isDeathScreenDisabled
        globalData["playerTestStage"] = player.savedData.globalData.playerTestStage.toString()
        globalData["charmingDelay"] = player.savedData.globalData.charmingDelay.toString()
        val travelLogs = JSONArray()
        player.savedData.globalData.travelLogs.map {
            travelLogs.add(it)
        }
        globalData["travelLogs"] = travelLogs
        val godBooks = JSONArray()
        player.savedData.globalData.godBooks.map {
            godBooks.add(it)
        }
        globalData["godBooks"] = godBooks
        globalData["disableNews"] = player.savedData.globalData.isDisableNews
        val godPages = JSONArray()
        player.savedData.globalData.godPages.map {
            godPages.add(it)
        }
        globalData["godPages"] = godPages
        globalData["overChargeDelay"] = player.savedData.globalData.overChargeDelay.toString()
        val bossCounters = JSONArray()
        player.savedData.globalData.bossCounters.map {
            bossCounters.add(it.toString())
        }
        globalData["bossCounters"] = bossCounters
        globalData["barrowsLoots"] = player.savedData.globalData.barrowsLoots.toString()
        globalData["lootSharePoints"] = player.savedData.globalData.lootSharePoints.toString()
        globalData["lootShareDelay"] = player.savedData.globalData.lootShareDelay.toString()
        globalData["doubleExp"] = player.savedData.globalData.doubleExp.toString()
        globalData["globalTeleporterDelay"] = player.savedData.globalData.globalTeleporterDelay.toString()
        globalData["starSpriteDelay"] = player.savedData.globalData.starSpriteDelay.toString()
        globalData["runReplenishDelay"] = player.savedData.globalData.runReplenishDelay.toString()
        globalData["runReplenishCharges"] = player.savedData.globalData.runReplenishCharges.toString()
        globalData["lowAlchemyCharges"] = player.savedData.globalData.lowAlchemyCharges.toString()
        globalData["lowAlchemyDelay"] = player.savedData.globalData.lowAlchemyDelay.toString()
        globalData["magicSkillCapeDelay"] = player.savedData.globalData.magicSkillCapeDelay.toString()
        globalData["hunterCapeDelay"] = player.savedData.globalData.hunterCapeDelay.toString()
        globalData["hunterCapeCharges"] = player.savedData.globalData.hunterCapeCharges.toString()
        globalData["taskAmount"] = player.savedData.globalData.taskAmount.toString()
        globalData["taskPoints"] = player.savedData.globalData.taskPoints.toString()
        globalData["macroDisabled"] = player.savedData.globalData.macroDisabled
        root["globalData"] = globalData
    }

    fun saveQuestData(root: JSONObject) {
        val questData = JSONObject()
        val draynorLever = JSONArray()
        player.savedData.questData.draynorLever.map {
            draynorLever.add(it)
        }
        questData["draynorLever"] = draynorLever
        val dslayer = JSONArray()
        player.savedData.questData.dragonSlayer.map {
            dslayer.add(it)
        }
        questData["dragonSlayer"] = dslayer
        questData["dragonSlayerPlanks"] = player.savedData.questData.dragonSlayerPlanks.toString()
        val demonSlayer = JSONArray()
        player.savedData.questData.demonSlayer.map {
            demonSlayer.add(it)
        }
        questData["demonSlayer"] = demonSlayer
        val cooksAssistant = JSONArray()
        player.savedData.questData.cooksAssistant.map {
            cooksAssistant.add(it)
        }
        questData["cooksAssistant"] = cooksAssistant
        questData["gardenerAttack"] = player.savedData.questData.isGardenerAttack
        questData["talkedDrezel"] = player.savedData.questData.isTalkedDrezel
        val desertTreasureNode = JSONArray()
        player.savedData.questData.desertTreasure.forEach {
            val item = JSONObject()
            item["id"] = it.id.toString()
            item["amount"] = it.amount.toString()
            desertTreasureNode.add(item)
        }
        questData["desertTreasureNode"] = desertTreasureNode
        questData["witchsExperimentStage"] = player.savedData.questData.witchsExperimentStage.toString()
        questData["witchsExperimentKilled"] = player.savedData.questData.isWitchsExperimentKilled
        root["questData"] = questData
    }

    fun saveActivityData(root: JSONObject) {
        val activityData = JSONObject()
        activityData["pestPoints"] = player.savedData.activityData.pestPoints.toString()
        activityData["warriorGuildTokens"] = player.savedData.activityData.warriorGuildTokens.toString()
        activityData["bountyHunterRate"] = player.savedData.activityData.bountyHunterRate.toString()
        activityData["bountyRogueRate"] = player.savedData.activityData.bountyRogueRate.toString()
        activityData["barrowKills"] = player.savedData.activityData.barrowKills.toString()
        val barrowBrothers = JSONArray()
        player.savedData.activityData.barrowBrothers.map {
            barrowBrothers.add(it)
        }
        activityData["barrowBrothers"] = barrowBrothers
        activityData["barrowTunnelIndex"] = player.savedData.activityData.barrowTunnelIndex.toString()
        activityData["kolodionStage"] = player.savedData.activityData.kolodionStage.toString()
        val godCasts = JSONArray()
        player.savedData.activityData.godCasts.map {
            godCasts.add(it.toString())
        }
        activityData["godCasts"] = godCasts
        activityData["kolodionBoss"] = player.savedData.activityData.kolodionBoss.toString()
        activityData["elnockSupplies"] = player.savedData.activityData.isElnockSupplies
        activityData["lastBorkBattle"] = player.savedData.activityData.lastBorkBattle.toString()
        activityData["startedMta"] = player.savedData.activityData.isStartedMta
        activityData["lostCannon"] = player.savedData.activityData.isLostCannon
        val pizazzPoints = JSONArray()
        player.savedData.activityData.pizazzPoints.map {
            pizazzPoints.add(it.toString())
        }
        activityData["pizazzPoints"] = pizazzPoints
        activityData["bonesToPeaches"] = player.savedData.activityData.isBonesToPeaches
        activityData["solvedMazes"] = player.savedData.activityData.solvedMazes.toString()
        activityData["fogRating"] = player.savedData.activityData.fogRating.toString()
        activityData["borkKills"] = player.savedData.activityData.borkKills.toString()
        activityData["hardcoreDeath"] = player.savedData.activityData.hardcoreDeath
        activityData["topGrabbed"] = player.savedData.activityData.isTopGrabbed
        root["activityData"] = activityData
    }

    fun saveSpellbook(root: JSONObject) {
        root["spellbook"] = player.spellBookManager.spellBook.toString()
    }

    fun saveAppearance(root: JSONObject) {
        val appearance = JSONObject()
        appearance["gender"] = player.appearance.gender.toByte().toString()
        val appearanceCache = JSONArray()
        player.appearance.appearanceCache.forEach {
            val bodyPart = JSONObject()
            bodyPart["look"] = it.look.toString()
            bodyPart["color"] = it.color.toString()
            appearanceCache.add(bodyPart)
        }
        appearance["appearance_cache"] = appearanceCache
        root["appearance"] = appearance
    }

    fun saveQuests(root: JSONObject) {
        val quests = JSONObject()
        quests["points"] = player.questRepository.points.toString()
        val questStages = JSONArray()
        player.questRepository.questList.map {
            val quest = JSONObject()
            quest["questId"] = it.key.toString()
            quest["questStage"] = it.value.toString()
            questStages.add(quest)
        }
        quests["questStages"] = questStages
        root["quests"] = quests
    }

    fun saveSettings(root: JSONObject) {
        val settings = JSONObject()
        settings["brightness"] = player.settings.brightness.toString()
        settings["musicVolume"] = player.settings.musicVolume.toString()
        settings["soundEffectVolume"] = player.settings.soundEffectVolume.toString()
        settings["areaSoundVolume"] = player.settings.areaSoundVolume.toString()
        settings["publicChatSetting"] = player.settings.publicChatSetting.toString()
        settings["privateChatSetting"] = player.settings.privateChatSetting.toString()
        settings["clanChatSetting"] = player.settings.clanChatSetting.toString()
        settings["tradeSetting"] = player.settings.tradeSetting.toString()
        settings["assistSetting"] = player.settings.assistSetting.toString()
        settings["runEnergy"] = player.settings.runEnergy.toString()
        settings["specialEnergy"] = player.settings.specialEnergy.toString()
        settings["attackStyle"] = player.settings.attackStyleIndex.toString()
        settings["singleMouse"] = player.settings.isSingleMouseButton
        settings["disableChatEffects"] = player.settings.isDisableChatEffects
        settings["splitPrivate"] = player.settings.isSplitPrivateChat
        settings["acceptAid"] = player.settings.isAcceptAid
        settings["runToggled"] = player.settings.isRunToggled
        settings["retaliation"] = player.properties.isRetaliating
        root["settings"] = settings
    }

    fun saveSkills(root: JSONObject) {
        val skills = JSONArray()
        for (i in 0 until 24) {
            val skill = JSONObject()
            skill["id"] = i.toString()
            skill["static"] = player.skills.staticLevels[i].toString()
            skill["dynamic"] = player.skills.dynamicLevels[i].toString()
            if (i == Skills.HITPOINTS) {
                skill["lifepoints"] = player.skills.lifepoints.toString()
            }
            if (i == Skills.PRAYER) {
                skill["prayerPoints"] = player.skills.prayerPoints.toString()
            }
            skill["experience"] = player.skills.getExperience(i).toString()
            skills.add(skill)
        }
        root["skills"] = skills
        root["totalEXP"] = player.skills.experienceGained.toString()
        root["xp_rate"] = player.skills.xpRate.ordinal.toString()
        if (player.skills.combatMilestone > 0 || player.skills.skillMilestone > 0) {
            val milestone = JSONObject()
            milestone["combatMilestone"] = player.skills.combatMilestone.toString()
            milestone["skillMilestone"] = player.skills.skillMilestone.toString()
            root["milestone"] = milestone
        }
    }

    fun saveContainer(container: Container): JSONArray {
        val json = JSONArray()
        container.toArray().forEach {
            if (it != null) {
                val item = JSONObject()
                item["slot"] = it.slot.toString()
                item["id"] = it.id.toString()
                item["amount"] = it.amount.toString()
                item["charge"] = it.charge.toString()
                json.add(item)
            }
        }
        return json
    }

    fun saveCoreData(root: JSONObject) {
        val coreData = JSONObject()
        val inventory = saveContainer(player.inventory)
        coreData["inventory"] = inventory

        val bank = saveContainer(player.bankPrimary)
        coreData["bank"] = bank

        val bankSecondary = saveContainer(player.bankSecondary)
        coreData["bankSecondary"] = bankSecondary

        val bankTabs = JSONArray()
        for (i in player.bankPrimary.tabStartSlot.indices) {
            val tab = JSONObject()
            tab["index"] = i.toString()
            tab["startSlot"] = player.bankPrimary.tabStartSlot[i].toString()
            bankTabs.add(tab)
        }
        coreData["bankTabs"] = bankTabs

        val bankTabsSecondary = JSONArray()
        for (i in player.bankSecondary.tabStartSlot.indices) {
            val tab = JSONObject()
            tab["index"] = i.toString()
            tab["startSlot"] = player.bankSecondary.tabStartSlot[i].toString()
            bankTabsSecondary.add(tab)
        }
        coreData["bankTabsSecondary"] = bankTabsSecondary

        coreData["useSecondaryBank"] = player.useSecondaryBank

        val equipment = saveContainer(player.equipment)
        coreData["equipment"] = equipment

        val loctemp = player.location
        val locStr = "${loctemp.x},${loctemp.y},${loctemp.z}"
        coreData["location"] = locStr

        val varpData = JSONArray()
        for ((index, value) in player.varpMap) {
            if (!(player.saveVarp[index] ?: false)) continue
            if (value == 0) continue

            val varpObj = JSONObject()
            varpObj["index"] = index.toString()
            varpObj["value"] = value.toString()
            varpData.add(varpObj)
        }
        coreData["varp"] = varpData

        val timerData = JSONObject()
        player.timers.saveTimers(timerData)
        coreData["timers"] = timerData

        root["core_data"] = coreData
    }
}
