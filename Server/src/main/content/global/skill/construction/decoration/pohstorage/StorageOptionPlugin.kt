package content.global.skill.construction.decoration.pohstorage

import core.api.*
import core.cache.def.impl.SceneryDefinition
import core.game.interaction.OptionHandler
import core.game.node.Node
import core.game.node.entity.player.Player
import core.game.node.scenery.Scenery
import core.plugin.Initializable
import core.plugin.Plugin
import org.rs09.consts.Animations
import org.rs09.consts.Items
import org.rs09.consts.Sounds
import org.rs09.consts.Scenery as Obj

/**
 * Handles interactions with storage objects.
 */
@Initializable
class StorageOptionPlugin : OptionHandler() {

    /**
     * Represents all storage boxes & configuration.
     */
    enum class StorageBox(val objectIds: IntArray, val storableFamily: StorableFamily? = null, val openable: Boolean = false, val closable: Boolean = false, val capacity: Int = Int.MAX_VALUE) {

        /* Bookcase
         * Wooden:   all
         * Oak:      all
         * Mahogany: all */
        BOOKCASE(intArrayOf(Obj.WOODEN_BOOKCASE_13597, Obj.OAK_BOOKCASE_13598, Obj.MAHOGANY_BOOKCASE_13599), StorableFamily.BOOKCASE),

        /* Cape Rack
         * Oak:      normal capes
         * Teak:     1 skillcape
         * Mahogany: 5 skillcapes
         * Gilded:   10 skillcapes
         * Marble:   all
         * Magic:    all */
        CAPE_RACK(intArrayOf(Obj.OAK_CAPE_RACK_18766), StorableFamily.CAPE_RACK),
        CAPE_RACK_ONE(intArrayOf(Obj.TEAK_CAPE_RACK_18767), StorableFamily.CAPE_RACK_SKILL, capacity = 1),
        CAPE_RACK_FIVE(intArrayOf(Obj.MGANY_CAPE_RACK_18768), StorableFamily.CAPE_RACK_SKILL, capacity = 5),
        CAPE_RACK_TEN(intArrayOf(Obj.GILDED_CAPE_RACK_18769), StorableFamily.CAPE_RACK_SKILL, capacity = 10),
        CAPE_RACK_ALL(intArrayOf(Obj.MARBLE_CAPE_RACK_18770, Obj.MAGIC_CAPE_RACK_18771), StorableFamily.CAPE_RACK_SKILL),

        /* Fancy Dress Box
         * Oak:      2
         * Teak:     4
         * Mahogany: all */
        FANCY_BOX_2(intArrayOf(Obj.OAK_COSTUME_BOX_18773), StorableFamily.FANCY_DRESS, false, true, 2),
        FANCY_BOX_4(intArrayOf(Obj.TEAK_COSTUME_BOX_18775), StorableFamily.FANCY_DRESS, false, true, 4),
        FANCY_BOX_ALL(intArrayOf(Obj.FANCY_DRESS_BOX_18777), StorableFamily.FANCY_DRESS, false, true),
        FANCY_BOX_OPEN(intArrayOf(Obj.OAK_COSTUME_BOX_18772, Obj.TEAK_COSTUME_BOX_18774, Obj.FANCY_DRESS_BOX_18776), openable = true),

        /* Toy Box
         * Oak:      all
         * Teak:     all
         * Mahogany: all */
        TOY_BOX_OPEN(intArrayOf(Obj.OAK_TOY_BOX_18798, Obj.TEAK_TOY_BOX_18800, Obj.MAHOGANY_TOY_BOX_18802), openable = true),
        TOY_BOX_CLOSE(intArrayOf(Obj.OAK_TOY_BOX_18799, Obj.TEAK_TOY_BOX_18801, Obj.MAHOGANY_TOY_BOX_18803), closable = true, storableFamily = StorableFamily.TOY_BOX),

        /* Treasure Chest
         * Oak:      Low
         * Teak:     Low, Medium
         * Mahogany: Low, Medium, High */
        TREASURE_LOW(intArrayOf(Obj.OAK_TREASURE_CHEST_18805), StorableFamily.TREASURE_CHEST_LOW, closable = true),
        TREASURE_MED(intArrayOf(Obj.TEAK_TREASURE_CHEST_18807), StorableFamily.TREASURE_CHEST_MED, closable = true),
        TREASURE_HIGH(intArrayOf(Obj.MAHOGANY_TREASURE_CHEST_18809), StorableFamily.TREASURE_CHEST_HIGH, closable = true),
        TREASURE_OPEN(intArrayOf(Obj.OAK_TREASURE_CHEST_18804, Obj.TEAK_TREASURE_CHEST_18806, Obj.MAHOGANY_TREASURE_CHEST_18808), openable = true),

        /* Magic Wardobe
         * Oak:         1 set
         * Carved oak:  2 sets
         * Teak:        3 sets
         * Carved Teak: 4 sets
         * Mahogany:    5 sets
         * Gilded:      6 sets
         * Marble:      all sets */
        WARDROBE_1(intArrayOf(Obj.OAK_MAGIC_WARDROBE_18785), StorableFamily.MAGIC_WARDROBE, false, true, 1),
        WARDROBE_2(intArrayOf(Obj.C_OAK_MAGIC_WARDROBE_18787), StorableFamily.MAGIC_WARDROBE, false, true, 2),
        WARDROBE_3(intArrayOf(Obj.TEAK_MAGIC_WARDROBE_18789), StorableFamily.MAGIC_WARDROBE, false, true, 3),
        WARDROBE_4(intArrayOf(Obj.C_TEAK_MAGIC_WARDROBE_18791), StorableFamily.MAGIC_WARDROBE, false, true, 4),
        WARDROBE_5(intArrayOf(Obj.MGANY_MAGIC_WARDROBE_18793), StorableFamily.MAGIC_WARDROBE, false, true, 5),
        WARDROBE_6(intArrayOf(Obj.GILDED_MAGIC_WARDROBE_18795), StorableFamily.MAGIC_WARDROBE, false, true, 6),
        WARDROBE_ALL(intArrayOf(Obj.MARBLE_MAGIC_WARDROBE_18797), StorableFamily.MAGIC_WARDROBE),
        WARDROBE_OPEN(intArrayOf(Obj.OAK_MAGIC_WARDROBE_18784, Obj.C_OAK_MAGIC_WARDROBE_18786, Obj.TEAK_MAGIC_WARDROBE_18788, Obj.C_TEAK_MAGIC_WARDROBE_18790, Obj.MGANY_MAGIC_WARDROBE_18792, Obj.GILDED_MAGIC_WARDROBE_18794, Obj.MARBLE_MAGIC_WARDROBE_18796), openable = true),

        /* Armour Case
         * Oak:      2
         * Teak:     4
         * Mahogany: all */
        ARMOUR_2(intArrayOf(Obj.OAK_ARMOUR_CASE_18779), StorableFamily.ARMOUR_CASE, false, true, 2),
        ARMOUR_4(intArrayOf(Obj.TEAK_ARMOUR_CASE_18781), StorableFamily.ARMOUR_CASE, false, true, 4),
        ARMOUR_ALL(intArrayOf(Obj.MGANY_ARMOUR_CASE_18783), StorableFamily.ARMOUR_CASE),
        ARMOUR_OPEN(intArrayOf(Obj.OAK_ARMOUR_CASE_18778, Obj.TEAK_ARMOUR_CASE_18780, Obj.MGANY_ARMOUR_CASE_18782), openable = true)
    }

    private val allBoxes = StorageBox.values()

    override fun newInstance(arg: Any?): Plugin<Any> {
        allBoxes.forEach { box ->
            box.objectIds.forEach { id ->
                SceneryDefinition.forId(id)?.let { def ->
                    if (box.storableFamily != null) def.handlers["option:search"] = this
                    if (box.openable) def.handlers["option:open"] = this
                    if (box.closable) def.handlers["option:close"] = this
                }
            }
        }
        return this
    }

    override fun handle(player: Player, node: Node, option: String): Boolean {
        val obj = node as Scenery
        val box = allBoxes.firstOrNull { obj.id in it.objectIds } ?: return true

        when (option) {
            "search" -> {
                when (obj.id) {
                    // special handling for med and high level treasure chests since they have a dialogue option first
                    Obj.TEAK_TREASURE_CHEST_18807 -> {
                        sendDialogueOptions(player, "Take which level of Treasure Trail reward?", true, "Level 1", "Level 2")
                        addDialogueAction(player) { p, button ->
                            val family = when (button) {
                                2 -> StorableFamily.TREASURE_CHEST_LOW
                                3 -> StorableFamily.TREASURE_CHEST_MED
                                else -> null
                            }
                            family?.let { StorageInterface.openStorage(p, it, box) }
                            return@addDialogueAction
                        }
                    }
                    Obj.MAHOGANY_TREASURE_CHEST_18809 -> {
                        sendDialogueOptions(player, "Take which level of Treasure Trail reward?", true, "Level 1", "Level 2", "Level 3")
                        addDialogueAction(player) { p, button ->
                            val family = when (button) {
                                2 -> StorableFamily.TREASURE_CHEST_LOW
                                3 -> StorableFamily.TREASURE_CHEST_MED
                                4 -> StorableFamily.TREASURE_CHEST_HIGH
                                else -> null
                            }
                            family?.let { StorageInterface.openStorage(p, it, box) }
                            return@addDialogueAction
                        }
                    }
                    // bookcases need to re-store the games book in them on open. I think the bookshelf is the only source.
                    Obj.WOODEN_BOOKCASE_13597 -> {
                        storeBookInHouse(player, Items.GAME_BOOK_7681)
                        box.storableFamily?.let { StorageInterface.openStorage(player, it, box) }
                    }
                    Obj.OAK_BOOKCASE_13598 -> {
                        storeBookInHouse(player, Items.GAME_BOOK_7681)
                        box.storableFamily?.let { StorageInterface.openStorage(player, it, box) }
                    }
                    Obj.MAHOGANY_BOOKCASE_13599 -> {
                        storeBookInHouse(player, Items.GAME_BOOK_7681)
                        box.storableFamily?.let { StorageInterface.openStorage(player, it, box) }
                    }
                    else -> {
                        // default open for rest
                        box.storableFamily?.let { StorageInterface.openStorage(player, it, box) }
                    }
                }
            }
            "open" -> if (box.openable) openBox(player, obj)
            "close" -> if (box.closable) closeBox(player, obj)
        }
        return true
    }

    private fun openBox(player: Player, obj: Scenery) {
        playAudio(player, Sounds.CHEST_OPEN_52)
        animate(player, Animations.HUMAN_OPEN_CHEST_536)
        replaceScenery(obj, obj.id + 1, -1)
    }

    private fun closeBox(player: Player, obj: Scenery) {
        playAudio(player, Sounds.CHEST_CLOSE_51)
        animate(player, 538)
        replaceScenery(obj, obj.id - 1, -1)
    }
}
