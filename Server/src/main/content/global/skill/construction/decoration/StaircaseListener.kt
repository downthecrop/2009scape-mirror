package content.global.skill.construction.decoration

import content.global.skill.construction.*
import content.global.skill.construction.BuildingUtils.getAvailableRotations
import content.global.skill.construction.BuildingUtils.hasRug
import content.global.skill.construction.BuildingUtils.isCompatible
import content.global.skill.construction.BuildingUtils.isDownOnly
import content.global.skill.construction.BuildingUtils.openBuildInterface
import content.global.skill.construction.BuildingUtils.updateHeadAndTailEnds
import core.api.*
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.global.action.ClimbActionHandler
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Layer
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.RegionChunk.Companion.getRotatedPosition
import core.game.world.map.RegionManager.getObject
import core.game.world.map.Rotation
import org.rs09.consts.Items
import org.rs09.consts.Scenery as Sceneries

class StaircaseListener: InteractionListener {
    val straightStairsUp   = listOf(Decoration.OAK_STAIRCASE, Decoration.TEAK_STAIRCASE, Decoration.MARBLE_STAIRCASE)
    val straightStairsDown = listOf(Decoration.OAK_STAIRS_DOWN, Decoration.TEAK_STAIRS_DOWN, Decoration.MARBLE_STAIRS_DOWN)
    val dungeonEntrance    = listOf(Decoration.DUNGEON_ENTRANCE)
    val spiralStairsUp     = listOf(Decoration.SPIRAL_STAIRCASE, Decoration.MARBLE_SPIRAL)
    val spiralStairsDown   = listOf(Decoration.SPIRAL_STAIRS_DOWN, Decoration.MARBLE_SPIRAL_DOWN)
    val dungeonLadders     = listOf(Decoration.OAK_LADDER, Decoration.TEAK_LADDER, Decoration.MAHOGANY_LADDER)
    val openTrapdoors      = intArrayOf(Sceneries.OPEN_OAK_TRAPDOOR_13678, Sceneries.OPEN_TEAK_TRAPDOOR_13679, Sceneries.OPEN_MAHOGANY_TRAPDOOR_13680)
    val closedTrapdoors    = listOf(Decoration.OAK_TRAPDOOR, Decoration.TEAK_TRAPDOOR, Decoration.MAHOGANY_TRAPDOOR)
        .flatMap { it.objectIds.toList() }.toIntArray()
    val allStairTypes      = (straightStairsUp + straightStairsDown + spiralStairsUp + spiralStairsDown + dungeonEntrance + dungeonLadders)
        .flatMap { it.objectIds.toList() }.toIntArray() + openTrapdoors

    override fun defineListeners() {
        on(allStairTypes, IntType.SCENERY, "climb") { player, node ->
            if (node.id in dungeonLadders.flatMap { it.objectIds.toList() }.toIntArray()) {
                val climbDialog = climb(player, 1, node.asScenery()) ?: return@on true
                DialogueLabeller.open(player, climbDialog, null)
                return@on true
            }
            if (node.id in openTrapdoors) {
                if (player.location.z == 1) {
                    sendMessage(player, "This doesn't appear to lead anywhere.")
                    return@on true
                }
                val climbDialog = climb(player, -1, node.asScenery()) ?: return@on true
                DialogueLabeller.open(player, climbDialog, null)
                return@on true
            }
            val up        = node.id in (straightStairsUp + spiralStairsUp).flatMap { it.objectIds.toList() }.toIntArray()
            val down      = node.id in (straightStairsDown + spiralStairsDown + spiralStairsUp).flatMap { it.objectIds.toList() }.toIntArray()
            val house     = getAttribute<HouseManager?>(player, HouseManager.POH_ENTRY, null) ?: return@on true
            val canGoUp   = up && player.location.z != 1
            val canGoDown = down && player.location.region !== house.dungeonRegion
            DialogueLabeller.open(player, ClimbStairsDialog(node.asScenery(), canGoUp, canGoDown), null)
            return@on true
        }
        on(allStairTypes + closedTrapdoors, IntType.SCENERY, "remove-room") { player, node ->
            openRemoveRoomDialog(player, node.asScenery())
            return@on true
        }
        on(allStairTypes, IntType.SCENERY, "climb-up") { player, node ->
            val climbDialog = climb(player, 1, node.asScenery()) ?: return@on true
            DialogueLabeller.open(player, climbDialog, null)
            return@on true
        }
        on(allStairTypes, IntType.SCENERY, "climb-down", "enter", "go-down") { player, node ->
            val climbDialog = climb(player, -1, node.asScenery()) ?: return@on true
            DialogueLabeller.open(player, climbDialog, null)
            return@on true
        }
        on(openTrapdoors, IntType.SCENERY, "close") { _, node ->
            val obj = node.asScenery()
            replaceScenery(obj, obj.id - 3, -1)
            return@on true
        }
        on(closedTrapdoors, IntType.SCENERY, "open") { _, node ->
            val obj = node.asScenery()
            replaceScenery(obj, obj.id + 3, 200)
            return@on true
        }
    }

    internal class BuildFloorDialog(val house: HouseManager, val currentRoom: Room, val targetZ: Int, val roomX: Int, val roomY: Int): DialogueLabeller() {
        override fun addConversation() {
            exec { player, _ ->
                when {
                    currentRoom.properties == RoomProperties.OUBLIETTE   -> loadLabel(player, "throne")
                    currentRoom.properties == RoomProperties.THRONE_ROOM -> loadLabel(player, "oubliette")
                    targetZ == 2 -> loadLabel(player, "dungeon")
                    else -> loadLabel(player, "top")
                }
            }
            label("throne")
                line("These stairs don't seem to lead anywhere. Do you", "want to build a throne room upstairs?")
                options(
                    DialogueOption("b_throne", "Yes", skipPlayer = true),
                    DialogueOption("nowhere", "No", skipPlayer = true)
                )
            label("oubliette")
            line("These stairs don't seem to lead anywhere. Do you", "want to build an oubliette?")
                options(
                    DialogueOption("b_oubliette", "Yes", skipPlayer = true),
                    DialogueOption("nowhere", "No", skipPlayer = true)
                )
            label("dungeon")
                line("These stairs don't seem to lead anywhere. Do you", "want to build a dungeon room?")
            options(
                DialogueOption("b_skill", "Skill hall", skipPlayer = true),
                DialogueOption("b_quest", "Quest hall", skipPlayer = true),
                DialogueOption("b_dstairs", "Dungeon stairs", skipPlayer = true),
                DialogueOption("nowhere", "Cancel", skipPlayer = true))
            label("top")
            line("These stairs don't seem to lead anywhere. Do you", "want to build a room at the top?")
                options(
                    DialogueOption("b_skill", "Skill hall", skipPlayer = true),
                    DialogueOption("b_quest", "Quest hall", skipPlayer = true),
                    DialogueOption("nowhere", "Cancel", skipPlayer = true)
                )
            label("b_throne")
                exec { player, _ -> fit(player, RoomProperties.THRONE_ROOM) }
            label("b_oubliette")
                exec { player, _ -> fit(player, RoomProperties.OUBLIETTE) }
            label("b_dstairs")
                exec { player, _ -> fit(player, RoomProperties.DUNGEON_STAIRS) }
            label("b_skill")
                exec { player, _ -> fit(player, if (targetZ == 2) RoomProperties.SKILL_HALL else RoomProperties.SKILL_HALL_2) }
            label("b_quest")
                exec { player, _ -> fit(player, if (targetZ == 2) RoomProperties.QUEST_HALL else RoomProperties.QUEST_HALL_2) }
            label("no fit")
                line("The room you're trying to build doesn't fit.")
                goto("nowhere")
            label("no money")
                line("You don't have enough coins to buy this room.")
                goto("nowhere")
            label("level")
                line("Your Construction level isn't high enough to build this room.")
                goto("nowhere")
            label("too many")
                line("You currently have the maximum amount of rooms available.")
                goto("nowhere")
        }

        private fun fit(player: Player, props: RoomProperties) {
            if (getStatLevel(player, Skills.CONSTRUCTION) < props.level) {
                return loadLabel(player, "level")
            }
            if (house.roomAmount >= house.getMaximumRooms(player)) {
                return loadLabel(player, "too many")
            }
            val r = Room.create(player, props)
            if (currentRoom.rotation !in getAvailableRotations(player, r.exits, targetZ, roomX, roomY)) {
                return loadLabel(player, "no fit")
            }
            if (!removeItem(player, Item(Items.COINS_995, props.cost))) {
                return loadLabel(player, "no money")
            }
            r.rotation = currentRoom.rotation
            // Prebuild the matching staircase end, except into the dungeon where it's the player's free choice
            val src = currentRoom.stairs
            val dst = r.stairs
            val copy = targetZ != 2 || props == RoomProperties.OUBLIETTE
            if (copy && src?.hotspot?.type == BuildHotspotType.STAIRCASE && dst?.hotspot?.type == BuildHotspotType.STAIRCASE && src.decorationIndex in dst.hotspot.decorations.indices) {
                dst.decorationIndex = src.decorationIndex
            }
            BuildingUtils.buildRoom(player, r, targetZ, roomX, roomY, true)
            loadLabel(player, "nowhere")
        }
    }

    internal class ClimbStairsDialog(val node: Scenery, val up: Boolean, val down: Boolean): DialogueLabeller() {
        var handoff: Any? = Unit
        override fun addConversation() {
            options(
                DialogueOption("up", "Climb Up.", skipPlayer = true) { _, _ -> up },
                DialogueOption("down", "Climb Down.", skipPlayer = true) { _, _ -> down },
                title = "What would you like to do?"
            )
            label("up")
                exec { player, _ ->
                    lock(player, 1)
                    handoff = climb(player, 1, node)
                    loadLabel(player, if (handoff == null) "nowhere" else "handoff")
                }
            label("down")
                exec { player, _ ->
                    lock(player, 1)
                    handoff = climb(player, -1, node)
                    loadLabel(player, if (handoff == null) "nowhere" else "handoff")
                }
            label("handoff")
                open(player!!, handoff ?: Unit)
        }
    }

    private fun openRemoveRoomDialog(player: Player, node: Scenery) {
        val currentZ = player.location.z
        val chunkX = player.location.chunkX
        val chunkY = player.location.chunkY
        if (!player.houseManager.isBuildingMode) {
            sendMessage(player, "You can only do this in building mode.")
            return
        }
        // If you're in the dungeon, try to remove the room at z = 0 from the house region
        if (player.location.region === player.houseManager.dungeonRegion) {
            player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), 0)
            return
        }
        // Garden dungeon entrance and oubliette trapdoors don't need a height selection
        if (node.id in dungeonEntrance.flatMap { it.objectIds.toList() }.toIntArray() + closedTrapdoors + openTrapdoors) {
            player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), 2)
            return
        }
        // Down-only ladders don't need a height selection
        if (node.id in (straightStairsDown + spiralStairsDown).flatMap { it.objectIds.toList() }.toIntArray()) {
            val roomZ = if (player.location.z == 1) 0 else 2
            player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), roomZ)
            return
        }
        // Up-only ladders don't need a height selection
        if (node.id in straightStairsUp.flatMap { it.objectIds.toList() }.toIntArray()) {
            val roomZ = 1 // dungeon was already handled earlier
            player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), roomZ)
            return
        }
        // From ground floor (z=0), stairs could lead to 1st floor (z=1) or the dungeon (z=2)
        player.dialogueInterpreter.sendOptions("Remove which room?", "Room Above", "Room Below", "Cancel")
        player.dialogueInterpreter.addAction { _: Player?, btn: Int ->
            if (btn == 2) { // Above
                player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), currentZ + 1)
            } else if (btn == 3) { // Below
                if (currentZ - 1 == -1) {
                    player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), 2)
                } else {
                    player.dialogueInterpreter.open("con:remove", null, intArrayOf(chunkX, chunkY), currentZ - 1)
                }
            }
        }
    }

    companion object {
        /** Climbs the staircase. Returns continuation dialog if any should follow, null otherwise. */
        fun climb(player: Player, zDelta: Int, obj: Scenery): DialogueLabeller? {
            val house = getAttribute<HouseManager?>(player, "poh_entry", null) ?: return null
            val dungeon = player.location.region === house.dungeonRegion
            val roomX = player.location.chunkX
            val roomY = player.location.chunkY
            val currentRoomZ = if (dungeon) 2 else player.location.z
            var targetRoomZ = player.location.z + zDelta
            if (targetRoomZ == -1) { // going into dungeon
                if (dungeon) { // already there!
                    sendMessage(player, "This doesn't seem to lead anywhere.")
                    return null
                }
                targetRoomZ = 2
            } else if (targetRoomZ == 1 && dungeon) { // going up out of the dungeon
                targetRoomZ = 0
            }
            val currentRoom = house.rooms[roomX][roomY][currentRoomZ]!!
            val targetRoom = house.rooms[roomX][roomY][targetRoomZ]
            if (targetRoom == null) {
                if (house.isBuildingMode) {
                    return BuildFloorDialog(house, currentRoom, targetRoomZ, roomX, roomY)
                }
                sendMessage(player, "This doesn't seem to lead anywhere.")
                return null
            }

            val currentHotspot = currentRoom.stairs
            val targetHotspot = targetRoom.stairs
            val connected = isConnected(currentRoom, targetRoom, currentHotspot!!, targetHotspot, currentRoomZ, targetRoomZ)
            if (!connected && house.isBuildingMode && targetHotspot != null) {
                /** Build the missing staircase. If the connecting room is of a downstairs-only type, the connecting
                 * staircase has to match, and is restored automatically. Otherwise, the player is offered the usual
                 * build dialog to build the missing staircase (that they themselves had removed manually). */
                val targetHasStairsSpot = targetHotspot.hotspot.type == BuildHotspotType.STAIRCASE && targetHotspot.decorationIndex < 0
                val targetHasRug = hasRug(targetRoom)
                if (!targetHasStairsSpot || targetHasRug || !isCompatible(currentRoom, targetRoom)) {
                    sendMessage(player, "This doesn't seem to lead anywhere.")
                    return null
                }
                if (player.location.region === house.dungeonRegion || isDownOnly(targetRoom)) {
                    lock(player, 3)
                    animate(player, currentHotspot.hotspot.buildingAnimation)
                    queueScript(player, 3, QueueStrength.SOFT) {
                        val reloaded = updateHeadAndTailEnds(player, player.location.region, obj.location, currentRoom, obj.location.chunk, currentHotspot.decorationIndex, true)
                        val updatedTargetHotspot = house.rooms[roomX][roomY][targetRoomZ]?.stairs!!
                        val dest = climbDestination(player, house, obj, updatedTargetHotspot, dungeon, zDelta, targetRoomZ)
                        if (reloaded) {
                            house.visitPlanes(player, dest) {}
                        } else {
                            player.properties.teleportLocation = dest
                        }
                        return@queueScript stopExecuting(player)
                    }
                    return null
                } else {
                    val region = if (targetRoomZ == 2) house.dungeonRegion else house.houseRegion
                    val roomZ = if (targetRoomZ == 2) 0 else targetRoomZ
                    val chunk = region!!.chunks[roomX][roomY][roomZ]
                    val hotspotId = targetHotspot.hotspot.getObjectId(house.style)
                    val destObj = chunk?.objects?.firstOrNull {
                        it.id == hotspotId && it.location.chunkOffsetX == targetHotspot.currentX && it.location.chunkOffsetY == targetHotspot.currentY
                    }
                    if (destObj != null) {
                        setAttribute(player, ConstructionInterface.ATTRIBUTE_HOTSPOT_OBJ, destObj)
                        setAttribute(player, ConstructionInterface.ATTRIBUTE_HOTSPOT, targetHotspot)
                        openBuildInterface(player, targetHotspot.hotspot)
                        return null
                    }
                }
            }
            if (connected) {
                player.properties.teleportLocation = climbDestination(player, house, obj, targetHotspot!!, dungeon, zDelta, targetRoomZ)
            } else {
                sendMessage(player, "This doesn't seem to lead anywhere.")
            }
            return null
        }

        /** Calculates the climb destination. */
        fun climbDestination(player: Player, house: HouseManager, obj: Scenery, h: Hotspot, dungeon: Boolean, z: Int, targetRoomZ: Int): Location {
            val destRegion   = if (targetRoomZ == 2) house.dungeonRegion!! else house.houseRegion!!
            val destZ        = if (targetRoomZ == 2 || dungeon) 0 else player.location.z + z
            val deco         = h.hotspot.decorations[h.decorationIndex]
            val isUpSpiral   = deco in setOf(Decoration.SPIRAL_STAIRCASE, Decoration.MARBLE_SPIRAL)
            val isDownSpiral = deco in setOf(Decoration.SPIRAL_STAIRS_DOWN, Decoration.MARBLE_SPIRAL_DOWN)
            return when {
                isUpSpiral || isDownSpiral -> {
                    val offset = if (isDownSpiral) Pair(1, 2) else Pair(2, 1)
                    val pos    = getRotatedPosition(h.chunkX + offset.first, h.chunkY + offset.second, 1, 1, Rotation.NORTH, obj.rotation)
                    val transX = player.location.chunkBase.localX + pos[0]
                    val transY = player.location.chunkBase.localY + pos[1]
                    destRegion.baseLocation.transform(transX, transY, destZ)
                }
                h.hotspot in setOf(BuildHotspot.LADDER, BuildHotspot.TRAPDOOR) -> {
                    destRegion.baseLocation.transform(player.location.localX, player.location.localY, destZ)
                }
                else -> {
                    val targetStairsLoc = destRegion.baseLocation.transform(obj.location.localX, obj.location.localY, destZ)
                    val targetStairs = getObject(targetStairsLoc, Layer.GROUND)
                    ClimbActionHandler.getDestination(targetStairs)
                }
            }
        }

        /** Tests whether stairs connect. */
        fun isConnected(currentRoom: Room, targetRoom: Room, currentHotspot: Hotspot, targetHotspot: Hotspot?, currentRoomZ: Int, targetRoomZ: Int): Boolean {
            if (!isCompatible(currentRoom, targetRoom)) {
                return false
            }
            if (targetHotspot == null || targetHotspot.decorationIndex < 0) {
                return false
            }
            val bh = currentHotspot.hotspot
            val deco = bh.decorations[currentHotspot.decorationIndex]
            if (deco == Decoration.SPIRAL_STAIRCASE || deco == Decoration.MARBLE_SPIRAL) {
                return true
            }
            return when (bh) {
                BuildHotspot.STAIRS_DOWN, BuildHotspot.STAIRS_DOWN2, BuildHotspot.CENTREPIECE_1, BuildHotspot.CENTREPIECE_2 -> (currentRoomZ == 1 && targetRoomZ == 0) || (currentRoomZ == 0 && targetRoomZ == 2)
                BuildHotspot.TRAPDOOR -> currentRoomZ == 0 && targetRoomZ == 2
                BuildHotspot.LADDER -> targetRoomZ == 0
                else -> currentRoomZ == 0 || (currentRoomZ == 2 && targetRoomZ == 0)
            }
        }
    }
}