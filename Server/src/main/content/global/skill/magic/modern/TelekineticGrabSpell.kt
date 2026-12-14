package content.global.skill.magic.modern

import content.global.skill.magic.SpellListener
import content.global.skill.magic.spellconsts.Modern
import core.api.*
import core.game.global.action.PickupHandler
import core.game.interaction.QueueStrength
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.item.GroundItem
import core.game.node.item.GroundItemManager
import core.game.system.config.ItemConfigParser
import org.rs09.consts.Animations
import org.rs09.consts.Items
import org.rs09.consts.Sounds
import org.rs09.consts.Graphics as GFX

/**
 * Handles usage of the Telekinetic Grab spell.
 *
 * Add the rejection message as a value for telegrab_rejection in item_configs.json in order to ban an item from being telegrabbed.
 *
 * Extend this class and pass a callback lambda to castTelegrab() in order to handle items that behave differently when telegrabbed.
 *
 * @author Bishop
 */

open class TelekineticGrabSpell : SpellListener("modern") {
    override fun defineListeners() {
        onCast(Modern.TELEKINETIC_GRAB, GROUND_ITEM) { player, node ->
            castTelegrab(player, node)
        }
    }

    protected fun castTelegrab(player: Player, node: Node?, shouldDestroy: Boolean = true, shouldReceive: Boolean = true, callback: ((Player, GroundItem) -> Unit)? = null) {
        requires(player, 33, arrayOf(Items.AIR_RUNE_556.asItem(), Items.LAW_RUNE_563.asItem()))
        val item1 = node as? GroundItem ?: return
        if (player.locks.isInteractionLocked || player.locks.isComponentLocked || !PickupHandler.canTake(player, item1)) {
            return
        }
        if (!item1.definition.getConfiguration<String?>(ItemConfigParser.TELEGRAB_REJECTION, null).isNullOrEmpty()) {
            sendMessage(player, item1.definition.getConfiguration(ItemConfigParser.TELEGRAB_REJECTION))
            return
        }
        if (shouldReceive && !hasSpaceFor(player, item1)) {
            sendMessage(player, "You don't have enough inventory space.")
            return
        }
        val distance        = player.location.getDistance(item1.location)
        val delay           = (distance * 0.5).toInt()
        val projectileSpeed = (distance * 5.0).toInt() + 46
        lock(player, delay + 2)
        face(player, node)
        visualizeSpell(player, Animations.HUMAN_TELEKINETIC_GRAB_2310, GFX.MODERN_SPELLBOOK_TELEGRAB_START_142, 92, Sounds.TELEGRAB_CAST_AND_FIRE_3006)
        spawnProjectile(player.location, node.location, GFX.MODERN_SPELLBOOK_TELEGRAB_PROJECTILE_143, 35, 0, 48, projectileSpeed, 16)
        removeRunes(player)
        addXP(player, 43.0)
        setDelay(player, 3)
        queueScript(player, delay, QueueStrength.NORMAL) {
            val item2 = GroundItemManager.get(item1.id, item1.location, player)
            if (item2 == null || !item2.isActive) {
                unlock(player)
                sendMessage(player, "Too late!")
                return@queueScript stopExecuting(player)
            }
            playAudio(player, Sounds.TELEGRAB_HIT_3007)
            sendGraphics(GFX.MODERN_SPELLBOOK_TELEGRAB_END_144, item2.location)
            if (shouldDestroy) {
                GroundItemManager.destroy(item2)
            }
            if (shouldReceive) {
                addItemOrDrop(player, item2.id, item2.amount)
            }
            callback?.invoke(player, item2) ?: unlock(player)
            return@queueScript stopExecuting(player)
        }
    }
}