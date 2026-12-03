package content.global.ame.events.pillory

import core.api.animate
import core.api.face
import core.api.sendChat
import core.api.spawnProjectile
import core.game.node.entity.Entity
import core.game.node.entity.npc.NPC
import core.game.system.timer.RSTimer
import core.game.world.map.RegionManager
import org.rs09.consts.Animations
import org.rs09.consts.Graphics as GFX
import org.rs09.consts.NPCs

/**
 * Causes tramps to throw tomatoes at pilloried players at regular intervals.
 * @author Bishop
 */

class TrampTomatoTimer : RSTimer(17, "tramp-tomato") {

    companion object {
        val tramps = intArrayOf(NPCs.TRAMP_2792, NPCs.TRAMP_2793, NPCs.TRAMP_2794)
    }

    override fun run(entity: Entity): Boolean {
        if (entity !is NPC) return false
        for (tile in PilloryInterface.LOCATIONS) {
            val target = RegionManager.getLocalPlayers(tile, 0).firstOrNull() ?: continue
            if (tile.withinDistance(entity.location, 10))
                face(entity, tile)
            animate(entity, Animations.HUMAN_THROW_385)
            spawnProjectile(entity, target, GFX.ROTTEN_TOMATO_29)
            sendChat(entity, "Take that, you thief!")
            return true
        }
        return false
    }

}