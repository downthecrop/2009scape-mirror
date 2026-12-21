package content.global.skill.construction

import content.global.skill.construction.BuildingUtils.getAvailableRotations
import content.global.skill.construction.BuildingUtils.isDoorHotspot
import content.global.skill.construction.Room.Companion.create
import core.api.getAttribute
import core.api.getStatLevel
import core.api.inInventory
import core.api.removeItem
import core.game.dialogue.DialogueLabeller
import core.game.dialogue.DialogueOption
import core.game.node.entity.player.Player
import core.game.node.entity.skill.Skills
import core.game.node.item.Item
import core.game.node.scenery.Layer
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder.add
import core.game.node.scenery.SceneryBuilder.remove
import core.game.world.map.RegionChunk.Companion.getRotatedPosition
import core.game.world.map.Rotation
import core.game.world.map.Rotation.Companion.addRotation
import org.rs09.consts.Items

/**
 * Handles the building a room dialogue.
 */
class BuildRoomDialog(var props: RoomProperties): DialogueLabeller() {
    /** The door hotspot. */
    private var door: Scenery? = null
    /** The direction. */
    private var directions: MutableList<Rotation> = mutableListOf()
    /** The room exits. */
    private lateinit var exits: BooleanArray
    /** The rotation index. */
    private var index = 0
    /** The boundaries of the room to build. */
    private val boundaries: MutableList<Scenery?> = ArrayList(20)
    /** The room we're building. */
    private lateinit var room: Room
    /** The room x-coordinate. */
    private var roomX = 0
    /**  The room y-coordinate. */
    private var roomY = 0
    /** The room z-coordinate (2 for dungeon). */
    private var roomZ = 0

    override fun addConversation() {
        exec { player, _ ->
            if (getStatLevel(player, Skills.CONSTRUCTION) < props.level) {
                loadLabel(player, "level")
                return@exec // abort exec block here already (loadLabel only records a label, it doesn't magically stop the function flow)
            }
            if (!inInventory(player, Items.COINS_995, props.cost)) {
                loadLabel(player, "money")
                return@exec
            }
            door = getAttribute(player, ConstructionInterface.ATTRIBUTE_HOTSPOT_OBJ, null)
            val pos = BuildingUtils.getRoomPosition(player, door!!)
            roomX = pos[0]
            roomY = pos[1]
            if (!inBounds(player)) {
                loadLabel(player, "too large")
                return@exec
            }
            roomZ = if (player.location.region === player.houseManager.dungeonRegion) 2 else player.location.z
            if (roomZ == 1) {
                val r = player.houseManager.rooms[roomX][roomY][0]
                if (r?.properties?.isLand != false) {
                    loadLabel(player, "no support")
                    return@exec
                }
                props = when (props) {
                    RoomProperties.SKILL_HALL -> RoomProperties.SKILL_HALL_2
                    RoomProperties.QUEST_HALL -> RoomProperties.QUEST_HALL_2
                    else -> props
                }
            }
            if (player.location.region === player.houseManager.dungeonRegion) {
                if (props.isLand) {
                    loadLabel(player, "not dungeon")
                    return@exec
                }
            } else {
                if (props.isDungeon) {
                    loadLabel(player, "only dungeon")
                    return@exec
                }
                if (props.isLand && roomZ != 0) {
                    loadLabel(player, "garden on ground")
                    return@exec
                }
            }
            room = create(player, props)
            exits = room.exits
            index = 0
            directions = getAvailableRotations(player, exits, roomZ, roomX, roomY)
            if (directions.isEmpty()) {
                loadLabel(player, "no space")
                return@exec
            }
            loadLabel(player, "draw room")
        }
        label("draw room")
            exec { player, _ -> drawGhostRoom(player) }
            afterClose { _ ->
                boundaries.forEach { remove(it) }
                boundaries.clear()
            }
            options(
                DialogueOption("clockwise", "Rotate clockwise", skipPlayer = true),
                DialogueOption("anticlockwise", "Rotate anticlockwise", skipPlayer = true),
                DialogueOption("build", "Build", skipPlayer = true),
                DialogueOption("cleanup", "Cancel", skipPlayer = true))
        label("clockwise")
            exec { player, _ -> rotate(player, 1) }
        label("anticlockwise")
            exec { player, _ -> rotate(player, -1) }
        label("build")
            exec { player, _ ->
                if (removeItem(player, Item(Items.COINS_995, room.properties.cost))) {
                    room.rotation = directions[index]
                    BuildingUtils.buildRoom(player, room, roomZ, roomX, roomY, true)
                    loadLabel(player, "nowhere")
                }
            }
        label("level")
            line("You need a Construction level of ${props.level} to buy this room.")
            goto("nowhere")
        label("money")
            line("You need ${props.cost} coins to buy this room.")
            goto("nowhere")
        label("too large")
            line("Your house is too large.") // TODO: correct message
            goto("nowhere")
        label("no support")
            line("You can't build a room here, you need a room to build on.")
            goto("nowhere")
        label("not dungeon")
            line("You can't build this room inside your dungeon.")
            goto("nowhere")
        label("only dungeon")
            line("You can only build this room in your dungeon.")
            goto("nowhere")
        label("garden on ground")
            line("A garden can only be on ground floor.")
            goto("nowhere")
        label("no space")
            line("There's no space to build this room.")
            goto("nowhere")
    }

    /**
     * Checks if the room to be built is in the available boundaries of the house.
     * @return The boundaries.
     */
    private fun inBounds(player: Player): Boolean {
        val bounds = player.houseManager.getBoundaries()
        val max = player.houseManager.getMaximumDimension(player)
        if ((roomX < bounds.x || roomX >= bounds.x + bounds.width) && bounds.width >= max) {
            return false
        }
        if ((roomY < bounds.y || roomY >= bounds.y + bounds.height) && bounds.height >= max) {
            return false
        }
        return true
    }

    /**
     * Rotates the room.
     * @param direction whether we're rotating clockwise (+1) or counterclockwise (-1).
     */
    private fun rotate(player: Player, direction: Int) {
        index += direction
        if (index < 0) {
            index = directions.size - 1
        } else if (index >= directions.size) {
            index = 0
        }
        room.rotation = directions[index]
        loadLabel(player, "draw room")
    }

    /**
     * Draws the current boundaries of the room to build.
     */
    private fun drawGhostRoom(player: Player) {
        for (obj in boundaries) {
            remove(obj)
        }
        boundaries.clear()
        val rotation = directions[index]
        val base = player.location.region.baseLocation.transform(roomX shl 3, roomY shl 3, player.location.z)
        for (obj in room.hotspotTemplate.objects) {
            if (obj.definition.hasAction("build")) {
                if (obj.layer == Layer.WALL && !isDoorHotspot(obj)) {
                    continue
                }
                val pos = getRotatedPosition(obj.location.chunkOffsetX, obj.location.chunkOffsetY, obj.definition.getSizeX(), obj.definition.getSizeY(), obj.rotation, rotation)
                val obj = Scenery(obj.id, base.transform(pos[0], pos[1], 0), obj.type, addRotation(obj.rotation, rotation.ordinal))
                boundaries.add(add(obj))
            }
        }
    }
}