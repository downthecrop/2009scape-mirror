package content.global.skill.farming

import content.global.skill.farming.TreeState.Companion.changeTreeState
import content.global.skill.farming.timers.CropGrowth
import content.global.skill.farming.timers.StumpGrowth
import core.api.LoginListener
import core.api.getOrStartTimer
import core.game.node.entity.player.Player
import java.util.concurrent.TimeUnit
import kotlin.collections.iterator

/**
 * Catches up farming patches with the time that elapsed while the player was logged out
 */
class OfflineCatchup: LoginListener {
    companion object {
        fun doOfflineCatchup(player: Player) {
            val now = System.currentTimeMillis()

            val stumps = getOrStartTimer<StumpGrowth>(player)
            stumps.stumps.filter { it.ttl <= now }.forEach {
                val patch = FarmingPatch.patches[it.varbit]?.getPatchFor(player) ?: return@forEach
                changeTreeState(patch, patch.plantable, TreeState.STUMP, TreeState.CHOPPABLE)
                // fruit/branch regrowth starts when the tree regrew, not before
                patch.nextGrowth = maxOf(patch.nextGrowth, it.ttl)
                stumps.stumps.remove(it)
            }

            val crops = getOrStartTimer<CropGrowth>(player)
            for ((_, patch) in crops.patchMap) {
                if (patch.isDead || patch.nextGrowth == 0L) {
                    continue
                }
                var simulatedTime = patch.nextGrowth
                while (simulatedTime < now && !patch.isDead) {
                    val timeToIncrement = TimeUnit.MINUTES.toMillis(patch.getStageGrowthMinutes().toLong())
                    patch.update()
                    simulatedTime += timeToIncrement
                }
                patch.nextGrowth = simulatedTime
            }
        }
    }

    override fun login(player: Player) {
        doOfflineCatchup(player)
    }
}