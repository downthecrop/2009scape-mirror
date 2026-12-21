package core.net

import MockSession
import TestUtils
import core.ServerConstants
import core.api.getAttribute
import core.api.removeAttribute
import core.api.setAttribute
import core.game.node.entity.player.info.Rights
import core.game.world.GameWorld
import core.game.world.repository.Repository
import core.game.world.update.UpdateSequence
import core.net.packet.PacketProcessor
import core.net.packet.`in`.Packet
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class SessionClearingTests {
    companion object {
        init { TestUtils.preTestSetup() }
    }
    val COMBAT_TIME_ATTR = "combat-time"
    val FORCED_CLEAR_CLEANUP = "/save:forced-clear-cleanup"
    val OTHER_LOGOUT_LISTENER_RAN = "other-logout-listener-ran"

    @Test
    fun afkLogoutIsClearedWhenClientIgnoresLogoutPacket() {
        val player = TestUtils.getMockPlayer("stale_logout", rights = Rights.REGULAR_PLAYER)
        val session = player.session as MockSession

        try {
            PacketProcessor.enqueue(Packet.TrackingAfkTimeout(player))
            PacketProcessor.processQueue()

            assertTrue(session.receivedPackets.isNotEmpty())
            assertFalse(session.disconnected)
            assertTrue(Repository.disconnectionQueue.contains(player.name))
            assertNotNull(Repository.getPlayerByName(player.name))

            TestUtils.advanceTicks(4)

            assertTrue(session.disconnected)
            assertFalse(Repository.disconnectionQueue.contains(player.name))
            assertFalse(Repository.players.contains(player))
            assertNull(Repository.getPlayerByName(player.name))
            assertNull(Repository.getPlayerByUid(player.details.accountInfo.uid))
        } finally {
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
        }
    }

    @Test
    fun finishClearFailureDoesNotLeavePlayerRegistered() {
        val player = TestUtils.getMockPlayer("failed_finish_clear")
        val session = player.session as MockSession
        player.logoutListeners["test-failure"] = { throw IllegalStateException("simulated logout listener failure") }

        try {
            Repository.disconnectionQueue.add(player)
            TestUtils.advanceTicks(4)

            assertTrue(session.disconnected)
            assertFalse(Repository.disconnectionQueue.contains(player.name))
            assertFalse(Repository.players.contains(player))
            assertNull(Repository.getPlayerByName(player.name))
            assertNull(Repository.getPlayerByUid(player.details.accountInfo.uid))
        } finally {
            player.logoutListeners.clear()
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
        }
    }

    @Test
    fun forcedClearSavesLogoutListenerChanges() {
        val player = TestUtils.getMockPlayer("forced_clear_save")
        val saveFile = File("${ServerConstants.PLAYER_SAVE_PATH}${player.name}.json")
        saveFile.delete()
        player.details.saveParsed = true
        // Keep the player out of the periodic autosave (GameWorld.pulse). It runs in the background, and as test ticks run back to back,
        // an autosave that copied the player before the forced clear could finish after it and overwrite the forced clear's save
        player.isPlaying = false
        // In combat, so allowRemoval() is false and the player has to wait for the forced clear (30 seconds for an AFK logout)
        setAttribute(player, COMBAT_TIME_ATTR, Long.MAX_VALUE)
        player.isAfkLogout = true
        // Stands in for logout cleanup that changes saved state, e.g. moving the player out of a minigame
        player.logoutListeners["test-cleanup"] = { setAttribute(it, "/save:$FORCED_CLEAR_CLEANUP", true) }

        try {
            Repository.disconnectionQueue.add(player)
            TestUtils.advanceTicks(60)

            assertFalse(Repository.players.contains(player))
            assertTrue(saveFile.exists(), "Force-cleared player should be saved")
            assertTrue(saveFile.readText().contains(FORCED_CLEAR_CLEANUP), "Save should include changes made during logout")
        } finally {
            player.logoutListeners.clear()
            removeAttribute(player, COMBAT_TIME_ATTR)
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
            saveFile.delete()
        }
    }

    @Test
    fun forcedClearFailureDoesNotAbortTheTick() {
        val player = TestUtils.getMockPlayer("failed_forced_clear")
        // In combat, so allowRemoval() is false and the player has to wait for the forced clear (30 seconds for an AFK logout)
        setAttribute(player, COMBAT_TIME_ATTR, Long.MAX_VALUE)
        player.isAfkLogout = true
        player.logoutListeners["test-failure"] = { throw IllegalStateException("simulated logout listener failure") }

        try {
            Repository.disconnectionQueue.add(player)
            val ticks = 60
            val startTick = GameWorld.ticks
            TestUtils.advanceTicks(ticks)

            assertEquals(startTick + ticks, GameWorld.ticks, "A failed forced clear should not skip the rest of the tick")
            assertFalse(Repository.disconnectionQueue.contains(player.name))
            assertFalse(Repository.players.contains(player))
            assertNull(Repository.getPlayerByName(player.name))
        } finally {
            player.logoutListeners.clear()
            removeAttribute(player, COMBAT_TIME_ATTR)
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
        }
    }

    @Test
    fun failedLogoutCleanupIsNotSavedButStillRemovesThePlayerFromTheWorld() {
        val player = TestUtils.getMockPlayer("failed_cleanup_nosave")
        val saveFile = File("${ServerConstants.PLAYER_SAVE_PATH}${player.name}.json")
        saveFile.delete()
        player.details.saveParsed = true
        // Keep the player out of the periodic autosave (GameWorld.pulse), which would otherwise write their save file while they wait in the queue,
        // possibly finishing in the background after the forced clear
        player.isPlaying = false
        val chunk = player.location.chunk
        // In combat, so allowRemoval() is false and the player has to wait for the forced clear, which saves synchronously
        setAttribute(player, COMBAT_TIME_ATTR, Long.MAX_VALUE)
        player.isAfkLogout = true
        player.logoutListeners["test-failure"] = { throw IllegalStateException("simulated logout listener failure") }
        player.logoutListeners["test-other"] = { setAttribute(it, OTHER_LOGOUT_LISTENER_RAN, true) }

        try {
            Repository.disconnectionQueue.add(player)
            TestUtils.advanceTicks(60)

            assertFalse(Repository.disconnectionQueue.contains(player.name))
            assertFalse(Repository.players.contains(player))
            assertFalse(saveFile.exists(), "A player whose logout cleanup failed should not be saved")
            assertTrue(getAttribute(player, OTHER_LOGOUT_LISTENER_RAN, false), "Other logout listeners should still run")
            assertFalse(player.isActive, "The player should still be removed from the world")
            assertFalse(chunk.players.contains(player), "The player should still be removed from their chunk")
        } finally {
            player.logoutListeners.clear()
            removeAttribute(player, COMBAT_TIME_ATTR)
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
            saveFile.delete()
        }
    }

    @Test
    fun errorDuringLogoutDoesNotEscapeTheQueue() {
        val player = TestUtils.getMockPlayer("error_finish_clear")
        // An Error rather than an Exception; the update thread only catches Exceptions, so an escaping Error would stop it
        player.logoutListeners["test-error"] = { throw NotImplementedError("simulated logout listener error") }

        try {
            Repository.disconnectionQueue.add(player)
            val ticks = 4
            val startTick = GameWorld.ticks
            TestUtils.advanceTicks(ticks)

            assertEquals(startTick + ticks, GameWorld.ticks, "An error during logout should not skip the rest of the tick")
            assertFalse(Repository.disconnectionQueue.contains(player.name))
            assertFalse(Repository.players.contains(player))
            assertNull(Repository.getPlayerByName(player.name))
            assertFalse(player.isActive, "The player should still be removed from the world")
        } finally {
            player.logoutListeners.clear()
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
        }
    }

    @Test
    fun playerClearedBeforeJoiningTheRenderListIsNotAddedAfterwards() {
        // Line up the tick so that the disconnection queue runs in the next tick, before the update sequence applies
        // the player's pending addition to the renderable player list (as for a player who disconnects right after logging in)
        while (GameWorld.ticks % 3 != 0) TestUtils.advanceTicks(1)
        val player = TestUtils.getMockPlayer("cleared_before_render")

        try {
            Repository.disconnectionQueue.add(player)
            TestUtils.advanceTicks(1)

            assertFalse(Repository.players.contains(player))
            assertFalse(UpdateSequence.renderablePlayers.contains(player), "A player cleared before joining the renderable list should not be added to it")
            assertFalse(player.isActive, "A player cleared before joining the renderable list should not be made active again")
        } finally {
            Repository.disconnectionQueue.remove(player.name)
            if (Repository.players.contains(player)) player.close()
            else if (player.isActive) player.finishClear()
        }
    }
}
