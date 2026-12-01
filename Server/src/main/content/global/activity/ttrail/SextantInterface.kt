package content.global.activity.ttrail

import core.api.*
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.node.entity.player.Player
import core.game.world.map.zone.ZoneBorders
import org.rs09.consts.Components
import org.rs09.consts.Items
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

/**
 * Interface for the Treasure Trails Sextant.
 *
 * The player must line up the horizon and the sun in the center.
 * Tilting the sextant (frame buttons) moves the horizon, and moves the sun by small amounts.
 * Moving the arm (arm buttons) moves the sun.
 */
class SextantInterface : InterfaceListener, InteractionListener {

    companion object {
        /** Borders covering all the normal "world map" area of Gielinor. */
        val OVERWORLD_AREA = ZoneBorders(2048, 2496, 3903, 4159)

        // Interface children
        private const val HORIZON = 2
        private const val SUN = 5
        private const val FRAME = 9
        private const val ARM = 10
        private const val SCOPE = 11

        // Buttons
        private const val FRAME_DOWN = 3
        private const val FRAME_UP = 4
        private const val ARM_LEFT = 8
        private const val ARM_RIGHT = 7
        private const val GET_LOCATION = 12

        // Base positions of the sun and horizon when they are centered
        private const val SUN_X = 409
        private const val SUN_BASE_Y = 131
        private const val HORIZ_X = 370
        private const val HORIZ_BASE_Y = 33

        // Animation IDs: back01..back15 == 934..948 and arm01..arm58 == 949..1006
        private const val BACK_ANIM_BASE = 934 // TODO: Animations.TRAIL_SEXTANT_BACK01_934
        private const val ARM_ANIM_BASE = 949  // TODO: Animations.TRAIL_SEXTANT_ARM01_949
        private const val ARM_ANIM_COUNT = 58

        // The frame can move 0..14 and the horizon is level at the middle frame
        private const val FRAME_COUNT = 15
        private const val CENTER_FRAME = 8
        private const val HORIZON_STEP = 7 // pixels the horizon moves per step

        // The arm can move 0..45
        private const val ARM_RANGE = 45
        private const val SUN_STEP = 2 // pixels the sun moves per step

        private const val ATTR_STATE = "sextant_state"
    }

    private class SextantState(
        var frame: Int, // 0 until FRAME_COUNT, the tilt of the sextant frame
        var arm: Int,   // 0 until ARM_RANGE, steps the arm is past its lowest position
        var sun: Int    // y offset of the sun from it's centered position (0)
    ) {
        val horizonOffset get() = (frame - CENTER_FRAME) * HORIZON_STEP
        val horizonCentered get() = frame == CENTER_FRAME
        val sunCentered get() = sun == 0

        // The arm sits further along its animation the more the frame is tilted.
        // Past the last animation it stays on the last one.
        val armAnimIndex get() = min(frame + arm, ARM_ANIM_COUNT - 1)

        // Moves the frame by one step
        fun moveFrame(delta: Int): Boolean {
            // Return false if it can't go any further
            if (frame + delta !in 0 until FRAME_COUNT) return false
            frame += delta
            sun -= delta * SUN_STEP
            return true
        }

        // Moves the arm by one step
        fun moveArm(delta: Int): Boolean {
            // Return false if it can't go any further
            if (arm + delta !in 0..ARM_RANGE) return false
            arm += delta
            sun += delta * SUN_STEP
            return true
        }
    }

    override fun defineListeners() {
        on(Items.SEXTANT_2574, IntType.ITEM, "look through") { player, _ ->
            // Sextant only works on the normal overworld.
            if (inBorders(player, OVERWORLD_AREA)) {
                openInterface(player, Components.TRAIL_SEXTANT_365)
            } else sendMessage(player, "The sextant doesn't seem to work here.")
            return@on true
        }
    }

    override fun defineInterfaceListeners() {

        onOpen(Components.TRAIL_SEXTANT_365) { player, _ ->
            val state = randomState()
            setAttribute(player, ATTR_STATE, state)
            updateInterface(player, state)

            if (player.isAdmin) {
                val (latitude, longitude) = calcLocation(player)
                sendMessage(player, "Admin debug coords: $latitude, $longitude")
            }
            return@onOpen true
        }

        on(Components.TRAIL_SEXTANT_365) { player, _, _, buttonID, _, _ ->
            val state = getAttribute<SextantState?>(player, ATTR_STATE, null) ?: return@on true
            when (buttonID) {
                FRAME_DOWN ->   state.moveFrame(+1)
                FRAME_UP ->     state.moveFrame(-1)
                ARM_LEFT ->     state.moveArm(+1)
                ARM_RIGHT ->    state.moveArm(-1)
                GET_LOCATION -> calcLocation(player, state)
            }
            updateInterface(player, state)
            return@on true
        }
    }

    private fun calcLocation(player: Player, state: SextantState) {
        when {
            !inInventory(player, Items.WATCH_2575) || !inInventory(player, Items.CHART_2576) -> {
                closeInterface(player)
                sendDialogue(player, "You need a watch and navigator's chart to work out your location.")
            }
            !state.horizonCentered ->
                sendMessage(player, "You need to get the horizon in the middle of the eye piece.")
            !state.sunCentered ->
                sendMessage(player, "You need to get the sun in the middle of the eye piece.")
            else -> {
                val (latitude, longitude) = calcLocation(player)
                closeInterface(player)
                sendDialogueLines(player, latitude, longitude)
            }
        }
    }

    // Set a random starting state, within some reasonable bounds so the sextant doesn't start wildly out of calibration
    private fun randomState(): SextantState {
        val frame = CENTER_FRAME + Random.nextInt(-3, 3 + 1)
        val sun = Random.nextInt(-15, 15 + 1) * SUN_STEP
        val solvedArm = Random.nextInt(20, 25 + 1)
        val arm = solvedArm + (sun / SUN_STEP) + (frame - CENTER_FRAME)
        return SextantState(frame, arm, sun)
    }

    private fun updateInterface(player: Player, state: SextantState) {
        val backAnim = BACK_ANIM_BASE + state.frame
        val armAnim = ARM_ANIM_BASE + state.armAnimIndex

        animateInterface(player, Components.TRAIL_SEXTANT_365, FRAME, backAnim)
        animateInterface(player, Components.TRAIL_SEXTANT_365, SCOPE, backAnim)
        animateInterface(player, Components.TRAIL_SEXTANT_365, ARM, armAnim)
        player.packetDispatch.sendRepositionOnInterface(Components.TRAIL_SEXTANT_365, HORIZON, HORIZ_X, HORIZ_BASE_Y + state.horizonOffset)
        player.packetDispatch.sendRepositionOnInterface(Components.TRAIL_SEXTANT_365, SUN, SUN_X, SUN_BASE_Y + state.sun)
    }

    // Coordinates relative to the Observatory
    private fun calcLocation(player: Player): Pair<String, String> {
        val dx = player.location.x - CoordinateClueScroll.OBSERVATORY.x // 2440
        val dy = player.location.y - CoordinateClueScroll.OBSERVATORY.y // 3161
        return Pair(formatAngle(dy, "north", "south"), formatAngle(dx, "east", "west"))
    }

    // One degree is 60 minutes, and each tile is 1.875 (15/8) minutes
    private fun formatAngle(tileOffset: Int, positiveDirection: String, negativeDirection: String): String {
        val totalMinutes = abs(tileOffset) * 15 / 8
        val direction = if (tileOffset >= 0) positiveDirection else negativeDirection
        return String.format("%02d degrees, %02d minutes %s", totalMinutes / 60, totalMinutes % 60, direction)
    }
}