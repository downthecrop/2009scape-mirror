package content.global.skill.construction

import core.api.inInventory
import core.game.node.entity.player.Player
import org.rs09.consts.Items

/**
 * Holds information of all nail types.
 */
enum class NailType(val itemId: Int, val bendRate: Int) {
    BRONZE(Items.BRONZE_NAILS_4819, 5),
    IRON(Items.IRON_NAILS_4820, 7),
    STEEL(Items.STEEL_NAILS_1539, 10),
    MITHRIL(Items.MITHRIL_NAILS_4822, 13),
    ADAMANT(Items.ADAMANTITE_NAILS_4823, 15),
    RUNE(Items.RUNE_NAILS_4824, 20);

    companion object {
        /**
         * Gets the nail type used by the player.
         * @param player The player.
         * @param amount The nails required.
         * @return The nail type used, or null if the player didn't have the nails.
         */
        fun get(player: Player, amount: Int): NailType? {
            for (i in values().size - 1 downTo 0) {
                val type = values()[i]
                if (inInventory(player, type.itemId, amount)) {
                    return type
                }
            }
            return null
        }
    }
}