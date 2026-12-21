package core.game.world.map

import core.api.log
import core.cache.Cache
import core.game.node.Node
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.music.MusicZone
import core.game.node.scenery.Scenery
import core.game.node.scenery.SceneryBuilder
import core.game.system.communication.CommunicationInfo
import core.game.system.config.XteaParser.Companion.getRegionXTEA
import core.game.system.task.Pulse
import core.game.world.GameWorld.Pulser
import core.game.world.map.Location.Companion.create
import core.game.world.map.RegionManager.getObject
import core.game.world.map.build.DynamicRegion
import core.game.world.map.build.LandscapeParser.parse
import core.game.world.map.build.MapscapeParser.clipMapscape
import core.game.world.map.build.MapscapeParser.parse
import core.game.world.map.zone.RegionZone
import core.game.world.repository.Repository.addRenderableNPC
import core.tools.Log
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit

/**
 * Represents a region.
 */
open class Region(val x: Int, val y: Int) {
    /**
     * The chunks in this region.
     */
    var chunks: Array<Array<Array<RegionChunk?>>> = Array(RegionChunk.SIZE) { Array(RegionChunk.SIZE) { arrayOfNulls(PLANES) } }
        protected set

    /**
     * The activity pulse.
     */
    private val activityPulse: Pulse

    /**
     * The region zones lying in this region.
     */
    val regionZones: MutableList<RegionZone?> = ArrayList(20)

    /**
     * The region-wide music track ID for this region.
     */
    var music: Int = -1

    /**
     * Any tile-specific music zones lying in this region.
     */
    val musicZones: MutableList<MusicZone?> = ArrayList(20)

    /**
     * Keeps track of players and time in region for tolerance purposes
     */
    val tolerances: HashMap<String?, Long?> = HashMap()

    /**
     * If the region is active.
     */
    var isActive: Boolean = false

    /**
     * If the region has flags.
     */
    var isHasFlags: Boolean = false
        private set

    /**
     * If the region has been loaded.
     */
    var isLoaded: Boolean = false

    /**
     * The players viewing this region.
     */
    val viewingPlayers: MutableList<String?> = ArrayList()

    /**
     * If the region can be edited.
     */
    var build = false

    /**
     * Any scenery overrides for this region
     */
    val addSceneries: ArrayList<Scenery> = ArrayList()
    val removeSceneries: ArrayList<Scenery> = ArrayList()

    /**
     * Constructs a new `Region` `Object`.
     * @param x The x-coordinate of the region.
     * @param y The y-coordinate of the region.
     */
    init {
        val swCorner = this.baseLocation
        var x = 0
        while (x < SIZE / RegionChunk.SIZE) {
            var y = 0
            while (y < SIZE / RegionChunk.SIZE) {
                for (z in 0 until PLANES) {
                    val loc = swCorner.transform(x * SIZE / RegionChunk.SIZE, y * SIZE / RegionChunk.SIZE, z)
                    chunks[x][y][z] = RegionChunk(loc, Rotation.NORTH)
                }
                y++
            }
            x++
        }
        this.activityPulse = object : Pulse(50) {
            override fun pulse(): Boolean {
                flagInactive()
                return true
            }
        }
        activityPulse.stop()
    }

    val baseLocation: Location
        get() = create(x shl 6, y shl 6, 0)

    /**
     * Adds a region zone to this region.
     * @param zone The region zone.
     */
    fun add(zone: RegionZone?) {
        regionZones.add(zone)
        updateLocations()
    }

    /**
     * Removes a region zone from this region.
     * @param zone The region zone.
     */
    fun remove(zone: RegionZone?) {
        regionZones.remove(zone)
        updateLocations()
    }

    /**
     * Propagates entity location updates after a zone change
     */
    fun updateLocations() {
        for (x in 0 until SIZE / RegionChunk.SIZE) {
            for (y in 0 until SIZE / RegionChunk.SIZE) {
                for (z in 0 until PLANES) {
                    for (npc in chunks[x][y][z]!!.npcs) {
                        npc.zoneMonitor.updateLocation(npc.location)
                    }
                    for (player in chunks[x][y][z]!!.players) {
                        player.zoneMonitor.updateLocation(player.location)
                    }
                }
            }
        }
    }

    /**
     * Checks if player is tolerated by enemies in this region
     */
    fun isTolerated(player: Player): Boolean {
        return System.currentTimeMillis() - tolerances.getOrDefault(player.getName(), System.currentTimeMillis())!! > TimeUnit.MINUTES.toMillis(10)
    }

    /**
     * Checks if the region is inactive, if so it will start the inactivity flagging.
     * @return `True` if the region is inactive.
     */
    fun checkInactive(): Boolean {
        return isInactive(true)
    }

    /**
     * Checks if the region is inactive.
     * @param runPulse If the pulse for flagging the region as inactive should be run.
     * @return `True` if so.
     */
    fun isInactive(runPulse: Boolean): Boolean {
        if (this.isViewed) {
            return false
        }
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                for (z in 0 until PLANES) {
                    if (!chunks[x][y][z]!!.players.isEmpty()) {
                        return false
                    }
                }
            }
        }
        if (runPulse) {
            if (!activityPulse.isRunning) {
                activityPulse.restart()
                activityPulse.start()
                Pulser.submit(activityPulse)
            }
        }
        return true
    }

    /**
     * Flags the region as active.
     */
    fun flagActive() {
        activityPulse.stop()
        if (!this.isActive) {
            this.isActive = true
            load(this)
            for (x in 0 until RegionChunk.SIZE) {
                for (y in 0 until RegionChunk.SIZE) {
                    for (z in 0 until PLANES) {
                        for (npc in chunks[x][y][z]!!.npcs) {
                            if (npc.isActive) {
                                addRenderableNPC(npc)
                            }
                        }
                    }
                }
            }
        }
    }

    open fun flagInactive(force: Boolean): Boolean {
        if (unload(force)) {
            isActive = false
            return true
        } else {
            return false
        }
    }

    /**
     * Flags the region as inactive.
     */
    fun flagInactive(): Boolean {
        return flagInactive(false)
    }

    /**
     * Unloads the region.
     */
    fun unload(force: Boolean): Boolean {
        if (!force) {
            if (isViewed) {
                flagActive()
                return false
            }
            for (x in 0 until RegionChunk.SIZE) {
                for (y in 0 until RegionChunk.SIZE) {
                    for (z in 0 until PLANES) {
                        val chunk = chunks[x][y][z]!!
                        if (chunk.players.isNotEmpty()) {
                            log(CommunicationInfo::class.java, Log.ERR, "Players in region but not registered as viewers (region id $id; ${chunk.players.size} players on a chunk)")
                            flagActive()
                            return false
                        }
                    }
                }
            }
        }
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                for (z in 0 until PLANES) {
                    if (this !is DynamicRegion) {
                        val npcs = ArrayList<NPC>(chunks[x][y][z]!!.npcs)
                        for (npc in npcs) {
                            npc.onRegionInactivity()
                        }
                    }
                    chunks[x][y][z]!!.clear()
                }
            }
        }
        isLoaded = false
        activityPulse.stop()
        return true
    }

    val isViewed: Boolean
        /**
         * Checks if the region is being viewed by a player.
         * @return `True` if so.
         */
        get() {
            synchronized(this) {
                return !viewingPlayers.isEmpty()
            }
        }

    /**
     * Increments the view amount.
     * @param playerName The name of the player viewing the region.
     * @return The view amount after incrementing.
     */
    fun incrementViewAmount(playerName: String?): Int {
        synchronized(this) {
            if (!viewingPlayers.contains(playerName)) {
                viewingPlayers.add(playerName)
            }
            return viewingPlayers.size
        }
    }

    /**
     * Decrements the amount of viewers.
     * @param playerName The name of the player not viewing the region.
     * @return The view amount after decrementing.
     */
    fun decrementViewAmount(playerName: String?): Int {
        synchronized(this) {
            viewingPlayers.remove(playerName)
            return viewingPlayers.size
        }
    }

    val id: Int
        get() = x shl 8 or y

    open val regionId: Int
        get() = this.id

    /**
     * Sets the region timeout duration.
     * @param ticks The amount of ticks before the region is flagged as inactive.
     */
    fun setRegionTimeOut(ticks: Int) {
        activityPulse.delay = ticks
    }

    fun assembleObjectList(z: Int): MutableList<Scenery> {
        val list = ArrayList<Scenery>()
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                val chunk = chunks[x][y][z]
                list.addAll(chunk!!.objects)
            }
        }
        return list
    }

    fun assembleNpcList(z: Int): MutableList<NPC> {
        val list = ArrayList<NPC>()
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                val chunk = chunks[x][y][z]
                list.addAll(chunk!!.npcs)
            }
        }
        return list
    }

    fun assemblePlayerList(z: Int): MutableList<Player> {
        val list = ArrayList<Player>()
        for (x in 0 until RegionChunk.SIZE) {
            for (y in 0 until RegionChunk.SIZE) {
                val chunk = chunks[x][y][z]
                list.addAll(chunk!!.players)
            }
        }
        return list
    }

    fun assembleNodeList(z: Int): MutableList<Node> {
        val list = ArrayList<Node>(assembleObjectList(z))
        list.addAll(assemblePlayerList(z))
        list.addAll(assembleNpcList(z))
        return list
    }

    companion object {
        /**
         * The number of tiles per region.
         */
        const val SIZE: Int = 64

        /**
         * The number of z levels per x,y coordinate.
         */
        const val PLANES: Int = 4

        /**
         * Loads the flags for a region.
         * @param r The region.
         */
        @JvmStatic
        @JvmOverloads
        fun load(r: Region, build: Boolean = r.build) {
            try {
                if (r.isLoaded && r.build == build) {
                    return
                }
                r.build = build
                val dynamic = r is DynamicRegion
                val regionId = if (dynamic) (r as DynamicRegion).regionId else r.id
                val regionX = regionId shr 8 and 0xFF
                val regionY = regionId and 0xFF
                val mapscapeId = Cache.getIndexes()[5].getArchiveId("m${regionX}_${regionY}")
                if (mapscapeId < 0 && !dynamic) { // dynamic regions must still run clipMapscape
                    r.isLoaded = true
                    return
                }

                val mapscapeData = Array<Array<ByteArray?>?>(PLANES) { Array(SIZE) { ByteArray(SIZE) } }
                for (x in 0 until RegionChunk.SIZE) {
                    for (y in 0 until RegionChunk.SIZE) {
                        for (z in 0 until PLANES) {
                            r.chunks[x][y][z]!!.clippingFlags.landscape = Array(RegionChunk.SIZE) { BooleanArray(RegionChunk.SIZE) }
                        }
                    }
                }
                if (mapscapeId > -1) {
                    val mapscape = ByteBuffer.wrap(Cache.getIndexes()[5].cacheFile.getContainerUnpackedData(mapscapeId))
                    parse(r, mapscapeData, mapscape)
                }
                r.isHasFlags = dynamic
                r.isLoaded = true
                val landscapeId = Cache.getIndexes()[5].getArchiveId("l" + regionX + "_" + regionY)
                if (landscapeId > -1) {
                    val landscape = Cache.getIndexes()[5].getFileData(landscapeId, 0, getRegionXTEA(regionId))
                    if (landscape == null || landscape.size < 4) {
                        return
                    }
                    r.isHasFlags = true
                    try {
                        parse(r, r.chunks, mapscapeData, ByteBuffer.wrap(landscape))
                    } catch (t: Throwable) {
                        Throwable("Failed parsing region $regionId!", t).printStackTrace()
                    }
                }
                clipMapscape(r, r.chunks, mapscapeData)
                for (`object` in r.removeSceneries) {
                    // Get the actual object, not the instance that's kept in the removeScenery array
                    val loc = `object`.location
                    val realObject = getObject(loc.x, loc.y, loc.z, `object`.id, `object`.layer)
                    if (realObject != null) {
                        SceneryBuilder.remove(realObject)
                    }
                }
                for (`object` in r.addSceneries) {
                    SceneryBuilder.add(`object`)
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
        }
    }

    fun countObjects() = chunks.sumOf { x -> x.sumOf { y -> y.sumOf { z -> z?.referenceObjects?.size ?: 0 } } }
}
