package content.global.skill.construction

import content.global.skill.construction.BuildingUtils.isDoorHotspot
import content.global.skill.construction.BuildingUtils.updateRugsInStairsRoom
import core.api.addScenery
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder.remove
import core.game.node.scenery.SceneryBuilder.replace
import core.game.world.map.Region.Companion.load
import core.game.world.map.RegionChunk
import core.game.world.map.RegionChunk.Companion.getRotatedPosition
import core.game.world.map.RegionManager.forId
import core.game.world.map.Rotation

/**
 * Represents a room.
 */
class Room(var properties: RoomProperties) {
    /** The template chunk used for terrain (what the dynamic scene copies). */
    lateinit var chunkTemplate: RegionChunk
        private set
    /** The template chunk that holds this room's objects/hotspots. Usually the same as 'chunk'. */
    lateinit var hotspotTemplate: RegionChunk
        private set
    /** The realized (not template) room's build hotspots. */
    lateinit var hotspots: Array<Hotspot>
        private set
    /** The current rotation of the room. */
	var rotation: Rotation = Rotation.NORTH

    /**
     * Configures the room.
     */
    fun configure(style: HousingStyle) {
        hotspots = properties.hotspots.map { it.copy() }.toTypedArray()
        decorate(style)
    }

    /**
     * Redecorates the room.
     * @param style The house style.
     */
    fun decorate(style: HousingStyle) {
        val region = forId(style.regionId)
        load(region, true)
        chunkTemplate = region.chunks[properties.terrainChunkX][properties.terrainChunkY][style.plane]!!
        hotspotTemplate = region.chunks[properties.chunkX][properties.chunkY][style.plane]!!
    }

    /**
     * Gets the hotspot object for the given hotspot type.
     * @param hotspot The hotspot type.
     * @return The hotspot.
     */
    fun getHotspot(hotspot: BuildHotspot?): Hotspot? {
        for (h in hotspots) {
            if (h.hotspot == hotspot) {
                return h
            }
        }
        return null
    }

    /**
     * Checks if the building hotspot has been built.
     * @param hotspot The building hotspot.
     * @return `True` if so.
     */
    fun isBuilt(hotspot: BuildHotspot?): Boolean {
        val h = getHotspot(hotspot) ?: return false
        return h.decorationIndex > -1
    }

    /**
     * Loads all the decorations.
     * @param housePlane The plane.
     * @param chunk The chunk used in the dynamic region.
     */
    fun loadDecorations(housePlane: Int, chunk: RegionChunk, house: HouseManager) {
        // Swap out hotspots if they need to come from a different source chunk due to terrain problems with SKILL_HALL_2
        if (hotspotTemplate !== this.chunkTemplate) {
            chunk.objects.toList().forEach { remove(it) }
            hotspotTemplate.objects.forEach {
                val loc = chunk.currentBase.transform(it.location.chunkOffsetX, it.location.chunkOffsetY, 0)
                addScenery(Scenery(it.id, loc, it.type, it.rotation))
            }
        }

        // Rotate the hotspots registry first, and then the chunk
        for (spot in hotspots) {
            val obj = chunk.objects.firstOrNull { it.id == spot.hotspot.getObjectId(house.style) && it.location.chunkOffsetX == spot.chunkX && it.location.chunkOffsetY == spot.chunkY } ?: continue
            val p = getRotatedPosition(spot.chunkX, spot.chunkY, obj.definition.sizeX, obj.definition.sizeY, obj.rotation, rotation)
            spot.currentX = p[0]
            spot.currentY = p[1]
        }
        if (rotation != Rotation.NORTH) {
            chunk.rotate(rotation)
        }

        // Now we can directly match decorations to hotspots
        val objects = chunk.objects.toList()
        for (spot in hotspots) {
            val obj = objects.firstOrNull { it.id == spot.hotspot.getObjectId(house.style) && it.location.chunkOffsetX == spot.currentX && it.location.chunkOffsetY == spot.currentY } ?: continue
            var id = -1
            if (spot.decorationIndex > -1 && spot.decorationIndex < spot.hotspot.decorations.size) {
                id = spot.hotspot.decorations[spot.decorationIndex].getObjectId(house.style)
                if (spot.hotspot.type == BuildHotspotType.CREST) {
                    id = spot.hotspot.decorations[spot.decorationIndex].getCrestAdjustedId(house.style, house.crest)
                    if (id == -1) {
                        spot.decorationIndex = -1
                        continue
                    }
                }
            } else if (obj.id == BuildHotspot.WINDOW.getObjectId(house.style) || (!house.isBuildingMode && obj.id == BuildHotspot.CHAPEL_WINDOW.getObjectId(house.style))) {
                id = house.style.windowStyle.getObjectId(house.style)
            }
            if (id != -1) {
                replace(obj, obj.transform(id))
            }
        }
        if (house.isBuildingMode) {
            if (hotspots.any { it.hotspot.type == BuildHotspotType.STAIRCASE && it.decorationIndex != -1 }) {
                updateRugsInStairsRoom(this, chunk, false)
            }
        } else {
            placeDoors(housePlane, house, chunk)
            removeHotspots(house, chunk)
        }
    }

    /**
     * Removes the building hotspots from the room.
     * @param house The house manager.
     * @param chunk The region chunk used.
     */
    private fun removeHotspots(house: HouseManager, chunk: RegionChunk) {
        for (obj in chunk.objects.toList()) {
            val isBuildHotspot = BuildHotspot.forId(obj.id, house.style) != null
            val isDoorHotspot = isDoorHotspot(obj)
            if (isBuildHotspot || isDoorHotspot) {
                remove(obj)
            }
        }
    }

    /**
     * Replaces the door hotspots with doors, walls, or passageways as needed.
     * @param housePlane The room's plane in house.
     * @param house The house manager.
     * @param chunk The region chunk used.
     */
    private fun placeDoors(housePlane: Int, house: HouseManager, chunk: RegionChunk) {
        val rx = chunk.currentBase.chunkX
        val ry = chunk.currentBase.chunkY
        chunk.objects.toList().forEach {
            if (isDoorHotspot(it)) {
                var edge: Boolean
                var otherRoom: Room?
                when (it.rotation) {
                    Rotation.NORTH -> {
                        edge = rx == 0
                        otherRoom = if (edge) null else house.rooms[rx - 1][ry][housePlane]
                    }
                    Rotation.EAST -> {
                        edge = ry == 7
                        otherRoom = if (edge) null else house.rooms[rx][ry + 1][housePlane]
                    }
                    Rotation.SOUTH -> {
                        edge = rx == 7
                        otherRoom = if (edge) null else house.rooms[rx + 1][ry][housePlane]
                    }
                    Rotation.WEST -> {
                        edge = ry == 0
                        otherRoom = if (edge) null else house.rooms[rx][ry - 1][housePlane]
                    }
                }
                val replaceId = getReplaceId(housePlane, house, this, edge, otherRoom, it)
                if (replaceId != -1) {
                    replace(it, it.transform(replaceId))
                }
            }
        }
    }

    /**
     * Checks if rooms transition between inside<>outside the house and returns the appropriate door replacement.
     * @param housePlane The room's plane in house.
     * @param house The house manager.
     * @param room The room the door is in.
     * @param edge Whether the door is adjacent to an edge.
     * @param otherRoom The room the door is adjacent to.
     * @param obj The door object itself.
     */
    private fun getReplaceId(housePlane: Int, house: HouseManager, room: Room, edge: Boolean, otherRoom: Room?, obj: Scenery): Int {
        val thisOutside = !room.properties.isChamber
        if (edge && thisOutside) {
            // No door or wall
            return -1
        }
        if (!edge) {
            val otherOutside = otherRoom == null || !otherRoom.properties.isChamber
            if (thisOutside == otherOutside) {
                // Free passage, unless the other room has a blind wall here
                if (otherRoom == null) {
                    return -1
                }
                val exit = otherRoom.exits[obj.rotation.ordinal]
                if (exit) {
                    return -1
                }
            }
            if (thisOutside != otherOutside && housePlane == 0) {
                // Door if we are the inside room only
                if (thisOutside) {
                    return -1
                }
                return if (obj.id % 2 != 0) house.style.doorId else house.style.secondDoorId
            }
        }
        return if (room.properties.isDungeon) 13065 else house.style.wallId
    }

    /**
     * The stairs hotspot for this room (or null if no stairs are available).
     * TODO: this should not exist. Instead, grab the hotspot that has the same x,y coordinates as the one you have. But that requires porting StaircasePlugin.java.
     */
    val stairs: Hotspot?
        get() {
            for (h in hotspots) {
                if (h.hotspot.type == BuildHotspotType.STAIRCASE || h.hotspot == BuildHotspot.LADDER || h.hotspot == BuildHotspot.TRAPDOOR || (h.hotspot == BuildHotspot.CENTREPIECE_1 && h.decorationIndex == 5) || (h.hotspot == BuildHotspot.CENTREPIECE_2 && h.decorationIndex == 2)) {
                    return h
                }
            }
            return null
        }

    /**
     * The exit directions
     */
    val exits: BooleanArray
        get() = getExits(rotation)

    /**
     * Gets the exit directions for a given rotation.
     * @return The directions at which you can exit the room (0=east, 1=south, 2=west, 3=north).
     */
    private fun getExits(rotation: Rotation): BooleanArray {
        val exits = properties.getExits()
        if (rotation != chunkTemplate.rotation) {
            val exit = BooleanArray(exits.size)
            val offset = rotation.ordinal - chunkTemplate.rotation.ordinal
            for (i in 0..3) {
                exit[(i + offset) % 4] = exits[i]
            }
            return exit
        }
        return exits
    }

    /**
     * Gets the hotspot for the given coordinates.
     * @param build The build hotspot.
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @return The hotspot.
     */
    fun getHotspot(build: BuildHotspot?, x: Int, y: Int): Hotspot? {
        for (h in hotspots) {
            if (h.currentX == x && h.currentY == y && h.hotspot == build) {
                return h
            }
        }
        return null
    }

    /**
     * Sets the properties.
     * @param properties The properties.
     */
    fun updateProperties(player: Player, properties: RoomProperties) {
        this.properties = properties
        decorate(player.houseManager.style)
        if (hotspots.size != properties.hotspots.size) {
            return
        }
        for (i in hotspots.indices) {
            val h = hotspots[i]
            hotspots[i] = properties.hotspots[i].copy()
            val hs = hotspots[i]
            hs.currentX = h.currentX
            hs.currentY = h.currentY
            hs.decorationIndex = h.decorationIndex
        }
    }

    companion object {
        /**
         * The default room type.
         */
        const val CHAMBER: Int = 0x0

        /**
         * The rooftop room type.
         */
        const val ROOF: Int = 0x1

        /**
         * The dungeon room type.
         */
        const val DUNGEON: Int = 0x2

        /**
         * The dungeon room type.
         */
        const val LAND: Int = 0x4

        /**
         * Creates a new room.
         * @param player The player.
         * @param properties The room properties.
         * @return The room.
         */
		@JvmStatic
		fun create(player: Player, properties: RoomProperties): Room {
            val room = Room(properties)
            room.configure(player.houseManager.style)
            return room
        }
    }
}
