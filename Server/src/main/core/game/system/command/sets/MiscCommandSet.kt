package core.game.system.command.sets

import content.global.handlers.iface.*
import content.global.handlers.iface.RulesAndInfo.CONFIRMED_RULES_ATTRIBUTE
import content.global.skill.summoning.familiar.Familiar
import content.global.skill.cooking.fermenting.BrewGrowth
import content.global.skill.farming.timers.*
import content.minigame.fishingtrawler.TrawlerLoot
import content.region.misthalin.draynor.quest.anma.AnmaCutscene
import core.ServerConstants
import core.api.*
import core.api.utils.permadeath
import core.cache.def.impl.NPCDefinition
import core.cache.def.impl.SceneryDefinition
import core.cache.def.impl.VarbitDefinition
import core.game.bots.AIRepository
import core.game.component.Component
import core.game.ge.GrandExchange
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.Rights
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.system.command.Command
import core.game.system.command.CommandMapping
import core.game.system.command.Privilege
import core.game.system.communication.CommunicationInfo
import core.game.world.map.RegionManager
import core.game.world.repository.GE_NEWS_MUTE_ATTRIBUTE
import core.game.world.map.build.DynamicRegion
import core.game.world.repository.Repository
import core.game.node.entity.combat.equipment.WeaponInterface
import core.plugin.Initializable
import core.tools.Log
import core.tools.StringUtils
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.rs09.consts.Components
import org.rs09.consts.Items
import java.awt.HeadlessException
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.math.BigDecimal
import java.math.RoundingMode

private const val INFINITE_SPECIAL_ATTRIBUTE = "infinite-special"
private const val ALLOW_ADMIN_AGGRESSION_ATTRIBUTE = "/save:allow_admin_aggression"

private fun resolveBooleanToggle(player: Player, args: Array<String>, attribute: String): Boolean? {
    return when {
        args.size < 2 -> !player.getAttribute(attribute, false)
        args[1].equals("true", ignoreCase = true) -> true
        args[1].equals("false", ignoreCase = true) -> false
        else -> null
    }
}

private fun setBooleanAttribute(player: Player, attribute: String, enabled: Boolean, label: String) {
    if (enabled) {
        setAttribute(player, attribute, true)
    } else {
        removeAttribute(player, attribute)
    }
    sendMessage(player, "$label is now ${if (enabled) "enabled" else "disabled"}.")
}

@Initializable
class MiscCommandSet : CommandSet(Privilege.ADMIN) {
    override fun defineCommands() {

        /**
         * Toggles debug mode
         */
        define("debug", Privilege.STANDARD, "::debug", "Toggles debug mode.") { player, _ ->
            player.toggleDebug()
        }

        define("calcaccuracy", Privilege.STANDARD, "::calcaccuracy <lt>NPC ID<gt>", "Calculates and prints your current chance to hit a given NPC.") { player, args ->
            val handler = player.getSwingHandler(false)
            player.sendMessage("handler type: ${handler.type}")
            val accuracy = handler.calculateAccuracy(player)
            player.sendMessage("calculateAccuracy: ${accuracy}")

            if (args.size > 1)
            {
                val npcId: Int = args[1].toInt()
                val npc = NPC(npcId)
                npc.initConfig()
                player.sendMessage("npc: ${npc.name}. npc defence: ${npc.skills.getLevel(Skills.DEFENCE)}")
                val defence = handler.calculateDefence(npc, player)
                player.sendMessage("calculateDefence: ${defence}")
                val chance: Double = if (accuracy > defence) {
                    1.0 - ((defence + 2.0) / (2.0 * (accuracy + 1.0)))
                } else {
                    accuracy / (2.0 * (defence + 1.0))
                }
                player.sendMessage("chance to hit: ${chance}")
            }
        }

        define("anmacs", Privilege.ADMIN, "::anmacs", "Starts the AnmaCutscene sequence for testing.") { player, _ ->
            AnmaCutscene(player).start()
        }

        define("setsaveversion", Privilege.ADMIN, "::setsaveversion <lt>version<gt>", "Overrides your save version to <lt>version<gt> so migration logic can run.") { player, args ->
            try{
                player.version = args[1].toInt()
                notify(player, "Setting save version to ${player.version}")
            }
            catch (nfe: NumberFormatException){
                reject(player, "Save versions can only be an integer")
            }
        }

        /**
         * Prints player's current location
         */
        define("loc", Privilege.STANDARD, "::loc", "Prints quite a lot of information about your current location.") { player, _->
            val l = player.location
            val r = l.region
            var obj: Scenery? = null
            notify(player,"Absolute: " + l + ", regional: [" + l.localX + ", " + l.localY + "], chunk: [" + l.chunkOffsetX + ", " + l.chunkOffsetY + "], flag: [" + RegionManager.isTeleportPermitted(l) + ", " + RegionManager.getClippingFlag(l) + ", " + RegionManager.isLandscape(l) + "].")
            notify(player,"Region: [id=" + l.regionId + ", active=" + r.isActive + ", instanced=" + (r is DynamicRegion) + "], obj=" + RegionManager.getObject(l) + ".")
            notify(player, "Jagex: ${l.z}_${l.regionId shr 8}_${l.regionId and 0xFF}_${l.localX}_${l.localY}")
            notify(player,"Object: " + RegionManager.getObject(l).also{obj = it} + ".")
            notify(player,"Object Varp: " + obj?.definition?.configFile?.varpId + " offset: " + obj?.definition?.configFile?.startBit + " size: " + (obj?.definition?.configFile?.startBit?.minus(obj?.definition?.configFile?.startBit!!)))
            if (player.playerFlags.lastSceneGraph == null) {
                log(this::class.java, Log.FINE, "No viewport")
            } else {
                log(this::class.java, Log.FINE, "Viewport: " + l.getSceneX(player.playerFlags.lastSceneGraph!!) + "," + l.getSceneY(player.playerFlags.lastSceneGraph!!))
            }
            val loc = "Location(" + l.x + ", " + l.y + ", " + l.z + ")"
            log(this::class.java, Log.FINE, loc + "; " + player.playerFlags.lastSceneGraph + ", " + l.localX + ", " + l.localY)
            try {
                val stringSelection = StringSelection(loc)
                val clpbrd = Toolkit.getDefaultToolkit().systemClipboard
                clpbrd.setContents(stringSelection, null)
                notify(player, "Coordinates copied to clipboard.")
            } catch (e: HeadlessException) {
                reject(player, "NOTE: Paste will not be available due to remote server.")
            }
        }

        define("clipping", Privilege.STANDARD, "::objects", "Prints the clipping flags at your current coordinates") { player, args ->
            if (args.size != 1) reject(player, "::objects doesn't support arguments")
            val chunk = player.location.chunk
            val x = player.location.chunkOffsetX
            val y = player.location.chunkOffsetY
            val clip = chunk.clippingFlags.getFlag(x, y)
            val proj = chunk.projectileFlags.getFlag(x, y)
            sendMessage(player, "Clipping $clip, projectile $proj")
        }

        /**
         * Tells the player to use loc
         */
        define("pos", Privilege.STANDARD) { player, _->
            notify(player, "Do you mean ::loc?")
        }

        /**
         * Tells the player to use loc
         */
        define("coords", Privilege.STANDARD) { player, _->
            notify(player, "Do you mean ::loc?")
        }

        define("calcmaxhit", Privilege.STANDARD, "::calcmaxhit", "Calculates and prints your current maximum hit.") { player, _ ->
            val swingHandler = player.getSwingHandler(false)
            val hit = swingHandler.calculateHit(player, player, 1.0)
            notify(player, "max hit: ${hit} (${(swingHandler as Object).getClass().getName()})")
        }

        /**
         * Prints player's and given NPC's raw defence and attack values, and the chance for the player to be hit using a given swing handler.
         */
        define("calcdefence", Privilege.STANDARD, "::calcdefence <lt>NPC ID<gt> <lt>opt: swing handler<gt>", "Calculates and prints your current raw defence values for Melee, Ranged and Magic against a given NPC. Supply a swing handler to specify what calculation is done.") { player, args ->
            val swingHandlers = mapOf(
                "melee"     to core.game.node.entity.combat.MeleeSwingHandler(),
                "ranged"    to core.game.node.entity.combat.RangeSwingHandler(),
                "magic"     to core.game.node.entity.combat.MagicSwingHandler(),
                "ma_melee"  to core.game.node.entity.combat.MagicalMeleeSwingHandler,
                "ma_ranged" to core.game.node.entity.combat.MagicalRangedSwingHandler,
                "ra_melee"  to core.game.node.entity.combat.RangedMeleeSwingHandler,
            )
            fun hitChance(accuracy: Int, defence: Int): Double {
                return if (accuracy > defence) {
                    1.0 - ((defence + 2.0) / (2.0 * (accuracy + 1.0)))
                } else {
                    accuracy / (2.0 * (defence + 1.0))
                }
            }
            fun round(initialValue: Double): Double {
                return BigDecimal(initialValue.toString()).setScale(4, RoundingMode.UP).toDouble() * 100
            }
            if (args.size > 1 && args[1].toIntOrNull() == null) {
                reject(player, "Syntax error: ::calcdefence <lt>NPC ID<gt> <lt>opt: swing handler<gt>")
                return@define
            }
            if (args.size > 2 && args[2].lowercase() !in swingHandlers.keys) {
                reject(player, "Valid handlers: ${swingHandlers.keys.joinToString(", ")}")
                return@define
            }
            var attacker: core.game.node.entity.Entity = player
            if (args.size > 1) {
                val npcId = args[1].toInt()
                val npc = NPC(npcId)
                npc.initConfig()
                attacker = npc
                val bonuses = npc.properties.bonuses
                var maxBonus = Int.MIN_VALUE
                var maxIndex = 0
                for (i in 0..4) {
                    if (i in bonuses.indices) {
                        val v = bonuses[i]
                        if (v > maxBonus) {
                            maxBonus = v
                            maxIndex = i
                        }
                    }
                }
                if (maxBonus == Int.MIN_VALUE) {
                    maxBonus = 0
                    maxIndex = 0
                }
                npc.properties.attackStyle = WeaponInterface.AttackStyle(WeaponInterface.STYLE_CONTROLLED, maxIndex)
                notify(player, "Calculating defence against NPC: ${npc.name} (ID $npcId)")
            } else {
                notify(player, "Calculating defence against yourself (no NPC specified).")
            }
            if (args.size < 3) {
                for ((n, h) in swingHandlers.entries.take(3)) {
                    val accuracy = h.calculateAccuracy(attacker)
                    val defence = h.calculateDefence(player, attacker)
                    val hitChance = round(hitChance(accuracy, defence))
                    notify(player, "Your $n defence: $defence; Attacker acc.: $accuracy; Hit chance: $hitChance%")
                }
            } else {
                val n = args[2]
                val h = swingHandlers[n]!!
                val accuracy = h.calculateAccuracy(attacker)
                val defence = h.calculateDefence(player, attacker)
                val hitChance = round(hitChance(accuracy, defence))
                notify(player, "Your $n defence: $defence; Attacker acc.: $accuracy; Hit chance: $hitChance%")
            }
        }

        /**
         * Empty a player's inventory
         * ADMIN only (for obvious reasons)
         */
        define("empty", Privilege.ADMIN, "", "Empties/clears your inventory.") { player,_->
            player.inventory.clear()
            player.inventory.refresh()
        }

        /**
         * Announces a message in chat (NEWS)
         */
        define("announce", Privilege.ADMIN, "::announce <lt>String<gt>", "Sends the given string as a News message.") { _ ,args ->
            val message = args.slice(1 until args.size).joinToString(" ")
            Repository.sendNews(message)
        }

        /**
         * Lists the players currently online
         */
        define("players", Privilege.MODERATOR, "::players", "Lists the online players.") { player, _ ->
            val rights = player.rights.ordinal
            if (player!!.interfaceManager.isOpened && player.interfaceManager.opened.id != Components.QUESTJOURNAL_SCROLL_275 || player.locks.isMovementLocked || player.locks.isTeleportLocked) {
                reject(player, "Please finish what you're doing first.")
            }
            player.interfaceManager.open(Component(Components.QUESTJOURNAL_SCROLL_275))
            var i = 0
            while (i < 257) {
                player.packetDispatch.sendString("", 275, i)
                i++
            }
            val red = "<col=8A0808>"
            player.packetDispatch.sendString("<col=8A0808>" + "Players" + "</col>", 275, 2)
            var lineStart = 11
            for(p in Repository.players){
                if(!p.isArtificial)
                    player.packetDispatch.sendString(red + "<img=" + (Rights.getChatIcon(p) - 1) + ">" + p.username + if(rights > 0) " [ip=" + p.details.ipAddress + ", name=" + p.details.compName + "]" else "",275,lineStart++)
            }
        }

        /**
         * Lists information about a bot
         */
        define("botinfo", Privilege.STANDARD, "::botinfo <lt>botname<gt>", "Prints debug information about a bot") { player, args ->
            val scriptInstances = AIRepository.PulseRepository

            // Find the bot with the given name (non-case sensitive, concat args by space)
            val botName = args.slice(1 until args.size).joinToString(" ").lowercase()
            val bot = scriptInstances[botName]
            if (bot == null) {
                reject(player, "No bot with that name found.")
                return@define
            }
            val botInfo = bot.botScript.toString()
            // Print the bot's information, max 80chars per line
            botInfo.chunked(80).forEach { notify(player, it) }
        }

        /**
         * Opens the credit/voting shop
         */
        define("shop", Privilege.STANDARD, "::shop", "Opens the credit shop.") { player, _ ->
            if (player.locks.isInteractionLocked || player.locks.isMovementLocked) {
                sendMessage(player, "You can't open the shop right now.")
            } else player.interfaceManager.open(Component(Components.CREDIT_SHOP))
        }

        /**
         * Shows the player a list of currently active GE sell offers or toggles muting sell offer News announcements.
         */
        define("ge", Privilege.STANDARD, "::ge <lt>MODE<gt> (Modes: buying, selling, search, bots, botsearch, mute)", "Various commands for viewing GE offers.") { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::ge mode", "Available modes: buying, selling, search, bots, botsearch, mute")
            }
            val mode = args[1]
            when (mode) {
                "buying" -> showGeBuy(player)
                "selling" -> showGeSell(player)
                "search" -> showGeInputDialogue(player, args, ::showOffers)
                "bots" -> showGeBots(player)
                "botsearch" -> showGeInputDialogue(player, args, ::showGeBotsearch)
                "mute" -> {
                    val currentlyMuted = getAttribute(player, GE_NEWS_MUTE_ATTRIBUTE, false)
                    if (currentlyMuted) {
                        removeAttribute(player, GE_NEWS_MUTE_ATTRIBUTE)
                    } else {
                        setAttribute(player, GE_NEWS_MUTE_ATTRIBUTE, true)
                    }
                    sendMessage(player, "GE sell offer news is now ${if (currentlyMuted) "visible" else "hidden"}.")
                }

                else -> reject(
                    player,
                    "Invalid mode used. Available modes are: buying, selling, search, bots, botsearch, mute"
                )
            }
        }

        /**
         * List all commands
         */
        define("commands", Privilege.STANDARD, "::commands <lt>page<gt>", "Lists all the commands (you are here.)") { player, args ->
            val page = if (args.size > 1) (args[1].toIntOrNull() ?: 1) - 1 else 0
            val pages = CommandMapping.getPageIndices(player.rights.ordinal)
            val end = if (page < (pages.size - 1)) pages[page + 1] else CommandMapping.getCommands().size
            if (page < 0) {
                reject(player, "Usage: ::commands <lt>page<gt>")
            }
            if (page > pages.size) {
                reject(player, "That page number is too high, you don't have access to that many.")
            }

            val title = "Commands" + if (pages.size > 1) " (${page + 1}/${pages.size})" else ""
            var lineId = setupScrollInterface(player, title)
            for (i in pages[page] until end) {
                val command = CommandMapping.getCommands()[i]
                lineId = displayCommandInScroll(player, command, player.rights.ordinal, lineId)
                if (lineId > 306) {
                    player.packetDispatch.sendString("To view the next page, use ::commands ${page + 2}", Components.QUESTJOURNAL_SCROLL_275, lineId)
                    break
                }
            }
            player.interfaceManager.open(Component(Components.QUESTJOURNAL_SCROLL_275))
        }

        /*
         * Search for commands
         */
        define("commandsearch", Privilege.STANDARD, "::commandsearch <lt>search term<gt> [--chat]", "Searches for commands containing the given term.") { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::commandsearch <search term> [--chat]")
                return@define
            }
            val rawArguments = args.copyOfRange(1, args.size)
            val chatMode = rawArguments.any { it.equals("--chat", ignoreCase = true) }
            val searchRaw = rawArguments.filterNot { it.equals("--chat", ignoreCase = true) }
            if (searchRaw.isEmpty()) {
                reject(player, "Usage: ::commandsearch <search term> [--chat]")
                return@define
            }
            val search = searchRaw.joinToString(" ").lowercase()
            if (search.length < 2) {
                reject(player, "Search term must be at least 2 characters long")
                return@define
            }
            val playerRights = player.rights.ordinal
            val allMatchingCommands = CommandMapping.getCommands()
                .filter { command ->
                    command.name.lowercase().contains(search) ||
                    command.usage.lowercase().contains(search) ||
                    command.description.lowercase().contains(search)
                }
            if (allMatchingCommands.isEmpty()) {
                notify(player, "No commands found matching '$search'")
                return@define
            }
            val accessibleCommands = allMatchingCommands
                .filter { it.privilege.ordinal <= playerRights }
                .sortedBy { it.name }
            val inaccessibleCount = allMatchingCommands.count { it.privilege.ordinal > playerRights }
            if (chatMode) {
                for (command in accessibleCommands) {
                    val cmdargs = if (command.usage.isNotEmpty()) {
                        val parts = command.usage.split(" ", limit = 2)
                        if (parts.size > 1) parts[1] else ""
                    } else {
                        ""
                    }
                    val formattedMessage = if (cmdargs.isNotEmpty()) {
                        "CMD: ${command.name} ARGS: $cmdargs DESC: ${command.description}"
                    } else {
                        "CMD: ${command.name} DESC: ${command.description}"
                    }
                    val chunks = chunkText(formattedMessage, 70)
                    chunks.forEach { notify(player, it) }
                }
                if (accessibleCommands.isEmpty()) {
                    notify(player, "Found $inaccessibleCount command(s) matching '$search' but you don't have permission to use any of them")
                } else {
                    val summary = "Found ${accessibleCommands.size} accessible command(s) for '$search'"
                    if (inaccessibleCount > 0) {
                        notify(player, summary)
                        notify(player, "($inaccessibleCount additional command(s) require higher privileges)")
                    } else {
                        notify(player, summary)
                    }
                }
                return@define
            }
            var lineId = setupScrollInterface(player, "Command Search: '$search'")
            if (accessibleCommands.isEmpty()) {
                player.packetDispatch.sendString("No accessible commands found.", Components.QUESTJOURNAL_SCROLL_275, lineId++)
            }
            for (command in accessibleCommands) {
                lineId = displayCommandInScroll(player, command, playerRights, lineId)
                if (lineId > 306) {
                    player.packetDispatch.sendString(
                        "Results truncated. Use ::commandsearch $search --chat",
                        Components.QUESTJOURNAL_SCROLL_275,
                        lineId
                    )
                    break
                }
            }
            if (inaccessibleCount > 0 && lineId <= 306) {
                player.packetDispatch.sendString(
                    "$inaccessibleCount more command(s) need higher privileges.",
                    Components.QUESTJOURNAL_SCROLL_275,
                    lineId
                )
            }
            player.interfaceManager.open(Component(Components.QUESTJOURNAL_SCROLL_275))
        }

        /**
         * Reply to PMs (also enables tab-to-reply)
         */
        define("reply", Privilege.STANDARD, "::reply", "Opens a reply prompt to your last DM. Same as pressing tab.") { player, _ ->
            if(player.interfaceManager.isOpened){
                reject(player, "<col=e74c3c>Please finish what you're doing first.")
            }
            if (player.attributes.containsKey("replyTo")) {
                player.setAttribute("keepDialogueAlive", true)
                val replyTo = player.getAttribute("replyTo", "").replace("_".toRegex(), " ")
                sendInputDialogue(player, InputType.MESSAGE ,StringUtils.formatDisplayName(replyTo)) { value ->
                    CommunicationInfo.sendMessage(player, replyTo.toLowerCase(), value as String)
                    player.removeAttribute("keepDialogueAlive")
                }
            } else {
                reject(player, "<col=3498db>You have not received any recent messages to which you can reply.")
            }
        }

        /**
         * Enables client to safety close the currently opened interface or dialogue (esc-to-close plugin)
         */
        define("xface", Privilege.STANDARD, "::xface", "Closes the currently opened interface/dialogue.") { player, _ ->
            player.interfaceManager.close()
            player.dialogueInterpreter.close()
        }

        define("completediaries", Privilege.ADMIN, "::completediaries", "Completes all diaries.") { player, _ ->
            player.achievementDiaryManager.diarys.forEach {
                for(level in it.taskCompleted.indices){
                    for(task in it.taskCompleted[level].indices){
                        it.finishTask(player,level,task)
                    }
                }
            }
        }

        /**
         * Permadeaths a player, resetting their save
         */
        define("permadeath", Privilege.ADMIN, "::permadeath [player]", "Permadeaths [player] (self if omitted), completely wiping their save.") { player, args ->
            var target = player
            if (args.size > 1) {
                val n = args.slice(1 until args.size).joinToString("_")
                val foundtarget = Repository.getPlayerByName(n)
                if (foundtarget == null) {
                    reject(player, "Invalid player \"${n}\" or player not online")
                }
                target = foundtarget!!
            }
            permadeath(target)
        }

        define("log", Privilege.ADMIN, "::log", "Adds your current coordinates to the location log buffer.") { player, _ ->
            var log: ArrayList<String>? = player.getAttribute("loc-log")
            log = log ?: ArrayList<String>()
            val locString = "{${player.location.x},${player.location.y},${player.location.z},1,0}"
            log.add(locString)
            player.setAttribute("loc-log",log)
        }

        define("logdone", Privilege.ADMIN, "::logdone", "Copies the queued location log to your clipboard and clears it.") { player, _ ->
            val log: ArrayList<String>? = player.getAttribute("loc-log")
            log ?: return@define

            val sb = StringBuilder()
            var first = true
            for(entry in log){
                if(!first) sb.append("-")
                sb.append(entry)
                first = false
            }

            val stringSelection = StringSelection(sb.toString())
            val clpbrd = Toolkit.getDefaultToolkit().systemClipboard
            clpbrd.setContents(stringSelection, null)

            log.clear()
            player.setAttribute("loc-log",log)
        }

        define("rolltrawlerloot", Privilege.ADMIN, "::rolltrawlerloot <lt>ROLL COUNT<gt>", "Rolls some trawler loot.") { player, args ->
            val rolls = if(args.size < 2){
                100
            } else {
                args[1].toString().toInt()
            }
            TrawlerLoot.addLootAndMessage(player, player.skills.getLevel(Skills.FISHING), rolls, false)
        }

        define("fillbank", Privilege.ADMIN, "::fillbank", "Fills your bank with sequential item IDs.") { player, _ ->
            for(i in 0 until ServerConstants.BANK_SIZE){
                player.bank.add(Item(i))
            }
        }

        define("emptybank", Privilege.ADMIN, "::emptybank", "Clears your bank contents.") { player, _ ->
            player.bank.clear()
            player.bank.update()
        }

        define("setconfig", Privilege.ADMIN, "::setconfig <lt>config-id<gt> <lt>value<gt>", "DEPRECATED: use ::setvarp or ::setvarbit. Sets the raw varp <lt>config-id<gt> to <lt>value<gt>.") { player, args ->
            if(args.size < 3){
                reject(player,"Syntax: ::setconfig configID value")
            }
            val configID = args[1].toString().toInt()
            val configValue = args[2].toString().toInt()
            setVarp(player, configID, configValue)
        }

        define("getobjectvarp", Privilege.ADMIN, "::getobjectvarp <lt>object-id<gt>", "Looks up which varp controls the state of <lt>object-id<gt>.") { player, args ->
            if(args.size < 2){
                reject(player,"Syntax: ::getobjectvarp objectid")
            }
            val objectID = args[1].toInt()
            notify(player, "${VarbitDefinition.forObjectID(SceneryDefinition.forId(objectID).varbitID).varpId}")
        }

        define("define_varbit", Privilege.ADMIN, "::define_varbit <varbit-id>", "Prints detailed information about <varbit-id>.") { player, args ->
            if(args.size < 2) {
                reject(player, "Syntax: ::define_varbit varbitId")
            }
            val varbitID = args[1].toInt()
            notify(player, "${varbitID}: ${VarbitDefinition.forId(varbitID)}")
        }


        define("setvarbit", Privilege.ADMIN, "::setvarbit <lt>varbit-id<gt> <lt>value<gt> [player]", "Sets <lt>varbit-id<gt> to <lt>value<gt> for [player] (self if omitted).") { player, args ->
            if (args.size < 3) {
                reject(player,"Usage: ::setvarbit <varbit-id> <value> [player]")
            }
            val index = args[1].toIntOrNull()
            val value = args[2].toIntOrNull()
            if (index == null || value == null) {
                reject(player,"Usage ::setvarbit <varbit-id> <value> [player]")
            }
            val target = getPlayerFromArgs(player, args, 3) ?: return@define
            setVarbit(target, index!!, value!!)
        }

        define("setvarbits", Privilege.ADMIN, "::setvarbits <lt>FROM VARBIT ID<gt> <lt>TO VARBIT ID<gt> <lt>VALUE<gt> [player]", "Sets varbits in a range to <lt>VALUE<gt> for [player] (self if omitted).") { player, args ->
            if (args.size < 4) {
                reject(player,"Usage: ::setvarbits <fromvarbit> <tovarbit> <value> [player]")
            }
            val fromIndex = args[1].toIntOrNull()!!
            val toIndex = args[2].toIntOrNull()!!
            val value = args[3].toIntOrNull()!!
            val target = getPlayerFromArgs(player, args, 4) ?: return@define
            for (index in fromIndex..toIndex) {
                setVarbit(target, index, value)
            }
        }

        define("getvarbit", Privilege.ADMIN, "::getvarbit <lt>VARBIT ID<gt> [player]", "Prints the current value of <lt>VARBIT ID<gt> for [player] (self if omitted).") { player, args ->
            if (args.size < 2) {
                reject(player, "Usage: ::getvarbit <id> [player]")
            }
            val index = args[1].toIntOrNull() ?: return@define
            val target = getPlayerFromArgs(player, args, 2) ?: return@define
            notify(player, "Varbit $index: Currently ${getVarbit(target, index)}")
        }

        define("setvarp", Privilege.ADMIN, "::setvarp <lt>VARP ID<gt> <lt>BIT OFFSET<gt> <lt>VALUE<gt> [player]", "Sets the value starting at the BIT OFFSET of the varp for player [player] (self if omitted).") { player, args ->
            if (args.size < 4) {
                reject(player,"Usage: ::setvarp index offset value [player]")
            }
            val index = args[1].toIntOrNull()
            val offset = args[2].toIntOrNull()
            val value = args[3].toIntOrNull()
            val target = getPlayerFromArgs(player, args, 4) ?: return@define
            if (index == null || offset == null || value == null){
                reject(player,"Usage ::setvarp index offset value [player]")
            }
            setVarp(target, index!!, value!! shl offset!!)
        }

        define("setvarc", Privilege.ADMIN, "::setvarc <lt>VARC ID<gt> <lt>VALUE<gt> [player]", "Sets the specified varc to the specified value for player [player] (self if omitted).") { player, args ->
            if(args.size < 3){
                reject(player,"Usage: ::setvarc index value [player]")
            }
            val index = args[1].toShortOrNull()
            val value = args[2].toIntOrNull()
            val target = getPlayerFromArgs(player, args, 3) ?: return@define
            if (index == null || value == null) {
                reject(player,"Usage ::setvarc index value [player]")
            }
            target.packetDispatch.sendVarcUpdate(index!!, value!!)
        }

        define("grow", Privilege.ADMIN, "::grow", "Grows all planted crops by 1 stage. Also grows back stumps.") { player, _ ->
            val crops = getOrStartTimer<CropGrowth>(player)
            for (patch in crops.getPatches()) {
                patch.nextGrowth = System.currentTimeMillis() - 1
            }
            crops.run (player)
            val stumps = getOrStartTimer<StumpGrowth>(player)
            for (stump in stumps.stumps) {
                stump.ttl = System.currentTimeMillis() + 1
            }
        }

        define("finishbins", Privilege.ADMIN, "", "Finishes any in-progress compost bins.") { player, _ ->
            val bins = getOrStartTimer<Compost>(player).getBins()
            for (bin in bins) {
                if (!bin.isFinished && bin.isClosed) bin.finish()
            }
        }

        define("resetbins", Privilege.ADMIN, "", "Resets the player's compost bins to their initial states.") { player, _ ->
            val bins = getOrStartTimer<Compost>(player).getBins()
            for (bin in bins) bin.reset()
        }

        define("diseasecrops", Privilege.ADMIN, "", "Disease all crops") { player, _ ->
            val state = getOrStartTimer<CropGrowth>(player)
            for (patch in state.getPatches()){
                patch.diseaseMod = -128
                patch.nextGrowth = System.currentTimeMillis() + 1
            }
            state.run(player)
        }

        define("addcredits", Privilege.ADMIN, "::addcredits", "Adds 100 ::shop credits to your account.") { player, _ ->
            player.details.credits += 100
        }

        define("getnpcparent", Privilege.ADMIN,"::getnpcparent <lt>npc-id<gt>",  "Finds the parent NPC whose child list includes <lt>npc-id<gt>.") { player, args ->
            if(args.size < 2){
                reject(player,"Usage: ::getnpcparent npcid")
            }

            val npcid = args[1].toIntOrNull() ?: reject(player,"Invalid NPC ID.")

            GlobalScope.launch {
                for(def in NPCDefinition.getDefinitions().values){
                    def ?: continue
                    def.childNPCIds ?: continue
                    for(id in def.childNPCIds){
                        if(id == npcid){
                            notify(player,"Parent NPC: ${def.id}")
                            return@launch
                        }
                    }
                }
                notify(player,"No parent NPC found.")
            }
        }
        define("infinitespecial", Privilege.ADMIN, "::infinitespecial <lt>true|false<gt>", "Toggles infinite special attack energy for your player (special-attack flag).") { player, args ->
            val enabled = resolveBooleanToggle(player, args, INFINITE_SPECIAL_ATTRIBUTE)
            if (enabled == null) {
                reject(player, "Usage: ::infinitespecial [true|false]")
                return@define
            }
            setBooleanAttribute(player, INFINITE_SPECIAL_ATTRIBUTE, enabled, "Infinite special attack")
        }
        define("infinitespecialmove", Privilege.ADMIN, "::infinitespecialmove <lt>true|false<gt>", "Toggles infinite Summoning familiar special move points for your player.") { player, args ->
            val enabled = resolveBooleanToggle(player, args, Familiar.INFINITE_SPECIAL_MOVE_ATTRIBUTE)
            if (enabled == null) {
                reject(player, "Usage: ::infinitespecialmove [true|false]")
                return@define
            }
            setBooleanAttribute(player, Familiar.INFINITE_SPECIAL_MOVE_ATTRIBUTE, enabled, "Infinite familiar special move energy")
        }
        define("allowaggro", Privilege.ADMIN, "::allowaggro <gt>true|false<lt>", "Toggles NPCs aggroing on you as an admin.") { player, args ->
            val enabled = resolveBooleanToggle(player, args, ALLOW_ADMIN_AGGRESSION_ATTRIBUTE)
            if (enabled == null) {
                reject(player, "Usage: ::allowaggro [true|false]")
                return@define
            }
            setBooleanAttribute(player, ALLOW_ADMIN_AGGRESSION_ATTRIBUTE, enabled, "Admin NPC aggression")
        }

        define("rules", Privilege.STANDARD, "::rules", "Shows the rules.") { player, _ ->
            RulesAndInfo.setBaseRulesAndInfo(player)
            player.packetDispatch.sendInterfaceConfig(384, 17, true)
            openInterface(player, 384)
        }

        define("confirmrules", Privilege.STANDARD, "::confirmrules", "Confirms the rules.") { player, args ->
            if (getAttribute(player, CONFIRMED_RULES_ATTRIBUTE, false)) {
                reject(player, "You have already confirmed the rules.")
            }
            if (args.size < 2) {
                reject(player, "Usage: ::confirmrules PIN")
            }
            val pin = args[1].toIntOrNull() ?: (-1).also { reject(player, "Please enter a valid number.") }
            if (pin == getAttribute(player, "rules:pin", -1)) {
                setAttribute(player, CONFIRMED_RULES_ATTRIBUTE, true)
                closeInterface(player)
                sendDialogue(player, "Thank you!")
                unlock(player)
                removeAttribute(player, "rules:pin")
                if (ServerConstants.NEW_PLAYER_ANNOUNCEMENT) {
                    sendNews("A new player has joined. Welcome ${player.username}!")
                }
            } else {
                sendDialogue(player, "Wrong PIN. Try again.")
            }
        }

        define("setplayerstrong", Privilege.ADMIN, "setplayerstrong <lt>0-4<gt>", "Set the player progress through the Stronghold of Player Safety test.") { player, args ->
            /*
             * 0 = Not started
             * 1 = Received test
             * 2 = Completed test, needs to be marked
             * 3 = Test marked
             * 4 = Dungeon cleared
             */
            if(args.size < 2){
                notify(player, "Player Stronghold progression currently: ${player.savedData.globalData.testStage}")
                return@define
            }
            val stage = args[1].toIntOrNull() ?: (-1).also { reject(player, "Please enter a valid number") }
            if (stage in 0 .. 4){
                player.savedData.globalData.testStage = stage
                notify(player, "Setting test stage to $stage")
                if (stage in 0..2){
                    setVarp(player, 1203, 0, true)
                    notify(player, "The poster passage is now hidden")
                }
                else{
                    setVarp(player, 1203, 1 shl 29, true)
                    notify(player, "The poster passage is now usable")
                }
                if (stage == 4){
                    setVarbit(player, 4499, 1,true)
                    notify(player, "The loot has been taken already")
                }
                else {
                    setVarbit(player, 4499, 0, true)
                    notify(player, "The loot can be reacquired")
                }
            }
            else{
                reject(player, "Only stages 0-4 are valid")
            }
        }

        define("setplaqueread", Privilege.ADMIN, "setplaqueread <lt>true/false<gt>", "Set the plaques in the player safety stronghold to read or not read.") { player, args ->
            if (args.size == 1) {
                notify(
                    player,
                    "Currently the plaques ${if (player.savedData.globalData.hasReadPlaques()) "have" else "have not"} been read"
                )
                return@define
            }
            when(args[1]) {
                "true" -> setPlaqueReadStatus(player, true)
                "false" -> setPlaqueReadStatus(player, false)
                else -> reject(player, "Only true or false can be used")

            }
            notify(player, "Setting plaques read to: ${args[1]}")

        }
        define("brewkit", Privilege.ADMIN, "brewkit <lt>0-10<gt>",
            "Give yourself everything you need to brew ales.") { player, args ->
            if (args.size == 1) {
                sendMessage(player, "Kit numbers: 0 - Dwarven Stout, 1 - Asgarnian Ale, 2 - Greenman's Ale,")
                sendMessage(player, "Kit numbers: 3 - Wizard's Mind Bomb, 4 - Dragon Bitter, 5 - Moonlight Mead,")
                sendMessage(player, "Kit numbers: 6 - Axeman's Folly, 7 - Chef's Delight, 8 - Slayer's Respite,")
                sendMessage(player, "Kit numbers: 9 - Cider, 10 - Kelda Stout")
                return@define
            }
            val item =
                when (args[1].toInt()) {
                    0 -> Items.HAMMERSTONE_HOPS_5994
                    1 -> Items.ASGARNIAN_HOPS_5996
                    2 -> Items.CLEAN_HARRALANDER_255
                    3 -> Items.YANILLIAN_HOPS_5998
                    4 -> Items.KRANDORIAN_HOPS_6000
                    5 -> Items.MUSHROOM_6004
                    6 -> Items.OAK_ROOTS_6043
                    7 -> Items.CHOCOLATE_DUST_1975
                    8 -> Items.WILDBLOOD_HOPS_6002
                    9 -> Items.APPLE_MUSH_5992
                    10 -> Items.KELDA_HOPS_6113
                    else -> {
                        reject(player, "Invalid brew kit specified.")
                        return@define
                    }
                }
            addItemOrDrop(player, Items.BUCKET_OF_WATER_1929, if(args[1].toInt() == 9) 0 else 2)
            addItemOrDrop(player, Items.BARLEY_MALT_6008, if(args[1].toInt() == 9) 0 else 2)
            addItemOrDrop(player, item, if(args[1].toInt() == 6 || args[1].toInt() == 10) 1 else 4)
            addItemOrDrop(player, Items.ALE_YEAST_5767)
            return@define
        }

        define("brew", Privilege.ADMIN, "brew <lt>mode<gt>", "0: force natural step, 1: force good step without maturity, 2: force good step with maturity, 3: force bad step") { player, args ->
            var forceStep = false
            var forceGood = false
            var forceMature = false
            var forceBad = false
            if (args.size == 1){
                forceStep = true
            }
            if (args.size != 1){
               when(args[1].toIntOrNull()){
                   0 -> forceStep = true
                   1 -> forceGood = true
                   2 -> forceMature = true
                   3 -> forceBad = true
                   else -> reject(player, "${args[1]} is not a valid option.")
               }
            }

            val vats = getOrStartTimer<BrewGrowth>(player).getVats()
            for (vat in vats){
                vat.brew(forceStep, forceGood, forceMature, forceBad)
            }
        }
    }

    fun setupScrollInterface(player: Player, title: String): Int {
        player.interfaceManager.close()
        for (i in 0..310) {
            player.packetDispatch.sendString("", Components.QUESTJOURNAL_SCROLL_275, i)
        }
        player.packetDispatch.sendString(title, Components.QUESTJOURNAL_SCROLL_275, 2)
        return 11
    }

    fun displayCommandInScroll(player: Player, command: Command, playerRights: Int, lineId: Int): Int {
        val privilegeLevel = command.privilege.ordinal
        if (privilegeLevel > playerRights) return lineId
        val titleIcon = privilegeLevel - 1
        var title = command.name
        if (privilegeLevel > 0) {
            title = "(<img=$titleIcon>) $title"
        }
        var currentLineId = lineId
        player.packetDispatch.sendString(title, Components.QUESTJOURNAL_SCROLL_275, currentLineId++)
        if (command.usage.isNotEmpty()) {
            val usageText = "Usage: ${command.usage}"
            val usageChunks = chunkText(usageText, 70)
            for (chunk in usageChunks) {
                player.packetDispatch.sendString(chunk, Components.QUESTJOURNAL_SCROLL_275, currentLineId++)
            }
        }
        if (command.description.isNotEmpty()) {
            val descChunks = chunkText(command.description, 70)
            for (chunk in descChunks) {
                player.packetDispatch.sendString(chunk, Components.QUESTJOURNAL_SCROLL_275, currentLineId++)
            }
        }
        player.packetDispatch.sendString("<str>-------------------------------</str>", Components.QUESTJOURNAL_SCROLL_275, currentLineId++)
        return currentLineId
    }

    fun chunkText(text: String, maxLength: Int = 70): List<String> { // TODO: why does this exist? splitLines does this already
        if (text.length <= maxLength) return listOf(text)
        val chunks = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxLength) {
            var breakPoint = maxLength
            for (i in maxLength downTo 1) {
                if (remaining[i - 1] == ' ') {
                    breakPoint = i
                    break
                }
            }
            chunks.add(remaining.take(breakPoint).trim())
            remaining = remaining.substring(breakPoint).trim()
        }
        if (remaining.isNotEmpty()) {
            chunks.add(remaining)
        }
        return chunks
    }

    fun setPlaqueReadStatus(player: Player, status: Boolean){
        // For some reason the loop has to be this way to have read write access
        for (i in 0 until player.savedData.globalData.readPlaques.size){
            player.savedData.globalData.readPlaques[i] = status
        }

    }

    fun showGeBotsearch(player: Player, searchTerm: String)
    {
        val offerAmounts = HashMap<Int,Int>()
        val offerPrice = HashMap<Int,Int>()

        val offers = GrandExchange.getBotOffers().filter { getItemName(it.itemID).contains(searchTerm, true) || getItemName(it.itemID).equals(searchTerm, true) }

        for(offer in offers)
        {
            offerAmounts[offer.itemID] = offer.amount
            offerPrice[offer.itemID] = offer.offeredValue
        }

        val entries    = offerAmounts.entries.sortedBy({ e -> getItemName(e.key) })
        val leftLines  = ArrayList<String>(entries.size)
        val rightLines = ArrayList<String>(entries.size)
        for (entry in entries) {
            leftLines.add("${getItemName(entry.key)} (<col=357f44>x${entry.value}</col>)")
            rightLines.add("Price: <col=3a3414>${offerPrice[entry.key]}</col>gp")
        }
        showGeBook(player, "Bot Stock - \"$searchTerm\"", leftLines, rightLines)
    }

    fun showGeBots(player: Player)
    {
        val offerAmounts = HashMap<Int,Int>()
        val offerPrice = HashMap<Int,Int>()

        val offers = GrandExchange.getBotOffers()

        for(offer in offers)
        {
            offerAmounts[offer.itemID] = offer.amount
            offerPrice[offer.itemID] = offer.offeredValue
        }

        val entries    = offerAmounts.entries.sortedBy({ e -> getItemName(e.key) })
        val leftLines  = ArrayList<String>(entries.size)
        val rightLines = ArrayList<String>(entries.size)
        for (entry in entries) {
            leftLines.add("${getItemName(entry.key)} (<col=357f44>x${entry.value}</col>)")
            rightLines.add("Price: <col=3a3414>${offerPrice[entry.key]}</col>gp")
        }
        showGeBook(player, "Bot Stock", leftLines, rightLines)
    }

    fun showGeSell(player: Player){
        val offerAmounts = HashMap<Int,Int>()
        val lowestPrice = HashMap<Int,Int>()

        val offers = GrandExchange.getValidOffers()

        for(offer in offers)
        {
            if(!offer.sell) continue
            var amount = offerAmounts[offer.itemID] ?: 0
            amount += offer.amountLeft

            var price = lowestPrice[offer.itemID] ?: Integer.MAX_VALUE
            if(offer.offeredValue < price) price = offer.offeredValue

            offerAmounts[offer.itemID] = amount
            lowestPrice[offer.itemID] = price
        }

        val entries    = offerAmounts.entries.sortedBy({ e -> getItemName(e.key) })
        val leftLines  = ArrayList<String>(entries.size)
        val rightLines = ArrayList<String>(entries.size)
        for (entry in entries) {
            leftLines.add("${getItemName(entry.key)} (<col=357f44>x${entry.value}</col>)")
            rightLines.add("Price: <col=3a3414>${lowestPrice[entry.key]}</col>gp")
        }
        showGeBook(player, "Active Sell Offers", leftLines, rightLines)
    }

    fun showGeBuy(player: Player){
        val offerAmounts = HashMap<Int,Int>()
        val highestPrice = HashMap<Int,Int>()

        val offers = GrandExchange.getValidOffers()

        for(offer in offers)
        {
            if(offer.sell) continue
            var amount = offerAmounts[offer.itemID] ?: 0
            amount += offer.amountLeft

            var price = highestPrice[offer.itemID] ?: 0
            if(offer.offeredValue > price) price = offer.offeredValue

            offerAmounts[offer.itemID] = amount
            highestPrice[offer.itemID] = price
        }

        val entries    = offerAmounts.entries.sortedBy({ e -> getItemName(e.key) })
        val leftLines  = ArrayList<String>(entries.size)
        val rightLines = ArrayList<String>(entries.size)
        for (entry in entries) {
            leftLines.add("${getItemName(entry.key)} (<col=357f44>x${entry.value}</col>)")
            rightLines.add("Highest: <col=3a3414>${highestPrice[entry.key]}</col>gp")
        }
        showGeBook(player, "Active Buy Offers", leftLines, rightLines)
    }

    fun showOffers(player: Player, searchTerm: String){
        val offers = GrandExchange.getValidOffers().filter { getItemName(it.itemID).contains(searchTerm, true) || getItemName(it.itemID).equals(searchTerm, true) }
        if (offers.isEmpty()) {
            sendMessage(player, "No results.")
            return
        }

        val buyingAmount  = HashMap<Int, Int>()
        val buyingHighest = HashMap<Int, Int>()
        val sellingAmount = HashMap<Int,Int>()
        val sellingLowest = HashMap<Int,Int>()
        for(offer in offers)
        {
            if(offer.sell)
            {
                var price = sellingLowest[offer.itemID] ?: Int.MAX_VALUE
                if(offer.offeredValue < price) price = offer.offeredValue

                var amount = sellingAmount[offer.itemID] ?: 0
                amount += offer.amountLeft

                sellingAmount[offer.itemID] = amount
                sellingLowest[offer.itemID] = price
            }
            else
            {
                var price = buyingHighest[offer.itemID] ?: 0
                if(offer.offeredValue > price) price = offer.offeredValue

                var amount = buyingAmount[offer.itemID] ?: 0
                amount += offer.amountLeft

                buyingAmount[offer.itemID] = amount
                buyingHighest[offer.itemID] = price
            }
        }

        val numLines   = offers.size + 1
        val leftLines  = ArrayList<String>(numLines)
        val rightLines = ArrayList<String>(numLines)
        for (i in 0..numLines) {
            if (i < buyingAmount.keys.size) {
                val offer = buyingAmount.entries.elementAtOrNull(i) ?: continue
                leftLines.add("[BUYING] ${getItemName(offer.key)} (<col=357f44>x${offer.value}</col>)")
                rightLines.add("Highest: <col=3a3414>${buyingHighest[offer.key]}</col>gp")
            } else if (i == buyingAmount.keys.size) {
                leftLines.add("")
                rightLines.add("")
            } else {
                val offer = sellingAmount.entries.elementAtOrNull(i - buyingAmount.keys.size - 1) ?: continue
                leftLines.add("[SELLING] ${getItemName(offer.key)} (<col=357f44>x${offer.value}</col>)")
                rightLines.add("Lowest: <col=3a3414>${sellingLowest[offer.key]}</col>gp")
            }
        }
        showGeBook(player, "Results for \"$searchTerm\"", leftLines, rightLines)
    }

    private fun showGeInputDialogue(player: Player, args: Array<String>, op: (Player, String) -> (Unit)) {
        if (args.size > 2) {
            val target = args.copyOfRange(2, args.size).joinToString(" ").lowercase()
            op(player, target)
        } else {
            sendInputDialogue(player, InputType.STRING_LONG, "Enter search term:",) { value ->
                op(player, value as String)
            }
        }
    }

    private fun showGeBook(player: Player, title: String, leftLines: ArrayList<String>, rightLines: ArrayList<String>) {
        if (leftLines.size == 0) {
            sendMessage(player, "No results.")
            return
        }
        val lineIds  = BookInterface.FANCY_BOOK_26_LINE_IDS
        val contents = ArrayList<PageSet>()
        val leftChunks  = leftLines.chunked(15)
        val rightChunks = rightLines.chunked(15)
        for (i in leftChunks.indices) {
            val size = leftChunks[i].size
            val leftPageLines  = ArrayList<BookLine>(size)
            val rightPageLines = ArrayList<BookLine>(size)
            for (j in leftChunks[i].indices) {
                leftPageLines.add(BookLine(leftChunks[i][j], lineIds[j+3])) //+3 to skip title and buttons
                rightPageLines.add(BookLine(rightChunks[i][j], lineIds[j+3+15])) //+15 because right pages have different ids
            }
            val leftPage  = Page(*leftPageLines.toTypedArray())
            val rightPage = Page(*rightPageLines.toTypedArray())
            contents.add(PageSet(leftPage, rightPage))
        }

        closeInterface(player)
        fun display(player: Player, pageNum: Int, buttonID: Int): Boolean {
            BookInterface.pageSetup(player, BookInterface.FANCY_BOOK_26, title, contents.toTypedArray())
            return true
        }
        BookInterface.openBook(player, BookInterface.FANCY_BOOK_26, ::display)
    }
}
