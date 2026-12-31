package content.region.misthalin.lumbridge.handlers

import core.api.getVarbit
import core.api.openInterface
import core.api.sendMessage
import core.api.setVarbit
import core.game.interaction.IntType
import core.game.interaction.InteractionListener
import core.game.interaction.InterfaceListener
import core.game.node.entity.player.Player
import org.rs09.consts.Components
import org.rs09.consts.NPCs

/**
 * The Lumbridge Doomsayer's warning toggle interface.
 */

// source: https://www.youtube.com/watch?v=Z--jehBXGwI
class DoomsayerWarningToggle : InteractionListener, InterfaceListener {

    override fun defineListeners() {
        // open the interface
        on(NPCs.DOOMSAYER_3777, IntType.NPC, "toggle-warnings") { player, _ ->
            openInterface(player, Components.CWS_DOOMSAYER_583)
            return@on true
        }
    }

    override fun defineInterfaceListeners() {
        // toggle the warnings
        on(Components.CWS_DOOMSAYER_583) { player, _, _, buttonID, _, _ ->
            // if the varbit is 0-5, you can't toggle the warning
            // if the varbit is 6, the warning shows, and you can toggle it off
            // if the varbit is 7, the warning does not show, and you can toggle it back on
            val warning = Warnings.forButton(buttonID) ?: return@on true
            toggle(player, warning.varbit)
            return@on true
        }
    }

    // these varbits are all stored in varps 1045, 1046, and 1047
    // values: 0-5 disabled. 6 green, shows warning. 7 red, doesn't show warning.
    companion object {
        const val DK_WARN_VB = 3851            // Vars.VARBIT_WARNING_DAGANNOTH_3851           at entrance to waterbirth dag cave
        const val CONTACT_WARN_VB = 3852       // Vars.VARBIT_WARNING_SOPHANEM_3852            at entrance to sophanem dungeon during Contact!
        const val MOLE_WARN_VB = 3853          // Vars.VARBIT_WARNING_MOLE_3853                before digging into mole lair
        const val SECUR_WARN_VB = 3854         // Vars.VARBIT_WARNING_STRONGHOLD_SECURITY_3854 before going deeper into SoS
        const val POH_WARN_VB = 3855           // Vars.VARBIT_WARNING_POH_3855                 before leaving dropped items behind in your POH
        const val REVENT_DROP_WARN_VB = 3856   // Vars.VARBIT_WARNING_REVENT_3856              before leaving dropped items behind in a random event
        const val WILDY_WARN_VB = 3857         // Vars.VARBIT_WARNING_WILDY_3857
        const val TROLL_WILDY_WARN_VB = 3858   // Vars.VARBIT_WARNING_WILDY_TROLL_3858         before taking the trollheim agility shortcut into wildy
        const val OBSERVATORY_WARN_VB = 3859   // Vars.VARBIT_WARNING_OBSERVATORY_3859         before entering the observatory dungeon
        const val SHANTAY_WARN_VB = 3860       // Vars.VARBIT_WARNING_SHANTAY_3860             before crossing through shantay pass
        const val ICY_WARN_VB = 3861           // Vars.VARBIT_WARNING_ICE_PATH_3861            before entering the ice path during DT
        const val WATCHTOWER_WARN_VB = 3862    // Vars.VARBIT_WARNING_OGRE_ENCLAVE_3862        before entering ogre enclave in gu'tanoth during watchtower quest
        const val LUM_CAVE_WARN_VB = 3863      // Vars.VARBIT_WARNING_LUMBY_SWAMP_3863         before entering the cave in lumbridge swamp
        const val HAM_WARN_VB = 3864           // Vars.VARBIT_WARNING_WATERMILL_CELLAR_3864    before entering the goblin mines via watermill cellar during DttD
        const val GOB_RING_WARN_VB = 3865      // Vars.VARBIT_WARNING_FAIRY_RING_3865          before using a fairy ring to go to a dark area (Dorgesh-Kaan ring I think)
        const val LUM_CELLAR_WARN_VB = 3866    // Vars.VARBIT_WARNING_LUMBY_CAVE_3866          before accessing the lumbridge swamp cave via castle basement or light creature area
        const val ELID_WARN_VB = 3867          // Vars.VARBIT_WARNING_ELID_GENIE_3867          before entering the genie's cave during spirits of the elid
        const val GOB_KALPHITE_WARN_VB = 3868  // Vars.VARBIT_WARNING_KALPHITE_GOBLIN_3868     before entering the shortcut from kalphite hive to Dorgesh-Kaan South Dungeon
        const val GOB_EXIT_WARN_VB = 3869      // Vars.VARBIT_WARNING_DORGESH_KAAN_3869        before exiting from Dorgesh-Kaan
        const val SWAMP_WARN_VB = 3870         // Vars.VARBIT_WARNING_SWAMP_3870               before entering Mort Myre swamp
        const val RANGE_GUILD_WARN_VB = 3871   // Vars.VARBIT_WARNING_RANGING_GUILD_3871       before going up the tower in the ranging guild to play the archer murdering minigame
        const val PLATEAU_WARN_VB = 3872       // Vars.VARBIT_WARNING_DEATH_PLATEAU_3872       before entering death plateau
        const val GWD_WILDY_WARN_VB = 3946     // Vars.VARBIT_WARNING_WILDY_GWD_3946           before exit from gwd to wildy
        const val DUEL_WARN_VB = 4132          // Vars.VARBIT_WARNING_DUEL_ARENA_4132          before starting a duel
        const val BH_WARN_VB = 4199            // Vars.VARBIT_WARNING_BOUNTY_HUNTER_4199       before entering BH crater
        const val CHAOS_EAST_WARN_VB = 4307    // Vars.VARBIT_WARNING_CHAOS_TUNNELS_4307       before entering chaos tunnels
        const val CHAOS_CENTRAL_WARN_VB = 4308 // Vars.VARBIT_WARNING_CHAOS_TUNNELS_4308       before entering chaos tunnels
        const val CHAOS_WEST_WARN_VB = 4309    // Vars.VARBIT_WARNING_CHAOS_TUNNELS_4309       before entering chaos tunnels
        const val CLAN_SAFE_WARN_VB = 5294     // Vars.VARBIT_WARNING_CLAN_WARS_SAFE_5294      this is only 1 bit TODO: figure out how this works
        const val CLAN_DANGER_WARN_VB = 5295   // Vars.VARBIT_WARNING_CLAN_WARS_DANGER_5295    this is only 1 bit TODO: figure out how this works
        const val CORP_WARN_VB = 5366          // Vars.VARBIT_WARNING_CORPOREAL_BEAST_5366     before entering corp's lair
        const val PVP_WARN_VB = 5396           // Vars.VARBIT_WARNING_PVP_WORLD_5396           iface 744 (the login screen) child 242, upon selecting a PVP world

        /**
         * Toggles the state of a warning varbit.
         *
         * @param player The player performing the toggle.
         * @param varbit The varbit ID associated with the warning.
         */
        fun toggle(player: Player, varbit: Int) {
            val currentValue = getVarbit(player, varbit)

            // you can't toggle if the value is 0-5
            // the value should be incremented each time the player opens the interface
            if (currentValue < 6) {
                // I don't know if this text is authentic, it was inherited from Vexia.
                sendMessage(player, "You cannot toggle the warning screen on or off. You need to go to the area it")
                sendMessage(player, "is linked to enough times to have the option to do so.")
                return
            }

            // toggles between 6 and 7 (six seven haha)
            val newValue = if (currentValue == 6) 7 else 6
            setVarbit(player, varbit, newValue)

            val warningEnabled = newValue == 6
            sendMessage(player, "You have toggled this warning screen ${if (warningEnabled) "on" else "off"}. You will " + if (warningEnabled) "see this interface again." else "no longer see this warning screen.")
        }

        /**
         * Checks if a warning is currently enabled (showing).
         */
        @JvmStatic
        fun isWarningEnabled(player: Player, varbit: Int): Boolean {
            val value = getVarbit(player, varbit)
            return value in 0..6
        }

        /**
         * Increments the varbit tracking this warning screen.
         * Varbit must be 6 before you can toggle the warning off.
         */
        fun incrementWarningCounter(player: Player, varbit: Int) {
            val value = getVarbit(player, varbit)
            if (value < 6) setVarbit(player, varbit, value + 1, true)
            player.debug("Current counter for warning screen varbit ($varbit): ${value}")
        }

    }
}

/*
 * I wasn't able to easily categorize these, I am missing a few still I think (PVP worlds and clan wars?)
 * Components.CWS_WARNING_21_561 // kalphite queen, I don't think you can turn this one off?
 * Components.CWS_WARNING_2_562  // very dark!
 * Components.CWS_WARNING_14_567 // very dark in there, go in without light?
 * Components.CWS_WARNING_3_568  // very dark!
 * Components.CWS_WARNING_16_569 // very dark down there, no light
 * Components.CWS_WARNING_17_570 // dark cave, no light, want to go down?
 * Components.CWS_WARNING_19_571 // dark tunnel
 * Components.CWS_WARNING_12_573 // run, but dangerous
 * Components.CWS_WARNING_1_574  // dangerous area
 * Components.CWS_WARNING_18_577 // dark tunnel
 */

/**
 * The various warning interface buttons and the varbits that track if they can be toggled on and off at the Doomsayer.
 * See WildernessInterface.kt and WildernessDitchListener.kt for an example of implementation.
 */
enum class Warnings(val buttonId: Int, val varbit: Int) {
    DAG_KING(50, DoomsayerWarningToggle.DK_WARN_VB),             // Components.CWS_WARNING_4_579  TODO: Implement
    LUM_SWAMP(51, DoomsayerWarningToggle.LUM_CAVE_WARN_VB),      //                               TODO: Implement
    STR_SEC(52, DoomsayerWarningToggle.SECUR_WARN_VB),           //                               TODO: Implement
    MOLE(53, DoomsayerWarningToggle.MOLE_WARN_VB),               // Components.CWS_WARNING_13_572 TODO: Implement
    REVENT(54, DoomsayerWarningToggle.REVENT_DROP_WARN_VB),      // Components.CWS_WARNING_6_566  TODO: Implement
    POH(55, DoomsayerWarningToggle.POH_WARN_VB),                 // Components.CWS_WARNING_5_563  TODO: Implement
    CONTACT(56, DoomsayerWarningToggle.CONTACT_WARN_VB),         //                               TODO: Implement
    ICY(57, DoomsayerWarningToggle.ICY_WARN_VB),                 // Components.CWS_WARNING_11_327 TODO: Implement
    HAM(58, DoomsayerWarningToggle.HAM_WARN_VB),                 //                               TODO: Implement
    KAAN_FAIRY(59, DoomsayerWarningToggle.GOB_RING_WARN_VB),     // Components.CWS_WARNING_15_578 TODO: Implement
    PLATEAU(71, DoomsayerWarningToggle.PLATEAU_WARN_VB),         // Components.CWS_WARNING_24_581 TODO: Implement
    CELLAR(60, DoomsayerWarningToggle.LUM_CELLAR_WARN_VB),       //                               TODO: Implement
    SWAMP(61, DoomsayerWarningToggle.SWAMP_WARN_VB),             // Components.CWS_WARNING_20_580 TODO: Implement
    OBSERV(62, DoomsayerWarningToggle.OBSERVATORY_WARN_VB),      // Components.CWS_WARNING_9_560  TODO: Implement
    ELID(64, DoomsayerWarningToggle.ELID_WARN_VB),               //                               TODO: Implement
    SHANTAY(63, DoomsayerWarningToggle.SHANTAY_WARN_VB),         // Components.CWS_WARNING_10_565 TODO: Implement
    WATCHTOWER(65, DoomsayerWarningToggle.WATCHTOWER_WARN_VB),   //                               TODO: Implement
    RANGING(70, DoomsayerWarningToggle.RANGE_GUILD_WARN_VB),     // Components.CWS_WARNING_23_564 TODO: Implement
    TROLLHEIM(66, DoomsayerWarningToggle.TROLL_WILDY_WARN_VB),   // Components.CWS_WARNING_8_576  TODO: Implement
    WILDITCH(67, DoomsayerWarningToggle.WILDY_WARN_VB),          // Components.WILDERNESS_WARNING_382
    KAAN_EXIT(68, DoomsayerWarningToggle.GOB_EXIT_WARN_VB),      //                               TODO: Implement
    KAAN_KALPH(69, DoomsayerWarningToggle.GOB_KALPHITE_WARN_VB), //                               TODO: Implement
    GWD_AGIL(72, DoomsayerWarningToggle.GWD_WILDY_WARN_VB),      // Components.CWS_WARNING_25_600 TODO: Implement
    DUEL(73, DoomsayerWarningToggle.DUEL_WARN_VB),               // Components.CWS_WARNING_26_627 TODO: Implement
    BH(74, DoomsayerWarningToggle.BH_WARN_VB),                   // Components.BOUNTY_WARNING_657 TODO: Implement
    CHAOS_E(75, DoomsayerWarningToggle.CHAOS_EAST_WARN_VB),      // Components.CWS_WARNING_27_676 TODO: Implement
    CHAOS_C(76, DoomsayerWarningToggle.CHAOS_CENTRAL_WARN_VB),   // Components.CWS_WARNING_28_677 TODO: Implement
    CHAOS_W(77, DoomsayerWarningToggle.CHAOS_WEST_WARN_VB),      // Components.CWS_WARNING_29_678 TODO: Implement
    CORP(78, DoomsayerWarningToggle.CORP_WARN_VB),               // Components.CWS_WARNING_30_650 TODO: Implement
    CLAN_SAFE(79, DoomsayerWarningToggle.CLAN_SAFE_WARN_VB),     //                               TODO: Implement
    CLAN_DANGER(80, DoomsayerWarningToggle.CLAN_DANGER_WARN_VB), //                               TODO: Implement
    PVP_WORLD(81, DoomsayerWarningToggle.PVP_WARN_VB);           //                               TODO: Implement

    companion object {
        fun forButton(buttonId: Int): Warnings? = values().firstOrNull { it.buttonId == buttonId }
    }
}