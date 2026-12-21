package core.game.node.scenery

import core.api.setVarbit
import core.api.setVarp
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.DestinationFlag
import core.game.interaction.InteractPlugin
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Layer.Companion.getLayer
import core.game.world.map.Direction
import core.game.world.map.Location
import core.game.world.map.Rotation

/** Represents a scenery. */
class Scenery @JvmOverloads constructor(id: Int, location: Location?, type: Int = 10, rotation: Rotation = Rotation.NORTH): Node(SceneryDefinition.forId(id).name, location) {
    /** The object id. */
    private val id: Int
    /** Object's type. */
    val type: Int
    /** The rotation. */
    var rotation: Rotation
    /** The charge of this object. */
    var charge: Int = 1000
    /** The child objects. */
    val children: List<Scenery>?
    /** The scenery wrapper (used for object configurations). */
    var wrapper: Scenery = this
        private set
    /** Convenience fields. Don't consume any memory. */
    val definition: SceneryDefinition get() = SceneryDefinition.forId(id)
    val layer: Layer get() = getLayer(type)

    init {
        var type = type
        var rotation = rotation
        if (id < 1) {
            type = 22
        }
        super.destinationFlag = DestinationFlag.OBJECT
        super.direction = Direction.get(rotation)
        super.interactPlugin = InteractPlugin(this)
        this.rotation = rotation
        this.id = id
        this.location = location
        this.type = type
        val definition = this.definition
        super.size = definition.sizeX
        if (definition.childrenIds != null && definition.childrenIds.size > 0) {
            this.children = definition.childrenIds.map {
                val c = transform(it)
                c.wrapper = this
                return@map c
            }
        } else {
            this.children = null
        }
    }

    /** Gets the sizeX from the scenery definition. */
    fun getSizeX(): Int {
        val def = definition
        if (Rotation.isOdd(rotation)) {
            return def.sizeY
        }
        return def.sizeX
    }

    /** Gets the sizeY from the scenery definition. */
    fun getSizeY(): Int {
        val def = definition
        if (Rotation.isOdd(rotation)) {
            return def.sizeX
        }
        return def.sizeY
    }

    /**
     * Gets the child object shown for the current player.
     * @param player The player.
     * @return The child object.
     */
    fun getChild(player: Player?): Scenery {
        if (children != null) {
            val def = definition.getChildObject(player)
            for (child in children) {
                if (child.id == def.id) {
                    return child
                }
            }
        }
        return this
    }

    /**
     * Sets the child object index.
     * @param player The player.
     * @param index The child object.
     */
    fun setChildIndex(player: Player, index: Int) {
        var def = definition
        if (children == null) {
            def = wrapper.definition
        }
        if (def.varbitID > -1) {
            val config = def.getConfigFile()
            if (config != null) {
                setVarbit(player, def.varbitID, index)
            }
        } else if (def.configId > -1) {
            setVarp(player, def.configId, index)
        }
    }

    /**
     * Gets a transformed object of this object.
     * @param id The new object id.
     * @return The constructed scenery.
     */
    fun transform(id: Int): Scenery {
        return Scenery(id, location, type, rotation)
    }

    /**
     * Gets a transformed object of this object.
     * @param id The new object id.
     * @param rotation The new rotation.
     * @param location The new location.
     * @return The constructed scenery.
     */
    fun transform(id: Int, rotation: Rotation, location: Location?): Scenery {
        return Scenery(id, location, type, rotation)
    }

    override fun getId(): Int {
        return id
    }

    override fun getCenterLocation(): Location {
        return location.transform(getSizeX() shr 1, getSizeY() shr 1, 0)
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Scenery) {
            return false
        }
        return other.id == id && other.location.equals(location) && rotation == other.rotation && other.type == type
    }

    override fun toString(): String {
        return "[Scenery $id, $location, type=$type, rot=$rotation]"
    }

    val occupiedTiles: MutableList<Location?> get() {
        val occupied: MutableList<Location?> = ArrayList()
        occupied.add(location)
        val sizeX = getSizeX()
        val sizeY = getSizeY()
        val sub = rotation.ordinal >= 2
        if (sizeX > 1) {
            for (i in 1 until sizeX) {
                val modifier = if (sub) -i else i
                occupied.add(location.transform(modifier, 0, 0))
            }
        }
        if (sizeY > 1) {
            for (i in 1 until sizeY) {
                val modifier = if (sub) -i else i
                occupied.add(location.transform(0, modifier, 0))
            }
        }
        return occupied
    }

    fun toMiniScenery(): MiniScenery {
        return MiniScenery(id, location.chunkOffsetX, location.chunkOffsetY, type, rotation)
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + location.hashCode()
        result = 31 * result + type
        result = 31 * result + rotation.ordinal
        return result
    }
}