package content.global.activity.ttrail

import content.global.activity.ttrail.TreasureTrailPlugin.*
import core.api.*
import core.game.node.entity.npc.NPC
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.game.world.update.flag.context.Graphics
import org.rs09.consts.Items
import org.rs09.consts.NPCs

/**
 * Represents a coordinate clue scroll.
 * @author Vexia, Kotlin conversion oftheshire
 */

abstract class CoordinateClueScroll(
    name: String,
    clueId: Int,
    level: ClueLevel,
    location: Location,
    val clue: String
) : MapClueScroll(name, clueId, level, 345, location, 0) {

    companion object {
        /**
         * The observatory location.
         * The observatory is 00 degrees 00 minutes north/south, and 00 degrees 00 minutes east/west.
         * Each game square is 1.875 minutes, and there are 60 minutes in 1 degree.
         */
        val OBSERVATORY = Location(2440, 3161, 0)

        // Attributes used when first obtaining the watch, chart, and sextant.
        const val ATTR_CHART = "/save:tt-chart"
        const val ATTR_PROF = "/save:tt-prof"
        const val ATTR_KOJO = "/save:tt-kojo"
        const val ATTR_MURPH = "/save:tt-murphy"
    }

    override fun read(player: Player) {
        for (i in 1 until 9) {
            player.packetDispatch.sendString("", interfaceId, i)
        }
        super.read(player)
        player.packetDispatch.sendString("<br><br><br><br><br>" + clue.replace("<br>", "<br><br>"), interfaceId, 1)
    }

    override fun dig(player: Player) {
        val killedWizardClueId = getAttribute(player, ATTR_TT_KILLED_WIZARD, -1)

        if (!inInventory(player, Items.CHART_2576, 1)) {
            return
        }

        if (level == ClueLevel.HARD && (killedWizardClueId == -1 || killedWizardClueId != clueId)) {
            val wizard: NPC? = getAttribute(player, ATTR_TT_WIZARD, null)
            if (wizard != null && wizard.isActive) {
                return
            }
            spawnWizard(player)
            return
        }

        super.dig(player)
        removeAttribute(player, ATTR_TT_KILLED_WIZARD)
    }

    /**
     * Spawns a Zamorak or Saradomin wizard.
     * @param player the player.
     */
    private fun spawnWizard(player: Player) {
        val id = if (!player.skullManager.isWilderness) NPCs.SARADOMIN_WIZARD_1264 else NPCs.ZAMORAK_WIZARD_1007
        val wizard = NPC.create(id, player.location.transform(1, 0, 0))

        setAttribute(player, ATTR_TT_WIZARD, wizard)
        setAttribute(wizard, ATTR_TT_CLUE, this)
        setAttribute(wizard, ATTR_TT_PLAYER, player)
        wizard.init()
        wizard.graphics(Graphics.create(org.rs09.consts.Graphics.GIVE_THANKS_86))
        wizard.faceTemporary(player, 1)
        wizard.sendChat(if (id == NPCs.SARADOMIN_WIZARD_1264) "For Saradomin!" else "Die human!")
        wizard.attack(player)
    }
}