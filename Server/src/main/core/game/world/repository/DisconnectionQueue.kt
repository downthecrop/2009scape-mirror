package core.game.world.repository

import core.api.exceptionToString
import core.api.log
import core.game.node.entity.player.Player
import core.game.node.entity.player.info.login.PlayerParser
import core.game.system.task.TaskExecutor
import core.game.world.GameWorld
import core.tools.Log
import core.tools.secondsToTicks

/**
 * Handles disconnecting players queuing.
 * @author Emperor
 */
class DisconnectionQueue {
    /**A
     * The pending disconnections queue.
     */
    private val queue = HashMap<String, DisconnectionEntry?>()
    private val queueTimers = HashMap<String, Int>()

    /**
     * Updates all entries.
     */
    fun update() {
        if (queue.isEmpty() || GameWorld.ticks % 3 != 0) {
            return
        }
        //make a copy of current entries as to avoid concurrency exceptions
        val entries = ArrayList(queue.entries)

        //loop through entries and disconnect each
        entries.forEach {
            if(finish(it.value,false)) queue.remove(it.key)
            else {
                //Make sure there's no room for the disconnection queue to stroke out and leave someone logged in for 10 years.
                queueTimers[it.key] = (queueTimers[it.key] ?: 0) + 3
                val isValidAFKLogout = it.value?.player?.isAfkLogout == true
                val seconds = if (isValidAFKLogout) 30 else 5 * 60 //30 seconds for AFK logout, 5 minutes for normal logout
                val ticksNeeded = secondsToTicks(seconds)
                if ((queueTimers[it.key] ?: Int.MAX_VALUE) >= ticksNeeded) {
                    log(this::class.java, Log.WARN, "Force-clearing ${it.key} after $seconds seconds of being in the disconnection queue!")
                    finish(it.value, true)
                    remove(it.key)
                }
            }
        }
    }


    fun isEmpty(): Boolean{
        return queue.isEmpty()
    }

    /**
     * Finishes a disconnection.
     * @param entry The entry.
     * @param force If finalization should be forced.
     */
    private fun finish(entry: DisconnectionEntry?, force: Boolean): Boolean {
        val player = entry!!.player
        if (!force && !player.allowRemoval()) {
            return false
        }
        player.packetDispatch.sendLogout()
        val cleared = finishClearSafely(player)
        // A player whose logout cleanup failed is not saved, so that they keep their last autosave (see GameWorld.pulse)
        // rather than having a part-way cleanup persisted (e.g. not moved out of a minigame or instance)
        val shouldSave = cleared && !player.isArtificial
        if (!cleared && !player.isArtificial) {
            log(this::class.java, Log.ERR, "Not saving ${player.name}, as their logout cleanup failed (see above); their last autosave will be kept.")
        }
        if (shouldSave) {
            // Save before removing the player, as removing them lets them log in again, which would load their save file
            save(player)
        }
        Repository.removePlayer(player)
        try {
            if(player.communication.clan != null)
                player.communication.clan.leave(player, false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (player.isArtificial) {
            return true
        }
        log(this::class.java, Log.INFO, "Player cleared. Removed ${player.details.username}.")
        return true
    }

    /**
     * Runs [Player.finishClear], logging rather than propagating any failure (including [Error]s), so that the player is still removed,
     * and so that one bad logout cannot abort the rest of the queue, the game tick, or the update thread.
     * @param player The player.
     * @return `true` if the player's logout cleanup completed, `false` if it failed, in which case the player must not be saved.
     */
    private fun finishClearSafely(player: Player): Boolean {
        return try {
            player.finishClear()
        } catch (t: Throwable) {
            log(this::class.java, Log.ERR, "Error while clearing ${player.name} during logout:\n${exceptionToString(t)}")
            false
        }
    }

    /**
     * Gets a queued player.
     * @param name The player name.
     * @return The player instance.
     */
    operator fun get(name: String?): Player? {
        val entry = queue[name]
        return entry?.player
    }

    /**
     * Clears the queue.
     */
    fun clear() {
        for (entry in queue.values.toTypedArray()) {
            finish(entry, true)
        }
        queue.clear()
    }

    @JvmOverloads
    fun add(player: Player, clear: Boolean = false) {
        if(queue[player.name] != null) return
        queue[player.name] = DisconnectionEntry(player, clear)
        log(this::class.java, Log.INFO, "Queueing ${player.name} for disconnection.")
    }

    operator fun contains(name: String?): Boolean {
        return queue.containsKey(name)
    }

    fun remove(name: String?) {
        queue.remove(name)
        queueTimers.remove(name)
    }

    internal data class DisconnectionEntry(val player: Player, var isClear: Boolean)

    /**
     * Saves the player.
     * @param player The player to be saved.
     */
    fun save(player: Player): Boolean {
        try {
            PlayerParser.saveImmediately(player)
        } catch (t: Throwable) {
            t.printStackTrace()
        }
        return false
    }
}
