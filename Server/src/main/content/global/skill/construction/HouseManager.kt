package content.global.skill.construction

import core.api.*
import core.api.regionspec.RegionSpecification
import core.api.regionspec.contracts.FillChunkContract
import core.api.regionspec.fillWith
import core.api.regionspec.using
import core.api.sendMinimapState
import core.game.dialogue.FacialExpression
import core.game.interaction.QueueStrength
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.scenery.MiniScenery
import core.game.node.scenery.Scenery
import core.game.world.map.Location
import core.game.world.map.Region
import core.game.world.map.RegionChunk
import core.game.world.map.RegionManager.addRegion
import core.game.world.map.RegionManager.forId
import core.game.world.map.Rotation
import core.game.world.map.build.DynamicRegion
import core.game.world.map.zone.ZoneBuilder
import core.game.world.update.MapChunkRenderer
import core.game.world.update.flag.context.Animation
import core.net.packet.context.MinimapStateContext
import core.tools.Log
import org.json.simple.JSONArray
import org.json.simple.JSONObject
import org.rs09.consts.Components
import org.rs09.consts.Music
import org.rs09.consts.NPCs
import org.rs09.consts.Sounds
import org.rs09.consts.Vars
import java.awt.Rectangle

class HouseManager {
    /** The current region. Should be lateinit but bots fuck it up. */
    var houseRegion: DynamicRegion? = null
        private set
    /** The current region. */
    var dungeonRegion: DynamicRegion? = null
        private set
    /** The house location. */
    var location: HouseLocation = HouseLocation.NOWHERE
    /** The house style. */
    var style: HousingStyle = HousingStyle.BASIC_WOOD
    /** The house zone. */
    private val zone: HouseZone = HouseZone(this)
    /** The player's rooms. */
    var rooms = Array(8) { Array(8) { arrayOfNulls<Room>(3) } }
        private set
    /** The player's roofs. */
    var roofs = Array(8) { Array(8) { arrayOfNulls<Room>(2) } }
        private set
    /** Whether we're in building mode. */
    var isBuildingMode: Boolean = false
        private set
    /** If the player has used the portal to lock their house. */
    var isLocked: Boolean = false
    /** The player's servant. */
    var servant: Servant? = null
    /** If the house has a dungeon. */
    var hasDungeon = false
    /** The player's crest. */
    var crest: CrestType = CrestType.NULL

    /**
     * Exit constants. Greg loves these!
     */
    val NORTH_EXIT: Int = 3 // why? why?? why???
    val EAST_EXIT: Int = 0
    val SOUTH_EXIT: Int = 1 // why?
    val WEST_EXIT: Int = 2 // why? why??

    val HOUSE_LEVELS = 3

    fun parse(data: JSONObject, saveVersion: Int) {
        location = HouseLocation.values()[data["location"].toString().toInt()]
        style = HousingStyle.values()[data["style"].toString().toInt()]
        servant = Servant.parse(data["servant"] as? JSONObject)
        crest = CrestType.values()[data["crest"]?.toString()?.toInt() ?: CrestType.NULL.ordinal]
        val rArray = data["rooms"] as JSONArray
        for (o in rArray) {
            val rm = o as JSONObject
            val x = rm["x"].toString().toInt()
            val y = rm["y"].toString().toInt()
            var z = rm["z"].toString().toInt()
            val room = Room(RoomProperties.values()[rm["properties"].toString().toInt()])
            if (saveVersion < 7) { // Arios had put roofs inside the save as rooms
                if (room.properties.isRoof) {
                    continue
                }
                if (z == 3) {
                    z = 2
                }
            }
            if (z == 2) {
                hasDungeon = true
            }
            room.configure(style)
            room.rotation = Rotation.values()[rm["rotation"].toString().toInt()]
            rooms[x][y][z] = room
            val hotspots = rm["hotspots"] as JSONArray
            hotspots.map { it as JSONObject }.forEach {
                val index = it["hotspotIndex"].toString().toInt()
                val deco = it["decorationIndex"].toString().toInt()
                val spot = room.hotspots.getOrNull(index) ?: return@forEach
                spot.decorationIndex = if (deco in spot.hotspot.decorations.indices) deco else -1
            }
        }
    }

    /**
     * Prepares for entering the player's house.
     * @param buildingMode whether we're entering in building mode
     */
    fun constructInstance(buildingMode: Boolean) {
        if (isBuildingMode != buildingMode || !isLoaded()) {
            isBuildingMode = buildingMode
            construct()
        }
    }

    /**
     * Teleport the player around all z levels to force the client to load them all. Yes, this is authentic. This is
     * what the splash screen was there to hide. Yes, it's authentic for dungeons to load first in this sequence,
     * and therefore for houses with dungeons to load slower. The minimap is hidden when the z-teleporting happens.
     * Source for all of the above: https://www.youtube.com/watch?v=nRGux739h8s
     * This also happens when building a new upstairs room while on the ground floor.
     * @param player The player to z-teleport (not necessarily the house owner)
     * @param destination The location the player needs to end up at
     * @param callback Code to run once the player has arrived (because visitPlanes uses a queuescript internally)
     */
    fun visitPlanes(player: Player, destination: Location, callback: (player: Player) -> Unit) {
        lock(player, 1)
        openOverlay(player, Components.POH_LOADING_SCREEN_399)
        sendMinimapState(player, MinimapStateContext.States.BLANK)
        val dungeonCenter = if (hasDungeon) dungeonRegion!!.baseLocation.transform(destination.localX, destination.localY, 0) else null
        player.properties.teleportLocation = dungeonCenter ?: destination
        queueScript(player, 0, QueueStrength.SOFT) { _ ->
            if (dungeonCenter != null) {
                fakeTeleport(player, destination) // otherwise minimap refuses to update
            }
            fakeTeleport(player, destination.transform(0, 0, 1))
            player.properties.teleportLocation = destination // ground floor, will take effect next tick
            sendMinimapState(player, MinimapStateContext.States.FULLY_VISIBLE)
            closeOverlay(player)
            callback(player)
            return@queueScript stopExecuting(player)
        }
    }

    /**
     * Enters the player's house with the splash screen and the ding sound.
     * @param player
     * @param buildingMode
     */
    fun enter(player: Player, buildingMode: Boolean) {
        val SAVE_ORIGINAL_LOC = "/save:original-loc"
        setAttribute(player, POH_ENTRY, this@HouseManager)
        setAttribute(player, SAVE_ORIGINAL_LOC, location.exitLocation)
        val enterLocation = getEnterLocation()!!
        visitPlanes(player, enterLocation) {
            playAudio(player, Sounds.POH_TELEPORT_984)
            setVarp(player, Vars.VARP_POH_SELECTED_DECORATION_TO_BUILD_261, if (buildingMode) 1 else 0)
            val VARP_ROOM_AMOUNT = 262
            setVarp(player, VARP_ROOM_AMOUNT, roomAmount)
            player.musicPlayer.unlock(Music.HOME_SWEET_HOME_454, true)
            if (this === player.houseManager && servant != null) {
                servant!!.setLocation(enterLocation)
                servant!!.setWalkRadius(roomAmount * 2)
                servant!!.isWalks = true
                servant!!.init()
                if (servant!!.isGreet) {
                    val expr = if (servant!!.type.id == NPCs.DEMON_BUTLER_4243) FacialExpression.HAPPY else FacialExpression.NEUTRAL
                    sendNPCDialogue(player, servant!!.type.id, "Welcome.", expr)
                }
            }
        }
    }

    /**
     * Toggles the building mode.
     * @param player The house owner.
     * @param enable If the building mode should be enabled.
     */
    fun toggleBuildingMode(player: Player, enable: Boolean) {
        if (!isInHouse(player)) {
            sendMessage(player, "Building mode really only helps if you're in a house.")
            return
        }
        if (isBuildingMode != enable) {
            if (enable) {
                expelGuests(player)
            }
            constructInstance(enable)
            enter(player, enable)
            sendMessage(player, "Building mode is now ${if (isBuildingMode) "on." else "off."}")
        }
    }

    /**
     * Reloads the house
     * @param player The player
     * @param buildingMode If building mode should be enabled
     * @param visitPlanes Whether to visit all z planes
     */
    fun reload(player: Player, buildingMode: Boolean, visitPlanes: Boolean) {
        val playerInDungeon = player.location.region === dungeonRegion
        fun<T> walkChunks(callback: (RegionChunk) -> Iterable<T>) =
            listOf(houseRegion, dungeonRegion).map { r ->
                r?.chunks?.flatMap { cx ->
                    cx.flatMap { cy ->
                        cy.filterNotNull().flatMap(callback)
                    }
                }
            }
        val savedItems = walkChunks { c -> c.items }
        val savedNPCs  = walkChunks { c -> c.npcs }

        isBuildingMode = buildingMode
        construct()

        listOf(houseRegion, dungeonRegion).forEachIndexed { i, r ->
            savedItems[i]?.forEach {
                it.location.chunk.remove(it)
                if (r != null) {
                    val l = it.location
                    it.location = r.baseLocation.transform(l.localX, l.localY, l.z)
                    it.location.chunk.add(it)
                }
            }
            // Need to duplicate this because of Kotlin's braindead type requirements
            savedNPCs[i]?.forEach {
                it.location.chunk.remove(it)
                if (r != null) {
                    val l = it.location
                    it.location = r.baseLocation.transform(l.localX, l.localY, l.z)
                    it.location.chunk.add(it)
                }
            }
        }

        if (visitPlanes) {
            val diffX = player.location.localX
            val diffY = player.location.localY
            val diffZ = player.location.z
            val region = if (playerInDungeon) player.houseManager.dungeonRegion!! else player.houseManager.houseRegion!!
            val destination = region.baseLocation.transform(diffX, diffY, diffZ)
            visitPlanes(player, destination) {}
        }
    }

    /**
     * Expels the guests from the house.
     * @param player The house owner.
     */
    fun expelGuests(player: Player?) {
        if (isLoaded()) {
            for (z in 0 until Region.PLANES) {
                val players = houseRegion!!.assemblePlayerList(z)
                if (dungeonRegion != null) {
                    players.addAll(dungeonRegion!!.assemblePlayerList(z))
                }
                for (p in players) {
                    if (p !== player) {
                        leave(p)
                    }
                }
            }
        }
    }

    fun getEnterLocation(): Location? {
        if (houseRegion == null) {
            log(javaClass, Log.ERR, "House wasn't constructed yet!")
            return null
        }
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                val room = rooms[x][y][0]
                if (room != null && (room.properties == RoomProperties.GARDEN || room.properties == RoomProperties.FORMAL_GARDEN)) {
                    for (h in room.hotspots) {
                        if (h.decorationIndex > -1) {
                            val d = h.hotspot.decorations[h.decorationIndex]
                            if (d == Decoration.PORTAL) {
                                return houseRegion!!.baseLocation.transform(x * RegionChunk.SIZE + h.chunkX, y * RegionChunk.SIZE + h.chunkY + 2, 0)
                            }
                        }
                    }
                }
            }
        }
        return null
    }

    /**
     * Redecorates the house.
     * @param style The new style.
     */
    fun redecorate(newStyle: HousingStyle) {
        style = newStyle
        for (z in 0 until HOUSE_LEVELS) {
            for (x in 0 until RegionChunk.SIZE) {
                for (y in 0 until RegionChunk.SIZE) {
                    rooms[x][y][z]?.decorate(style)
                }
            }
        }
        /**
         * If any old regions are still around, mark them as inactive. This will cause them to get garbage-collected
         * after a minute, but, more importantly, causes the house manager to not consider them as valid for reuse. That
         * means that if the player enters the house next, it will always be reconstructed --- with the new style!
         */
        houseRegion?.isActive = false
        if (hasDungeon) {
            dungeonRegion?.isActive = false
        }
    }

    /**
     * Creates the default house.
     * @param location The house location.
     */
    fun createNewHouseAt(newLocation: HouseLocation) {
        for (x in 0 until Region.SIZE / RegionChunk.SIZE) {
            for (y in 0 until Region.SIZE / RegionChunk.SIZE) {
                for (z in 0 until HOUSE_LEVELS) {
                    rooms[x][y][z] = null
                }
            }
        }
        val room = Room(RoomProperties.GARDEN)
        room.configure(style)
        room.hotspots[0].decorationIndex = 0
        redecorate(HousingStyle.BASIC_WOOD)
        rooms[4][3][0] = room
        location = newLocation
    }

    /**
     * Constructs the dynamic region for the house.
     * @return The region.
     */
    fun construct(): DynamicRegion? {
        houseRegion = getPreparedRegion()
        prepareHouseChunks(style, houseRegion!!, rooms)
        if (!isBuildingMode) {
            roofs = configureRoofs()
            prepareRoofChunks(style, houseRegion!!, roofs)
        }
        houseRegion!!.flagActive()

        if (hasDungeon) {
            dungeonRegion = getPreparedRegion()
            val dungeonRooms = Array(Region.SIZE / RegionChunk.SIZE) { x -> Array(Region.SIZE / RegionChunk.SIZE) { y -> Array(1) { _ -> rooms[x][y][2] } } }
            prepareDungeonChunks(style, dungeonRegion!!, houseRegion!!, isBuildingMode, dungeonRooms)
            dungeonRegion!!.flagActive()
        }

        ZoneBuilder.configure(zone)
        return houseRegion
    }

    fun getPreparedRegion(): DynamicRegion {
        val borders = DynamicRegion.reserveArea(RegionChunk.SIZE, RegionChunk.SIZE)
        val region = DynamicRegion(-1, borders.southWestX shr 6, borders.southWestY shr 6)
        region.borders = borders
        region.build = true
        /** We need to manually set the dynamic scenegraph anchor to be smack-dab in the middle of the region. This is
         * because we must avoid build area rebuilds while we are inside the house. And that is because a scenegraph
         * rebuild will also reset the minimap back to its default state. This doesn't matter on house entry, because
         * the minimap gets set to its correct state by leaving the current plane and then coming back, which we have to
         * do anyway when first loading the house, but we cannot perform this same z-teleporting trickery when the
         * player just casually moves, hence why we must make sure no build area reloads happen then. */
        region.sceneAnchor = region.baseLocation.transform(Region.SIZE/2, Region.SIZE/2, 0)
        addRegion(region.id, region)
        return region
    }

    private class RoomLoadContract(var manager: HouseManager, var rooms: Array<Array<Array<Room?>>>) : FillChunkContract() {
        override fun getChunk(x: Int, y: Int, plane: Int, dyn: DynamicRegion): RegionChunk {
            return rooms[x][y][plane]!!.chunkTemplate
        }

        override fun afterSetting(chunk: RegionChunk?, x: Int, y: Int, plane: Int, dyn: DynamicRegion) {
            rooms[x][y][plane]!!.loadDecorations(if (dyn == manager.dungeonRegion) 2 else plane, chunk!!, manager)
        }
    }

    private fun prepareHouseChunks(style: HousingStyle, target: DynamicRegion, rooms: Array<Array<Array<Room?>>>) {
        val from = forId(style.regionId)
        Region.load(from, true)
        val defaultChunk = from.chunks[1][0][style.plane]
        val loadRooms = RoomLoadContract(this, rooms)
        val spec = RegionSpecification(
            using(target),
            fillWith(defaultChunk)
                .from(from)
                .onPlanes(0),
            loadRooms
                .from(from)
                .onPlanes(0, 1)
                .onCondition { destX: Int, destY: Int, plane: Int -> rooms[destX][destY][plane] != null }
        )
        spec.build()

        // Clip the sky
        for (cx in 0 until Region.SIZE / RegionChunk.SIZE) {
            for (cy in 0 until Region.SIZE / RegionChunk.SIZE) {
                if (rooms[cx][cy][1] != null) {
                    continue
                }
                val chunk = houseRegion!!.chunks[cx][cy][1]!!
                for (x in listOf(0, 3, 4, 7)) {
                    for (y in listOf(0, 3, 4, 7)) {
                        val xEdge = x in setOf(0, 7)
                        val yEdge = y in setOf(0, 7)
                        if ((xEdge && !yEdge) || (yEdge && !xEdge)) {
                            // This is for us
                            chunk.clippingFlags.flagSolidTile(x, y)
                            // This is for the client
                            val INVISIBLE_SOLID_OBJECT = 9292
                            val obj = MiniScenery(INVISIBLE_SOLID_OBJECT, x, y, 10, Rotation.NORTH)
                            chunk.staticObjects.add(obj)
                        }
                    }
                }
            }
        }
    }

    private fun prepareDungeonChunks(style: HousingStyle, target: DynamicRegion, house: DynamicRegion, buildingMode: Boolean, rooms: Array<Array<Array<Room?>>>) {
        val from = forId(style.regionId)
        Region.load(from, true)
        val defaultChunk = from.chunks[3][0][style.plane]
        val loadRooms = RoomLoadContract(this, rooms)
        val spec = RegionSpecification(
            using(target),
            fillWith { _: Int, _: Int, _: Int, _: Region? -> if (buildingMode) null else defaultChunk }
                .from(from)
                .onPlanes(0)
                .onCondition { destX: Int, destY: Int, _: Int -> rooms[destX][destY][0] == null },
            loadRooms
                .from(from)
                .onPlanes(0)
                .onCondition { destX: Int, destY: Int, _: Int -> rooms[destX][destY][0] != null }
        )
        spec.build()
        house.link(listOf(target))
    }

    private class RoofLoadContract(var manager: HouseManager, var roofs: Array<Array<Array<Room?>>>) :
        FillChunkContract() {
        override fun getChunk(x: Int, y: Int, plane: Int, dyn: DynamicRegion): RegionChunk {
            return roofs[x][y][plane - 1]!!.chunkTemplate
        }

        override fun afterSetting(chunk: RegionChunk?, x: Int, y: Int, plane: Int, dyn: DynamicRegion) {
            roofs[x][y][plane - 1]!!.loadDecorations(plane, chunk!!, manager)
        }
    }

    fun configureRoofs(): Array<Array<Array<Room?>>> {
        val roofs = Array<Array<Array<Room?>>>(8) { Array(8) { arrayOfNulls(2) } }
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                for (z in arrayOf(2, 1)) { // i.e. above-top floor and top floor
                    if (z == 1) {
                        val room = rooms[x][y][z]
                        if (room != null) {
                            continue // don't overwrite a room with a roof
                        }
                    }
                    val roomBelow = rooms[x][y][z - 1]
                    if (roomBelow == null || !roomBelow.properties.isChamber) {
                        continue
                    }
                    val exits = booleanArrayOf(false, false, false, false)
                    var count = 0
                    for (i in 0..3) {
                        var opposingRoomX = x
                        var opposingRoomY = y
                        when (i) {
                            NORTH_EXIT -> opposingRoomY++
                            EAST_EXIT  -> opposingRoomX++
                            SOUTH_EXIT -> opposingRoomY--
                            WEST_EXIT  -> opposingRoomX--
                        }
                        if (opposingRoomX >= RegionChunk.SIZE || opposingRoomX < 0 || opposingRoomY >= RegionChunk.SIZE || opposingRoomY < 0) {
                            continue
                        }
                        val opposingRoomBelow = rooms[opposingRoomX][opposingRoomY][z - 1]
                        if (opposingRoomBelow == null || !opposingRoomBelow.properties.isChamber) {
                            continue
                        }
                        exits[i] = true
                        count++
                    }
                    val roof = getRotatedRoof(exits, count)
                    roof.configure(style)
                    roofs[x][y][z - 1] = roof
                }
            }
        }
        return roofs
    }

    fun getRotatedRoof(exits: BooleanArray, count: Int): Room {
        val roof: Room
        if (count == 4) {
            roof = Room(RoomProperties.ROOF_4_EXIT)
            return roof
        }
        if (count == 3 || (count == 2 && exits[NORTH_EXIT] != exits[SOUTH_EXIT])) {
            roof = Room(RoomProperties.ROOF_3_EXIT)
            if (!exits[NORTH_EXIT]) {
                roof.rotation = Rotation.EAST
            }
            if (!exits[EAST_EXIT]) {
                roof.rotation = Rotation.SOUTH
            }
            if (!exits[WEST_EXIT]) {
                roof.rotation = Rotation.WEST
            }
            return roof
        }
        roof = Room(RoomProperties.ROOF_2_EXIT)
        if (exits[EAST_EXIT] || exits[WEST_EXIT]) {
            roof.rotation = Rotation.NORTH
        }
        return roof
    }

    private fun prepareRoofChunks(style: HousingStyle, target: DynamicRegion, roofs: Array<Array<Array<Room?>>>) {
        val from = forId(style.regionId)
        val loadRoofs = RoofLoadContract(this, roofs)
        val spec = RegionSpecification(
            using(target),
            loadRoofs
                .from(from)
                .onPlanes(1, 2)
                .onCondition { destX: Int?, destY: Int?, plane: Int? -> roofs[destX!!][destY!!][plane!! - 1] != null }
        )
        spec.build()
    }

    /**
     * Gets the current room plane.
     * @param l The location.
     * @return The plane of the room.
     */
    fun getRoom(l: Location): Room? {
        var z = l.z
        if (dungeonRegion != null && l.regionId == dungeonRegion!!.id) {
            z = 2
        }
        return rooms[l.chunkX][l.chunkY][z]
    }

    /**
     * Gets the hotspot for the given object.
     * @param obj The object.
     * @return The hotspot.
     */
    fun getHotspot(obj: Scenery): Hotspot? {
        val room = getRoom(obj.location) ?: return null
        var chunkX = obj.location.chunkOffsetX
        var chunkY = obj.location.chunkOffsetY
        val sizeX = obj.getSizeX()
        val sizeY = obj.getSizeY()
        when (room.rotation) {
            Rotation.EAST -> {
                val temp = chunkX
                chunkX = 8 - chunkY - sizeY
                chunkY = temp
            }
            Rotation.WEST -> {
                val temp = chunkY
                chunkY = 8 - chunkX - sizeX
                chunkX = temp
            }
            Rotation.SOUTH -> {
                chunkX = 8 - chunkX - sizeX
                chunkY = 8 - chunkY - sizeY
            }
            else -> {}
        }
        for (h in room.hotspots) {
            if ((h.chunkX == chunkX || h.chunkX2 == chunkX) && (h.chunkY == chunkY || h.chunkY2 == chunkY) && h.hotspot.getObjectId(style) == obj.id) {
                return h
            }
        }
        return null
    }

    /**
     * Checks if a room exists on the given location.
     * @param z The plane.
     * @param roomX The room x-coordinate.
     * @param roomY The room y-coordinate.
     * @return `True` if so.
     */
    fun hasRoomAt(z: Int, roomX: Int, roomY: Int): Boolean {
        val room = rooms[roomX][roomY][z]
        return room != null
    }

    val roomAmount: Int
        get() {
            var count = 0
            for (z in 0 until HOUSE_LEVELS) {
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        val r = rooms[x][y][z]
                        if (r != null) {
                            count++
                        }
                    }
                }
            }
            return count
        }

    /**
     * Gets the amount of portals available.
     * @return The amount of portals.
     */
    fun getPortalAmount(): Int {
        var count = 0
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                val room = rooms[x][y][0]
                if (room != null && (room.properties == RoomProperties.GARDEN || room.properties == RoomProperties.FORMAL_GARDEN) && room.hotspots[0].decorationIndex == 0) {
                    count++
                }
            }
        }
        return count
    }

    /**
     * Gets the current house boundaries.
     * @return The boundaries.
     */
    fun getBoundaries(): Rectangle {
        var startX = 99
        var startY = 99
        var endX = 0
        var endY = 0
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                if (rooms[x][y][0] != null) {
                    if (x < startX) startX = x
                    if (y < startY) startY = y
                    if (x > endX) endX = x
                    if (y > endY) endY = y
                }
            }
        }
        return Rectangle(startX, startY, (endX - startX) + 1, (endY - startY) + 1)
    }

    /**
     * Gets the maximum dimension for the house boundaries.
     * @param player The player.
     * @return The dimension value (value X value = dimension)
     */
    fun getMaximumDimension(player: Player): Int {
        val level = player.getSkills().getStaticLevel(Skills.CONSTRUCTION)
        if (level >= 60) {
            return 7
        }
        if (level >= 45) {
            return 6
        }
        if (level >= 30) {
            return 5
        }
        if (level >= 15) {
            return 4
        }
        return 3
    }

    /**
     * Gets the maximum amount of rooms available for the player.
     * @param player The player.
     * @return The maximum amount of rooms.
     */
    fun getMaximumRooms(player: Player): Int {
        val level = player.getSkills().getStaticLevel(Skills.CONSTRUCTION)
        if (level >= 99) return 30
        if (level >= 96) return 29
        if (level >= 92) return 28
        if (level >= 86) return 27
        if (level >= 80) return 26
        if (level >= 74) return 25
        if (level >= 68) return 24
        if (level >= 62) return 23
        if (level >= 56) return 22
        if (level >= 50) return 21
        return 20
    }

    /**
     * Checks if the player is in his own house (or dungeon).
     * @param player The player.
     * @return `True` if so.
     */
    fun isInHouse(player: Player): Boolean {
        return isLoaded() && (player.location.region === houseRegion || player.location.region === dungeonRegion)
    }

    /**
     * Checks if the house region was constructed and active.
     * @return `True` if an active region for the house exists.
     */
    fun isLoaded(): Boolean {
        val loaded = houseRegion?.isActive == true
        if (loaded && hasDungeon) {
            return dungeonRegion?.isActive == true
        }
        return loaded
    }

    /**
     * Gets the hasHouse.
     * @return The hasHouse.
     */
    fun hasHouse(): Boolean {
        return location != HouseLocation.NOWHERE
    }

    companion object {
        val POH_ENTRY = "poh_entry"

        /**
         * Leaves this house through the portal.
         * @param player The player leaving.
         */
        @JvmStatic
        fun leave(player: Player) {
            val house = player.getAttribute("poh_entry", player.houseManager)
            if (house.houseRegion == null) {
                return
            }
            if (house.isInHouse(player)) {
                player.animate(Animation.RESET)
                player.properties.teleportLocation = house.location.exitLocation
            }
        }

        /**
         * Executes a fake teleport in order to send the client more than one plane.
         */
        fun fakeTeleport(player: Player, loc: Location) {
            player.properties.teleportLocation = loc
            player.walkingQueue.updateTeleport()
            player.minimalPositionUpdate(true)
            MapChunkRenderer.render(player)
            player.reset()
        }
    }
}
