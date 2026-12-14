package content.region.asgarnia.portsarim.handlers

import content.global.skill.magic.modern.TelekineticGrabSpell
import content.global.skill.magic.spellconsts.Modern
import core.api.findNPC
import core.api.openDialogue
import core.api.unlock
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.world.map.Location
import org.rs09.consts.Items
import org.rs09.consts.NPCs

class AhabBeerListener : InteractionListener {
    override fun defineListeners() {
        on(Items.AHABS_BEER_6561, IntType.GROUNDITEM, "take") { player, node ->
            if (node.location != Location(3049, 3257)) return@on false
            openDialogue(player, NPCs.AHAB_2692, findNPC(NPCs.AHAB_2692)!!, false)
            return@on true
        }
    }
}

class AhabBeerTelegrabListener : TelekineticGrabSpell() {
    override fun defineListeners() {
        onCast(Modern.TELEKINETIC_GRAB, GROUND_ITEM, ids = intArrayOf(Items.AHABS_BEER_6561)) { player, node ->
            if (node?.location != Location(3049, 3257)) return@onCast
            castTelegrab(player, node, false, false) { player, _ ->
                unlock(player)
                openDialogue(player, NPCs.AHAB_2692, findNPC(NPCs.AHAB_2692)!!, true)
            }
            return@onCast
        }
    }
}