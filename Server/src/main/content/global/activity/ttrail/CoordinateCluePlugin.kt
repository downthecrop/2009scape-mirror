package content.global.activity.ttrail

import core.api.anyInInventory
import core.game.node.entity.player.Player
import core.game.world.map.Location
import core.plugin.Plugin
import org.rs09.consts.Items
import java.util.ArrayList

/**
 * Initializes the coordinate clues.
 * @author Vexia, Kotlin conversion oftheshire
 */

class CoordinateCluePlugin : CoordinateClueScroll {

    /**
     * Constructs a new [CoordinateCluePlugin] dummy instance for plugin loading.
     */
    constructor() : this("", -1, ClueLevel.MEDIUM, Location(0, 0, 0), "")

    /**
     * Constructs a new [CoordinateCluePlugin] instance.
     * @param name the name.
     * @param clueId the clue id.
     * @param level the level.
     * @param location the location.
     * @param clue the clue.
     */
    constructor(
        name: String,
        clueId: Int,
        level: ClueLevel,
        location: Location,
        clue: String
    ) : super(name, clueId, level, location, clue)

    companion object {
        // A list of all the coordinate clues.
        private val CLUES: MutableList<CoordinateCluePlugin> = ArrayList()

        // Checks if the player has a coordinate clue in their inventory.
        @JvmStatic
        fun hasCoordClue(player: Player): Boolean {
            for (plugin in CLUES) {
                if (anyInInventory(player, plugin.clueId)) {
                    return true
                }
            }
            return false
        }
    }

    // Adds the coord clues to a list.
    private fun registerClue(cluePlugin: CoordinateCluePlugin) {
        CLUES.add(cluePlugin)
        register(cluePlugin)
    }

    // List of all the coordinate clues: https://web.archive.org/web/20081216105640/http://runescape.wikia.com:80/wiki/Treasure_Trails_guide#Co-ordinates (64 total)
    // Use https://runescape.wiki/w/Treasure_Trails/Guide/Coordinates?oldid=2097303 if you don't want the web archive version that has some thumbnails.
    @Throws(Throwable::class)
    override fun newInstance(arg: Any?): Plugin<Any> {
        registerClue(CoordinateCluePlugin("tirannwn-coord", Items.CLUE_SCROLL_2709, ClueLevel.HARD, Location(2209, 3161, 0), "00 degrees 00 minutes north<br>07 degrees 13 minutes west"))
        registerClue(CoordinateCluePlugin("tree-gnome-coord", Items.CLUE_SCROLL_2807, ClueLevel.MEDIUM, Location(2479, 3158, 0), "00 degrees 05 minutes south<br>01 degrees 13 minutes east"))
        registerClue(CoordinateCluePlugin("karamja-coord", Items.CLUE_SCROLL_2809, ClueLevel.MEDIUM, Location(2887, 3154, 0), "00 degrees 13 minutes south<br>13 degrees 58 minutes east"))
        registerClue(CoordinateCluePlugin("brimhaven-coord", Items.CLUE_SCROLL_2811, ClueLevel.MEDIUM, Location(2743, 3151, 0), "00 degrees 18 minutes south<br>09 degrees 28 minutes east"))
        registerClue(CoordinateCluePlugin("lumbridge-swamp-coord", Items.CLUE_SCROLL_2813, ClueLevel.MEDIUM, Location(3184, 3150, 0), "00 degrees 20 minutes south<br>23 degrees 15 minutes east"))
        registerClue(CoordinateCluePlugin("zanaris-shed-coord", Items.CLUE_SCROLL_2815, ClueLevel.MEDIUM, Location(3217, 3177, 0), "00 degrees 30 minutes north<br>24 degrees 16 minutes east"))
        registerClue(CoordinateCluePlugin("port-sarim-coord", Items.CLUE_SCROLL_2817, ClueLevel.MEDIUM, Location(3007, 3144, 0), "00 degrees 31 minutes south<br>17 degrees 43 minutes east"))
        registerClue(CoordinateCluePlugin("musa-point-coord", Items.CLUE_SCROLL_2819, ClueLevel.MEDIUM, Location(2896, 3119, 0), "01 degrees 18 minutes south<br>14 degrees 15 minutes east"))
        // registerClue(CoordinateCluePlugin("regicide-coord", Items.CLUE_SCROLL_2825, ClueLevel.HARD, Location(2181, 3206, 0), "01 degrees 24 minutes north<br>08 degrees 05 minutes west"))
        registerClue(CoordinateCluePlugin("moss-giant-coord", Items.CLUE_SCROLL_2821, ClueLevel.MEDIUM, Location(2697, 3207, 0), "01 degrees 26 minutes north<br>08 degrees 01 minutes east"))
        registerClue(CoordinateCluePlugin("hazelmere-coord", Items.CLUE_SCROLL_2823, ClueLevel.MEDIUM, Location(2679, 3110, 0), "01 degrees 35 minutes south<br>07 degrees 28 minutes east"))
        // registerClue(CoordinateCluePlugin("duel-arena-coord", Items.CLUE_SCROLL_2851, ClueLevel.MEDIUM, Location(3374, 3250, 0), "02 degrees 46 minutes north<br>29 degrees 11 minutes east")) // Must duel a player with obstacles enabled.
        registerClue(CoordinateCluePlugin("ham-coord", Items.CLUE_SCROLL_2827, ClueLevel.MEDIUM, Location(3160, 3251, 0), "02 degrees 48 minutes north<br>22 degrees 30 minutes east"))
        registerClue(CoordinateCluePlugin("ardy-zoo-coord", Items.CLUE_SCROLL_2829, ClueLevel.MEDIUM, Location(2643, 3252, 0), "02 degrees 50 minutes north<br>06 degrees 20 minutes east"))
        registerClue(CoordinateCluePlugin("nature-altar-coord", Items.CLUE_SCROLL_2831, ClueLevel.HARD, Location(2875, 3046, 0), "03 degrees 35 minutes south<br>13 degrees 35 minutes east"))
        registerClue(CoordinateCluePlugin("bedapin-camp-coord", Items.CLUE_SCROLL_2835, ClueLevel.HARD, Location(3168, 3041, 0), "03 degrees 45 minutes south<br>22 degrees 45 minutes east"))
        registerClue(CoordinateCluePlugin("shilo-mine-coord", Items.CLUE_SCROLL_2833, ClueLevel.MEDIUM, Location(2849, 3033, 0), "04 degrees 00 minutes south<br>12 degrees 46 minutes east"))
        // registerClue(CoordinateCluePlugin("ogre-coord", Items.CLUE_SCROLL_2857, ClueLevel.HARD, Location(2542, 3031, 0), "04 degrees 03 minutes south<br>03 degrees 11 minutes east"))
        // registerClue(CoordinateCluePlugin("gorad-coord", Items.CLUE_SCROLL_2837, ClueLevel.HARD, Location(2581, 3030, 0), "04 degrees 05 minutes south<br>04 degrees 24 minutes east"))
        registerClue(CoordinateCluePlugin("crandor-coord", Items.CLUE_SCROLL_2839, ClueLevel.MEDIUM, Location(2848, 3296, 0), "04 degrees 13 minutes north<br>12 degrees 45 minutes east"))
        registerClue(CoordinateCluePlugin("ship-yard-coord", Items.CLUE_SCROLL_3490, ClueLevel.HARD, Location(2961, 3024, 0), "04 degrees 16 minutes south<br>16 degrees 16 minutes east")) // Ka. Lu. Min. is the password
        // registerClue(CoordinateCluePlugin("arandar-coord", Items.CLUE_SCROLL_3495, ClueLevel.HARD, Location(2339, 3311, 0), "04 degrees 41 minutes north<br>03 degrees 9 minutes west"))
        registerClue(CoordinateCluePlugin("feldip-coord", Items.CLUE_SCROLL_3497, ClueLevel.MEDIUM, Location(2583, 2990, 0), "05 degrees 20 minutes south<br>04 degrees 28 minutes east"))
        registerClue(CoordinateCluePlugin("grotto-coord", Items.CLUE_SCROLL_3500, ClueLevel.HARD, Location(3440, 3341, 0), "05 degrees 37 minutes north<br>31 degrees 15 minutes east"))
        registerClue(CoordinateCluePlugin("champions-guild-coord", Items.CLUE_SCROLL_2841, ClueLevel.MEDIUM, Location(3179, 3344, 0), "05 degrees 43 minutes north<br>23 degrees 05 minutes east"))
        registerClue(CoordinateCluePlugin("cairn-island-coord", Items.CLUE_SCROLL_2843, ClueLevel.HARD, Location(2763, 2974, 0), "05 degrees 50 minutes south<br>10 degrees 05 minutes east"))
        registerClue(CoordinateCluePlugin("bandit-camp-coord", Items.CLUE_SCROLL_2845, ClueLevel.HARD, Location(3138, 2969, 0), "06 degrees 00 minutes south<br>21 degrees 48 minutes east"))
        registerClue(CoordinateCluePlugin("east-karamja-coord", Items.CLUE_SCROLL_2847, ClueLevel.HARD, Location(2924, 2963, 0), "06 degrees 11 minutes south<br>15 degrees 07 minutes east"))
        registerClue(CoordinateCluePlugin("three-ponds-coord", Items.CLUE_SCROLL_2849, ClueLevel.MEDIUM, Location(2383, 3370, 0), "06 degrees 31 minutes north<br>01 degrees 46 minutes west"))
        registerClue(CoordinateCluePlugin("nature-spirit-coord", Items.CLUE_SCROLL_2853, ClueLevel.MEDIUM, Location(3430, 3388, 0), "07 degrees 05 minutes north<br>30 degrees 56 minutes east"))
        registerClue(CoordinateCluePlugin("southeast-taverly-coord", Items.CLUE_SCROLL_2855, ClueLevel.MEDIUM, Location(2920, 3403, 0), "07 degrees 33 minutes north<br>15 degrees 00 minutes east"))
        registerClue(CoordinateCluePlugin("kharazi-south-coord", Items.CLUE_SCROLL_3502, ClueLevel.HARD, Location(2838, 2914, 0), "07 degrees 43 minutes south<br>12 degrees 26 minutes east"))
        registerClue(CoordinateCluePlugin("swamp-coord", Items.CLUE_SCROLL_2856, ClueLevel.HARD, Location(3441, 3419, 0), "08 degrees 03 minutes north<br>31 degrees 16 minutes east"))
        registerClue(CoordinateCluePlugin("kharazi-east-coord", Items.CLUE_SCROLL_3509, ClueLevel.HARD, Location(2950, 2902, 0), "08 degrees 05 minutes south<br>15 degrees 56 minutes east"))
        registerClue(CoordinateCluePlugin("kharazi-west-coord", Items.CLUE_SCROLL_3526, ClueLevel.HARD, Location(2775, 2891, 0), "08 degrees 26 minutes south<br>10 degrees 28 minutes east"))
        registerClue(CoordinateCluePlugin("gnome-terribirds-coord", Items.CLUE_SCROLL_2858, ClueLevel.MEDIUM, Location(2387, 3435, 0), "08 degrees 33 minutes north<br>01 degrees 39 minutes west"))
        registerClue(CoordinateCluePlugin("waterfall-coord", Items.CLUE_SCROLL_3528, ClueLevel.MEDIUM, Location(2512, 3467, 0), "09 degrees 33 minutes north<br>02 degrees 15 minutes east"))
        registerClue(CoordinateCluePlugin("ice-mountain-coord", Items.CLUE_SCROLL_3491, ClueLevel.MEDIUM, Location(3005, 3475, 0), "09 degrees 48 minutes north<br>17 degrees 39 minutes east"))
        registerClue(CoordinateCluePlugin("coal-line-coord", Items.CLUE_SCROLL_3492, ClueLevel.MEDIUM, Location(2585, 3505, 0), "10 degrees 45 minutes north<br>04 degrees 31 minutes east"))
        registerClue(CoordinateCluePlugin("slayer-tower-coord", Items.CLUE_SCROLL_3493, ClueLevel.MEDIUM, Location(3443, 3515, 0), "11 degrees 03 minutes north<br>31 degrees 20 minutes east"))
        registerClue(CoordinateCluePlugin("gnome-stronghold-coord", Items.CLUE_SCROLL_3494, ClueLevel.MEDIUM, Location(2416, 3516, 0), "11 degrees 05 minutes north<br>00 degrees 45 minutes west"))
        registerClue(CoordinateCluePlugin("burthorpe-coord", Items.CLUE_SCROLL_3496, ClueLevel.MEDIUM, Location(2919, 3535, 0), "11 degrees 41 minutes north<br>14 degrees 58 minutes east"))
        registerClue(CoordinateCluePlugin("air-obelisk-coord", Items.CLUE_SCROLL_3530, ClueLevel.HARD, Location(3091, 3571, 0), "12 degrees 48 minutes north<br>20 degrees 20 minutes east"))
        registerClue(CoordinateCluePlugin("lvl-11-wildy-coord", Items.CLUE_SCROLL_3498, ClueLevel.HARD, Location(3113, 3602, 0), "13 degrees 46 minutes north<br>21 degrees 01 minutes east"))
        registerClue(CoordinateCluePlugin("swaying-tree-coord", Items.CLUE_SCROLL_3499, ClueLevel.MEDIUM, Location(2735, 3638, 0), "14 degrees 54 minutes north<br>9 degrees 13 minutes east"))
        registerClue(CoordinateCluePlugin("trollheim-coord", Items.CLUE_SCROLL_3501, ClueLevel.HARD, Location(2892, 3675, 0), "16 degrees 03 minutes north<br>14 degrees 07 minutes east"))
        registerClue(CoordinateCluePlugin("troll-stronghold-coord", Items.CLUE_SCROLL_3503, ClueLevel.HARD, Location(2853, 3690, 0), "16 degrees 31 minutes north<br>12 degrees 54 minutes east"))
        registerClue(CoordinateCluePlugin("level-22-wildy-coord", Items.CLUE_SCROLL_3504, ClueLevel.HARD, Location(3305, 3692, 0), "16 degrees 35 minutes north<br>27 degrees 01 minutes east"))
        registerClue(CoordinateCluePlugin("bandit-camp-coord", Items.CLUE_SCROLL_3505, ClueLevel.HARD, Location(3055, 3696, 0), "16 degrees 43 minutes north<br>19 degrees 13 minutes east"))
        registerClue(CoordinateCluePlugin("level-23-wildy-coord", Items.CLUE_SCROLL_3506, ClueLevel.HARD, Location(3302, 3696, 0), "16 degrees 43 minutes north<br>26 degrees 56 minutes east"))
        registerClue(CoordinateCluePlugin("northeast-rellekka-coord", Items.CLUE_SCROLL_3507, ClueLevel.HARD, Location(2712, 3732, 0), "17 degrees 50 minutes north<br>08 degrees 30 minutes east"))
        registerClue(CoordinateCluePlugin("graveyard-ruins-coord", Items.CLUE_SCROLL_3532, ClueLevel.HARD, Location(3249, 3739, 0), "18 degrees 03 minutes north<br>25 degrees 16 minutes east"))
        registerClue(CoordinateCluePlugin("level-29-wildy-coord", Items.CLUE_SCROLL_3508, ClueLevel.HARD, Location(2970, 3749, 0), "18 degrees 22 minutes north<br>16 degrees 33 minutes east"))
        registerClue(CoordinateCluePlugin("level-35-wildy-coord", Items.CLUE_SCROLL_3510, ClueLevel.HARD, Location(3244, 3792, 0), "19 degrees 43 minutes north<br>25 degrees 07 minutes east"))
        registerClue(CoordinateCluePlugin("level-36-wildy-coord", Items.CLUE_SCROLL_3512, ClueLevel.HARD, Location(3140, 3804, 0), "20 degrees 05 minutes north<br>21 degrees 52 minutes east"))
        registerClue(CoordinateCluePlugin("hobgoblin-mine-coord", Items.CLUE_SCROLL_3534, ClueLevel.HARD, Location(3034, 3805, 0), "20 degrees 07 minutes north<br>18 degrees 33 minutes east"))
        registerClue(CoordinateCluePlugin("chaos-temple-wildy-coord", Items.CLUE_SCROLL_3514, ClueLevel.HARD, Location(2946, 3819, 0), "20 degrees 33 minutes north<br>15 degrees 48 minutes east"))
        registerClue(CoordinateCluePlugin("kbd-wildy-coord", Items.CLUE_SCROLL_3513, ClueLevel.HARD, Location(3013, 3846, 0), "21 degrees 24 minutes north<br>17 degrees 54 minutes east"))
        registerClue(CoordinateCluePlugin("misc-coord", Items.CLUE_SCROLL_2848, ClueLevel.MEDIUM, Location(2537, 3881, 0), "22 degrees 30 minutes north<br>03 degrees 01 minutes east"))
        registerClue(CoordinateCluePlugin("rune-rocks-wildy-coord", Items.CLUE_SCROLL_3515, ClueLevel.HARD, Location(3058, 3884, 0), "22 degrees 35 minutes north<br>19 degrees 18 minutes east"))
        registerClue(CoordinateCluePlugin("demonic-ruins-wildy-coord", Items.CLUE_SCROLL_3516, ClueLevel.HARD, Location(3290, 3889, 0), "22 degrees 45 minutes north<br>26 degrees 33 minutes east"))
        registerClue(CoordinateCluePlugin("rogues-castle-coord", Items.CLUE_SCROLL_3518, ClueLevel.HARD, Location(3285, 3942, 0), "24 degrees 24 minutes north<br>26 degrees 24 minutes east"))
        registerClue(CoordinateCluePlugin("wildy-lever-coord", Items.CLUE_SCROLL_3520, ClueLevel.HARD, Location(3159, 3959, 0), "24 degrees 56 minutes north<br>22 degrees 28 minutes east"))
        registerClue(CoordinateCluePlugin("pirates-hideout-coord", Items.CLUE_SCROLL_3522, ClueLevel.HARD, Location(3039, 3960, 0), "24 degrees 58 minutes north<br>18 degrees 43 minutes east"))
        registerClue(CoordinateCluePlugin("agility-wildy-coord", Items.CLUE_SCROLL_3524, ClueLevel.HARD, Location(2987, 3963, 0), "25 degrees 03 minutes north<br>17 degrees 05 minutes east"))
        registerClue(CoordinateCluePlugin("axe-hut-coord", Items.CLUE_SCROLL_3525, ClueLevel.HARD, Location(3189, 3963, 0), "25 degrees 03 minutes north<br>23 degrees 24 minutes east"))

        @Suppress("UNCHECKED_CAST")
        return this as Plugin<Any>
    }
}