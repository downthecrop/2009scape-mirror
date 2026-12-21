package core.game.world.update.flag

import core.game.node.item.GroundItem
import core.game.node.scenery.MiniScenery
import core.game.world.map.Location
import core.game.world.map.RegionChunk
import core.game.world.update.MapChunkRenderer

/** A class holding a player's updating flags. */
class PlayerFlags  {
    /** If the scene graph has been updated during this tick. */
    var isUpdateSceneGraph: Boolean = false

    /** The location the player was standing on when last scene graph update occurred. */
    var lastSceneGraph: Location? = null

    /** The last viewport. */
    var lastViewport: Array<Array<RegionChunk?>> = Array(MapChunkRenderer.BUILD_AREA_SIZE) { arrayOfNulls(MapChunkRenderer.BUILD_AREA_SIZE) }

    /** The recorded views. */
    var viewRecords: MutableMap<RegionChunk, ViewRecord> = mutableMapOf()
}

/** A class for recording the view information that a player received for a given chunk. */
class ViewRecord(val objects: List<MiniScenery> = listOf(), val items: List<GroundItem> = listOf())