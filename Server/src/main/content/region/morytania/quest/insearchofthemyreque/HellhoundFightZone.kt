package content.region.morytania.quest.insearchofthemyreque

import core.api.MapArea
import core.api.clearLogoutListener
import core.api.getAttribute
import core.api.getMapSquareBorders
import core.api.removeAttribute
import core.api.unregisterMapArea
import core.game.node.entity.Entity
import core.game.world.map.zone.ZoneBorders

class HellhoundFightZone : MapArea {
    override fun defineAreaBorders(): Array<ZoneBorders> {
        return arrayOf(
            // this array is empty because it gets the dynamic region for the
            // boss fight dynamically added when the boss fight starts and
            // the dynamic region is created
        )
    }

    // removes the logout listener that'll place the player at the entrance to the cave and unregisters the dynamic mapArea's borders
    override fun areaLeave(entity: Entity, logout: Boolean) {
        if (entity.isPlayer) {
            clearLogoutListener(entity.asPlayer(), InSearchOfTheMyreque.ROUTE_HELL_FIGHT)
        }

        val mapSquare = getAttribute(entity, InSearchOfTheMyreque.ATTR_ROUTE_MAPAREA, -1)
        if (mapSquare != -1) {
            removeAttribute(entity, InSearchOfTheMyreque.ATTR_ROUTE_MAPAREA)
            unregisterMapArea(HellhoundFightZone(), getMapSquareBorders(mapSquare))
        }
    }
}