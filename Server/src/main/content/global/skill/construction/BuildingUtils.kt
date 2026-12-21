package content.global.skill.construction

import content.global.skill.construction.HouseManager.Companion.fakeTeleport
import core.api.*
import core.api.sendMessage
import core.cache.def.impl.ItemDefinition
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder.replace
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.Rotation
import core.game.world.update.flag.context.Animation
import core.net.packet.PacketRepository
import core.net.packet.context.ContainerContext
import core.net.packet.context.MinimapStateContext
import core.net.packet.out.ContainerPacket
import core.tools.RandomFunction.roll
import org.rs09.consts.Animations
import org.rs09.consts.Components
import org.rs09.consts.Items
import org.rs09.consts.Vars

/**
 * Utility class for building.
 */
object BuildingUtils {
    private val BUILD_INDICES = intArrayOf(0, 2, 4, 6, 1, 3, 5)

    /**
     * Opens the building furniture interface.
     * @param player The player.
     * @param hotspot The hotspot.
     */
    @JvmStatic
    fun openBuildInterface(player: Player, hotspot: BuildHotspot) {
        openInterface(player, Components.POH_DECORATION_396)
        val items = arrayOfNulls<Item>(7)
        var selection = 0
        for (menuIndex in 0..6) {
            val itemsStringOffset = 97 + (menuIndex * 5)
            if (menuIndex >= hotspot.decorations.size || hotspot.decorations[menuIndex].isInvisibleNode) {
                for (j in 0..4) {
                    player.packetDispatch.sendString("", Components.POH_DECORATION_396, itemsStringOffset + j)
                }
                player.packetDispatch.sendString("", Components.POH_DECORATION_396, 140 + menuIndex)
                selection += (1 shl (menuIndex + 1))
                continue
            }
            val decoration = hotspot.decorations[menuIndex]
            items[BUILD_INDICES[menuIndex]] = Item(decoration.interfaceItem)
            var itemName = ItemDefinition.forId(decoration.interfaceItem).name
            if (hotspot == BuildHotspot.DINING_TABLE) {
                // The dining table hotspot uses the same item ids (for the pictures in the menu) as the kitchen tables
                itemName = itemName.replace("kitchen ", "")
            }
            player.packetDispatch.sendString(itemName, Components.POH_DECORATION_396, itemsStringOffset)
            var hasRequirements = getDynLevel(player, Skills.CONSTRUCTION) >= decoration.level // nails are checked in buildDecoration
            val reqItems: Array<Item> = decoration.items
            val reqsText: Array<String> = decoration.reqsText
            for (j in 0..3) {
                if (j < reqItems.size && !inInventory(player, reqItems[j].id, reqItems[j].amount)) {
                    hasRequirements = false
                }
                player.packetDispatch.sendString(reqsText[j], Components.POH_DECORATION_396, (itemsStringOffset + 1) + j)
            }
            if (hasRequirements) {
                selection += (1 shl (menuIndex + 1))
            }
            setVarp(player, Vars.VARP_POH_BUILD_MENU_MEETS_REQS_FOR_DECO1_1485 + menuIndex, if (hasRequirements || player.isStaff) 1 else 0)
            player.packetDispatch.sendString("Level " + decoration.level, Components.POH_DECORATION_396, 140 + menuIndex)
            // player.getPacketDispatch().sendItemZoomOnInterface(items[i].protocol(), 50000, Components.POH_DECORATION_396, 49 + i)
        }
        setVarp(player, Vars.VARP_POH_SELECTED_DECORATION_TO_BUILD_261, selection)
        PacketRepository.send(ContainerPacket::class.java, ContainerContext(player, Components.POH_DECORATION_396, 132, 8, items, false))
    }

    /**
     * Checks if the object is a door hotspot.
     * @param obj The object.
     * @return `True` if so.
     */
    @JvmStatic
    fun isDoorHotspot(obj: Scenery): Boolean {
        return obj.id in org.rs09.consts.Scenery.DOOR_HOTSPOT_15305..org.rs09.consts.Scenery.DOOR_HOTSPOT_15322
    }

    /**
     * Builds a decoration object.
     * @param player The player.
     * @param deco The decoration.
     * @param obj The object.
     */
    @JvmOverloads
    fun buildDecoration(player: Player, hotspot: Hotspot, deco: Decoration, obj: Scenery, bypassCost: Boolean = false, bypassXp: Boolean = false) {
        val nailAmount = deco.nailAmount
        val nailType = if (nailAmount > 0) NailType.get(player, nailAmount) else null
        if (nailAmount > 0 && nailType == null && !bypassCost) {
            sendMessage(player, "You don't have the right materials.")
            return
        }
        val roomX = obj.location.chunkX
        val roomY = obj.location.chunkY
        val region = obj.location.region
        val roomZ = if (region == player.houseManager.dungeonRegion) 2 else obj.location.z
        val room = player.houseManager.rooms[roomX][roomY][roomZ]!!
        if (!canBuildDecoration(player, room, deco)) {
            return
        }
        lock(player, 3)
        animate(player, hotspot.hotspot.buildingAnimation)
        var nails = nailAmount
        queueScript(player, 3, QueueStrength.NORMAL, false) {
            if (nailType != null && !bypassCost) {
                if (!roll(nailType.bendRate)) {
                    sendMessage(player, "You use a nail.")
                    nails--
                } else {
                    sendMessage(player, "You accidentally bend a nail.")
                }
                animate(player, hotspot.hotspot.buildingAnimation)
                if (!removeItem(player, Item(nailType.itemId, 1))) {
                    return@queueScript stopExecuting(player)
                }
                if (nails > 0) {
                    lock(player, 4)
                    return@queueScript delayScript(player, 4)
                }
            }
            if (deco.tools[0] == Items.WATERING_CAN8_5340) {
                for (i in 7 downTo 0) {
                    val can = player.inventory.getItem(Item(Items.WATERING_CAN8_5340 - i, 1))
                    if (can != null && can.slot > -1) {
                        replaceSlot(player, can.slot, Item(Items.WATERING_CAN8_5340 - (if (i == 7) i + 2 else i + 1), 1), can)
                        break
                    }
                }
            }
            if (bypassCost || player.isAdmin || deco.items.all { removeItem(player, it) }) {
                setDecoration(player, region, room, hotspot, obj, deco)
                if (!bypassXp) {
                    rewardXP(player, Skills.CONSTRUCTION, deco.experience.toDouble())
                    if (deco.tools.contains(Items.WATERING_CAN8_5340)) {
                        rewardXP(player, Skills.FARMING, deco.experience.toDouble())
                    }
                }
                unlock(player)
            }
            return@queueScript stopExecuting(player)
        }
    }

    val rugHotspots = setOf(BuildHotspot.HALL_RUG, BuildHotspot.HALL_RUG2, BuildHotspot.HALL_RUG3,
        BuildHotspot.Q_HALL_RUG, BuildHotspot.Q_HALL_RUG2, BuildHotspot.Q_HALL_RUG3)

    /** You'll never guess what this does. */
    fun updateRugsInStairsRoom(r: Room, c: RegionChunk, removing: Boolean) {
        val ids = r.hotspots.filter { it.hotspot in rugHotspots }.map { it.hotspot.objectId }
        if (removing) {
            r.hotspotTemplate.referenceObjects.filter { it.id in ids }.forEach { addScenery(it.toScenery(c.currentBase)) }
        } else {
            c.objects.toList().filter { it.id in ids }.forEach { removeScenery(it) }
        }
    }

    fun hasRug(r: Room?): Boolean = r?.hotspots?.any { it.hotspot in rugHotspots && it.decorationIndex >= 0 } == true
    fun isDownOnly(r: Room?): Boolean = r?.properties in setOf(RoomProperties.SKILL_HALL_2, RoomProperties.QUEST_HALL_2, RoomProperties.THRONE_ROOM)

    /** Checks whether rooms' stairs are capable of connecting. */
    fun isCompatible(a: Room?, b: Room?): Boolean {
        if (a == null || b == null || a.rotation != b.rotation) return false
        val gardens = setOf(RoomProperties.GARDEN, RoomProperties.FORMAL_GARDEN, RoomProperties.DUNGEON_STAIRS /* cave garden */)
        val halls = setOf(RoomProperties.SKILL_HALL, RoomProperties.QUEST_HALL, RoomProperties.SKILL_HALL_2, RoomProperties.QUEST_HALL_2, RoomProperties.DUNGEON_STAIRS /* cave hall */)
        return when (a.properties) {
            RoomProperties.THRONE_ROOM -> b.properties == RoomProperties.OUBLIETTE
            RoomProperties.OUBLIETTE -> b.properties == RoomProperties.THRONE_ROOM
            in gardens -> b.properties in halls
            in halls -> b.properties in gardens + halls
            else -> false
        }
    }

    /** Updates both ends of a staircase. Returns whether the house reloaded. */
    fun updateHeadAndTailEnds(player: Player, region: Region, l: Location, room: Room, chunk: RegionChunk, decIndex: Int, isClimbing: Boolean): Boolean {
        val inDungeon = region === player.houseManager.dungeonRegion
        val removing = decIndex == -1
        val currentRoomZ = if (inDungeon) 2 else l.z
        val aboveRoomZ = when (currentRoomZ) { 0 -> 1; 2 -> 0; else -> null }
        val belowRoomZ = when (currentRoomZ) { 1 -> 0; 0 -> 2; else -> null }
        val above = aboveRoomZ?.let { player.houseManager.rooms[l.chunkX][l.chunkY][it] }
        val below = belowRoomZ?.let { player.houseManager.rooms[l.chunkX][l.chunkY][it] }

        var updateBelow = false
        var updateAbove = false
        val stairsDirection = when {
            currentRoomZ == 2 ->  1 // we are dungeoneering, so stairs must go up
            currentRoomZ == 1 -> -1 // we are upstairs, so we must go down
            room.properties == RoomProperties.THRONE_ROOM -> -1 // trapdoor into the oubliette
            else -> 1 // up by default
        }
        if (stairsDirection == -1) {
            updateBelow = !removing
        } else {
            updateAbove = !removing || currentRoomZ == 0
        }
        updateBelow = below != null && updateBelow && !hasRug(below)
        updateAbove = above != null && updateAbove && !hasRug(above)

        /**
         * Building dungeon stairs may run into already-existing upstairs stairs. Don't overwrite those.
         * Same for removing dungeon stairs; if the ground-floor room is down-only, we should update it, but not if it
         * isn't.
         */
        if (inDungeon && above != null) {
            updateAbove = when (removing) {
                false -> above.hotspots.none { it.hotspot.type == BuildHotspotType.STAIRCASE && it.hotspot !in rugHotspots && it.decorationIndex >= 0 }
                true  -> isDownOnly(above)
            }
        }

        /** Updates room type, returns whether it changed it. */
        fun updateRoomType(room: Room, goDownOnly: Boolean): Boolean {
            val skillhalls = arrayOf(RoomProperties.SKILL_HALL, RoomProperties.SKILL_HALL_2)
            val questhalls = arrayOf(RoomProperties.QUEST_HALL, RoomProperties.QUEST_HALL_2)
            val index = if (goDownOnly) 1 else 0
            val oldProps = room.properties
            when (oldProps) {
                RoomProperties.SKILL_HALL, RoomProperties.SKILL_HALL_2 -> room.updateProperties(player, skillhalls[index])
                RoomProperties.QUEST_HALL, RoomProperties.QUEST_HALL_2 -> room.updateProperties(player, questhalls[index])
                else -> {}
            }
            return room.properties != oldProps
        }

        val goDownOnly = currentRoomZ == 1
        val dirty = updateRoomType(room, goDownOnly)
        val updatedTypes = mutableListOf(dirty)
        val updatedRooms = mutableListOf(room)
        val updatedChunks = mutableListOf(chunk)
        if (updateAbove) {
            val otherRoom = player.houseManager.rooms[l.chunkX][l.chunkY][aboveRoomZ!!]
            if (isCompatible(room, otherRoom)) {
                val otherChunk = player.houseManager.houseRegion!!.chunks[l.chunkX][l.chunkY][aboveRoomZ]!!
                val dirty = updateRoomType(otherRoom!!, aboveRoomZ == 1 || !removing)
                updatedTypes.add(dirty)
                updatedRooms.add(otherRoom)
                updatedChunks.add(otherChunk)
            }
        }
        if (updateBelow) {
            val otherRoom = player.houseManager.rooms[l.chunkX][l.chunkY][belowRoomZ!!]
            if (isCompatible(room, otherRoom)) {
                val otherRegion = if (belowRoomZ == 2) player.houseManager.dungeonRegion!! else player.houseManager.houseRegion!!
                val otherChunk = otherRegion.chunks[l.chunkX][l.chunkY][0]!!
                val dirty = updateRoomType(otherRoom!!, false)
                updatedTypes.add(dirty)
                updatedRooms.add(otherRoom)
                updatedChunks.add(otherChunk)
            }
        }

        val updatedHousePlanes = mutableSetOf<Int>()
        updatedRooms.forEachIndexed { i, r ->
            val c = updatedChunks[i]
            updateRugsInStairsRoom(r, c, removing)
            // We have to avoid replacing rug hotspots. No other way than this because they share their type with the throne room trapdoor.
            val style = player.houseManager.style
            val rugIds = rugHotspots.map { it.getObjectId(style) }.toSet()
            r.hotspots.filter { it.hotspot.type == BuildHotspotType.STAIRCASE && it.hotspot !in rugHotspots }.forEach { bh ->
                if (bh.decorationIndex != decIndex) {
                    val plane = c.currentBase.z
                    if (plane != 2) {
                        updatedHousePlanes.add(c.currentBase.z)
                    }
                }
                bh.decorationIndex = decIndex
                val replacementId = if (removing) bh.hotspot.getObjectId(style) else bh.hotspot.decorations[decIndex].getObjectId(style)
                c.objects.filter { it.id !in rugIds && it.location.chunkOffsetX == bh.currentX && it.location.chunkOffsetY == bh.currentY }
                    .toList().forEach { replace(it, it.transform(replacementId), true) }
            }
        }

        val reload = updatedTypes.any { it }
        if (reload) {
            player.houseManager.reload(player, true, !isClimbing)
            return true
        }
        val updatedOtherPlane = !inDungeon && updatedHousePlanes.any { it != player.location.z }
        if (updatedOtherPlane && !isClimbing) {
            openInterface(player, Components.POH_LOADING_SCREEN_399)
            sendMinimapState(player, MinimapStateContext.States.BLANK)
            val loc = player.location
            fakeTeleport(player, loc.transform(0, 0, stairsDirection))
            fakeTeleport(player, loc)
            queueScript(player, 0, QueueStrength.SOFT) { _ ->
                sendMinimapState(player, MinimapStateContext.States.FULLY_VISIBLE)
                closeInterface(player)
                return@queueScript stopExecuting(player)
            }
        }
        return false
    }

    /** Restores the top if the player tries to go up a decapitated staircase or tries to manually build its top end. */
    @JvmStatic
    fun restoreTop(player: Player, obj: Scenery, room: Room, hotspot: Hotspot): Boolean {
        if (hotspot.hotspot.type != BuildHotspotType.STAIRCASE || hotspot.hotspot in rugHotspots) return false
        val belowRoomZ = if (player.location.z == 0) 2 else 0
        val below = player.houseManager.rooms[obj.location.chunkX][obj.location.chunkY][belowRoomZ] ?: return false
        if (!isCompatible(room, below)) {
            return false
        }
        val belowStairs = below.hotspots.firstOrNull {
            it.hotspot.type == BuildHotspotType.STAIRCASE && it.hotspot !in rugHotspots && it.decorationIndex >= 0
        } ?: return false
        updateHeadAndTailEnds(player, player.location.region, obj.location, room, obj.location.chunk, belowStairs.decorationIndex, false)
        lock(player, 3)
        animate(player, hotspot.hotspot.buildingAnimation)
        return true
    }

    /**
     * Sets a decoration for the given hotspot.
     * @param player The player.
     * @param region The region.
     * @param room The room.
     * @param hotspot The hotspot to set the decoration for.
     * @param obj The object representing the hotspot.
     * @param deco The decoration to set.
     */
    private fun setDecoration(player: Player, region: Region, room: Room, hotspot: Hotspot, obj: Scenery, deco: Decoration) {
        val l = obj.location
        val chunk: RegionChunk = region.chunks[l.chunkX][l.chunkY][l.z]!!
        val style = player.houseManager.style
        val decIndex = hotspot.hotspot.getDecorationIndex(deco)
        when (hotspot.hotspot.type) {
            BuildHotspotType.STAIRCASE -> {
                updateHeadAndTailEnds(player, region, l, room, chunk, decIndex, false)
            }
            BuildHotspotType.INDIVIDUAL -> {
                replace(obj, obj.transform(deco.getObjectId(style)))
                hotspot.decorationIndex = decIndex
            }
            BuildHotspotType.CREST, BuildHotspotType.RECURSIVE -> {
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        val h = room.getHotspot(hotspot.hotspot, x, y) ?: continue
                        h.decorationIndex = decIndex
                        val objectId = hotspot.hotspot.getObjectId(style)
                        for (o in chunk.objects.toList()) {
                            if (objectId == o.id && o.location.chunkOffsetX == h.currentX && o.location.chunkOffsetY == h.currentY) {
                                if (hotspot.hotspot.type == BuildHotspotType.CREST) {
                                    replace(o, o.transform(deco.getCrestAdjustedId(style, player.houseManager.crest)))
                                } else {
                                    replace(o, o.transform(hotspot.hotspot.decorations[decIndex].getObjectId(style)))
                                }
                            }
                        }
                    }
                }
            }
            BuildHotspotType.LINKED -> {
                val linkedHotspots = BuildHotspot.getLinkedHotspots(hotspot.hotspot) ?: return
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        for (bh in linkedHotspots) {
                            val h = room.getHotspot(bh, x, y) ?: continue
                            h.decorationIndex = decIndex
                            val objectId = bh.getObjectId(style)
                            chunk.staticObjects.toList().forEach {
                                if (it.id == objectId && it.chunkOffsetX == h.currentX && it.chunkOffsetY == h.currentY) {
                                    replace(it, it.toScenery(chunk.currentBase).transform(bh.decorations[decIndex].getObjectId(style)).toMiniScenery(), chunk)
                                }
                            }
                            chunk.objects.toList().forEach {
                                if (it.id == objectId && it.location.chunkOffsetX == h.currentX && it.location.chunkOffsetY == h.currentY) {
                                    replace(it, it.transform(bh.decorations[decIndex].getObjectId(style)))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Remove the decoration
     * @param player the player
     * @param obj the object to remove
     * @param refund Whether to return refund items, if any
     */
    @JvmStatic
    fun removeDecoration(player: Player, region: Region, room: Room, obj: Scenery, refund: Boolean) {
        if (obj.id == Decoration.PORTAL.objectIds[0] && player.houseManager.getPortalAmount() <= 1) {
            sendMessage(player, "You need at least one portal, how else would you leave your house?")
            return
        }
        val l = obj.location
        val style = player.houseManager.style
        for (hotspot in room.hotspots) {
            val objectId: Int = if (hotspot.decorationIndex < 0) {
                -1
            } else if (hotspot.hotspot.type == BuildHotspotType.CREST) {
                hotspot.hotspot.decorations[hotspot.decorationIndex].getCrestAdjustedId(style, player.houseManager.crest)
            } else {
                hotspot.hotspot.decorations[hotspot.decorationIndex].getObjectId(style)
            }
            if (objectId == obj.id && hotspot.currentX == l.chunkOffsetX && hotspot.currentY == l.chunkOffsetY) {
                val decoration = hotspot.hotspot.decorations[hotspot.decorationIndex]
                animate(player, Animation(Animations.HUMAN_REMOVE_DECORATION_3685))
                removeDecoration(player, region, room, hotspot, obj, style)
                if (refund) {
                    decoration.refundItems.forEach { addItemOrDrop(player, it.id, it.amount) }
                }
                return
            }
        }
    }

    /**
     * Removes the decoration.
     * @param player The player.
     * @param region The region.
     * @param room The room.
     * @param hotspot The hotspot to remove the decoration from.
     * @param obj The object.
     * @param style The housing style.
     */
    private fun removeDecoration(player: Player, region: Region, room: Room, hotspot: Hotspot, obj: Scenery, style: HousingStyle) {
        when (hotspot.hotspot.type) {
            BuildHotspotType.STAIRCASE -> {
                updateHeadAndTailEnds(player, region, obj.location, room, obj.location.chunk, -1, false)
            }
            BuildHotspotType.INDIVIDUAL -> {
                replace(obj, obj.transform(hotspot.hotspot.getObjectId(style)))
                hotspot.decorationIndex = -1
            }
            BuildHotspotType.CREST, BuildHotspotType.RECURSIVE -> {
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        val h = room.getHotspot(hotspot.hotspot, x, y)
                        if (h != null && h.decorationIndex >= 0) {
                            val objectId = if (hotspot.hotspot.type == BuildHotspotType.CREST) {
                                hotspot.hotspot.decorations[h.decorationIndex].getCrestAdjustedId(style, player.houseManager.crest)
                            } else {
                                hotspot.hotspot.decorations[h.decorationIndex].getObjectId(style)
                            }
                            h.decorationIndex = -1
                            for (o in obj.location.chunk.objects.toList()) {
                                if (objectId == o.id && o.location.chunkOffsetX == h.currentX && o.location.chunkOffsetY == h.currentY) {
                                    replace(o, o.transform(hotspot.hotspot.getObjectId(style)))
                                }
                            }
                        }
                    }
                }
            }
            BuildHotspotType.LINKED -> {
                val linkedHotspots = BuildHotspot.getLinkedHotspots(hotspot.hotspot) ?: return
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        for (bh in linkedHotspots) {
                            val h = room.getHotspot(bh, x, y)
                            if (h != null && h.decorationIndex >= 0) {
                                val objectId = bh.decorations[h.decorationIndex].getObjectId(style)
                                h.decorationIndex = -1
                                for (o in obj.location.chunk.objects.toList()) {
                                    if (objectId == o.id && o.location.chunkOffsetX == h.currentX && o.location.chunkOffsetY == h.currentY) {
                                        replace(o, o.transform(bh.getObjectId(style)))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Checks if the decoration can be built.
     * @param player The player.
     * @param deco The decoration.
     * @return `True` if so.
     */
    private fun canBuildDecoration(player: Player, room: Room, deco: Decoration): Boolean {
        when (deco) {
            Decoration.TENTACLE_MID, Decoration.TENTACLE_SIDE, Decoration.TENTACLE_CORNER, Decoration.TENTACLE_FL -> {
                if (!room.isBuilt(BuildHotspot.PRISON)) {
                    sendMessage(player, "You can't build a tentacle pool without a cage.")
                    return false
                }
                return true
            }
            Decoration.ROUND_SHIELD, Decoration.SQUARE_SHIELD, Decoration.KITE_SHIELD -> {
                if (player.houseManager.crest == CrestType.NULL) {
                    sendDialogueLines(player, "You must speak to the chief herald of Falador before you can build", "heraldic shields.") // TODO: verify authenticity of this dialogue
                    return false
                }
                return true
            }
            else -> return true
        }
    }

    /**
     * Builds a room.
     * @param player The player.
     * @param room The room to build.
     * @param reload
     */
    @JvmStatic
    fun buildRoom(player: Player, room: Room, z: Int, x: Int, y: Int, reload: Boolean) {
        player.houseManager.rooms[x][y][z] = room
        player.debug("Building room " + room.properties + ".")
        if (z == 2) {
            player.houseManager.hasDungeon = true
        }
        if (reload) {
            player.houseManager.reload(player, buildingMode = true, visitPlanes = true)
        }
    }

    /**
     * Checks of a room exists.
     * @param player the player
     * @param door the door hotspot the player is trying to build at
     * @return true if the room is built already
     */
    @JvmStatic
    fun roomExists(player: Player, door: Scenery): IntArray? {
        val location = getRoomPosition(player, door)
        val z = if (player.location.region === player.houseManager.dungeonRegion) 2 else player.location.z
        if (player.houseManager.hasRoomAt(z, location[0], location[1])) {
            return location
        }
        return null
    }

    /**
     * Gets the room offset.
     * @param door The door.
     * @return The room offset [x, y].
     */
    @JvmStatic
    fun getRoomPosition(player: Player, door: Scenery): IntArray {
        val l = door.location
        val rotation = door.rotation
        if (player.location.chunkX != l.location.chunkX || player.location.chunkY != l.location.chunkY) {
            return intArrayOf(l.chunkX, l.chunkY)
        }
        return when (rotation) {
            Rotation.NORTH -> intArrayOf(l.chunkX - 1, l.chunkY)
            Rotation.EAST  -> intArrayOf(l.chunkX, l.chunkY + 1)
            Rotation.SOUTH -> intArrayOf(l.chunkX + 1, l.chunkY)
            Rotation.WEST  -> intArrayOf(l.chunkX, l.chunkY - 1)
        }
    }

    /**
     * Gets the available rotations of the room to build.
     * @param exits The exits of the room.
     * @param z The plane
     * @param roomX The room x-coordinate.
     * @param roomY The room y-coordinate.
     * @return The available rotations for the room [NORTH, EAST, SOUTH, WEST].
     */
    @JvmStatic
    fun getAvailableRotations(player: Player, exits: BooleanArray, z: Int, roomX: Int, roomY: Int): MutableList<Rotation> {
        val directions = mutableListOf<Rotation>()
        val exit = exits.copyOf(exits.size) // (0=east, 1=south, 2=west, 3=north)
        val info = getExitRequirements(player, roomX, roomY) // (0=west, 1=north, 2=east, 3=south)
        for (i in 0..3) {
            var success = true
            for (j in 0..3) {
                if ((info[j] == 1 && !exit[j]) || (info[j] == -1 && exit[j])) {
                    success = false
                    break
                }
            }
            if (success) {
                directions.add(Rotation.values()[i])
            }
            for (j in exit.indices) {
                exit[(j + i + 1) % exit.size] = exits[j]
            }
        }
        return directions
    }

    /**
     * Gets the exit requirements for the given room.
     * @param roomX The room x-coordinate.
     * @param roomY The room y-coordinate.
     * @return The requirements on the exit indexes. -1 if exit must be absent, +1 if exit must be present.
     */
    private fun getExitRequirements(player: Player, roomX: Int, roomY: Int): IntArray {
        val exits = IntArray(4)
        val deltaX = roomX - player.location.chunkX
        val deltaY = roomY - player.location.chunkY
        if (deltaX > 0) {
            // player is to our west
            exits[2] = 1
        } else if (deltaX < 0) {
            // player is to our east
            exits[0] = 1
        } else if (deltaY > 0) {
            // player is to our south
            exits[1] = 1
        } else if (deltaY < 0) {
            // player is to our north
            exits[3] = 1
        }
        return exits
    }
}
