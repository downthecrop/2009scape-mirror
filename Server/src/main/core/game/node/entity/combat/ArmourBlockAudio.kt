package core.game.node.entity.combat

import core.api.playAudio
import core.game.container.impl.EquipmentContainer
import core.game.node.entity.player.Player
import core.game.node.item.Item
import org.rs09.consts.Items
import org.rs09.consts.Sounds

object ArmourBlockAudio {
    private val HUMAN = intArrayOf(Sounds.HUMAN_BLOCK_1_511)
    private val WOODEN_SHIELD = intArrayOf(
        Sounds.WOOD_ARMOUR3_1_2756,
        Sounds.WOOD_ARMOUR3_2_2757,
        Sounds.WOOD_ARMOUR3_3_2758,
        Sounds.WOOD_ARMOUR3_4_2759,
        Sounds.WOOD_ARMOUR3_5_2760,
    )
    private val KITE_SHIELD = intArrayOf(
        Sounds.SWORDCLASH6_1_2746,
        Sounds.SWORDCLASH6_2_2747,
        Sounds.SWORDCLASH6_3_2748,
        Sounds.SWORDCLASH6_4_2749,
        Sounds.SWORDCLASH6_5_2750,
    )
    private val SPIKED_SHIELD = intArrayOf(
        Sounds.SWORDCLASH5_1_2948,
        Sounds.SWORDCLASH5_2_2949,
        Sounds.SWORDCLASH5_3_2950,
        Sounds.SWORDCLASH5_4_2951,
        Sounds.SWORDCLASH5_5_2952,
    )
    private val DRAGON_SHIELD = intArrayOf(
        Sounds.DRAGON_SHIELD_1_2958,
        Sounds.DRAGON_SHIELD_2_2959,
        Sounds.DRAGON_SHIELD_3_2960,
        Sounds.DRAGON_SHIELD_4_2961,
        Sounds.DRAGON_SHIELD_5_2962,
    )
    private val GRANITE_SHIELD = intArrayOf(
        Sounds.GRANITE_SHIELD_1_2963,
        Sounds.GRANITE_SHIELD_2_2964,
        Sounds.GRANITE_SHIELD_3_2965,
        Sounds.GRANITE_SHIELD_4_2966,
        Sounds.GRANITE_SHIELD_5_2967,
    )
    private val CRYSTAL_SHIELD = intArrayOf(
        Sounds.CRYSTAL_ARMOUR_4_30,
        Sounds.CRYSTAL_ARMOUR_1_1345,
        Sounds.CRYSTAL_ARMOUR_2_1349,
        Sounds.CRYSTAL_ARMOUR_3_1350,
        Sounds.CRYSTAL_ARMOUR_5_2968,
    )

    private val TORAG_DHAROK_BODY = intArrayOf(
        Sounds.TORAG_BREASTPLATE_1_2366,
        Sounds.TORAG_BREASTPLATE_2_2367,
        Sounds.TORAG_BREASTPLATE_3_2368,
        Sounds.TORAG_BREASTPLATE_4_2369,
        Sounds.TORAG_BREASTPLATE_5_2370,
    )
    private val GUTHAN_BODY = intArrayOf(
        Sounds.GUTHAN_BREASTPLATE_1_2352,
        Sounds.GUTHAN_BREASTPLATE_2_2354,
        Sounds.GUTHAN_BREASTPLATE_3_2355,
        Sounds.GUTHAN_BREASTPLATE_4_2356,
        Sounds.GUTHAN_BREASTPLATE_5_2357,
    )
    private val KARIL_BODY = intArrayOf(
        Sounds.KARIL_SPIKEBODY_1_2358,
        Sounds.KARIL_SPIKEBODY_2_2359,
        Sounds.KARIL_SPIKEBODY_3_2360,
        Sounds.KARIL_SPIKEBODY_4_2364,
        Sounds.KARIL_SPIKEBODY_5_2365,
    )
    private val VERAC_BODY = intArrayOf(Sounds.VERAC_BRASSARD1_2371)
    private val PLATEBODY = intArrayOf(
        Sounds.STEEL_1_2772,
        Sounds.STEEL_2_2777,
        Sounds.STEEL_3_2778,
        Sounds.STEEL_4_2779,
        Sounds.STEEL_5_2780,
    )
    private val DRAGON_BODY = intArrayOf(
        Sounds.DRAGON_ARMOUR_1_2791,
        Sounds.DRAGON_ARMOUR_2_2792,
        Sounds.DRAGON_ARMOUR_3_2793,
        Sounds.DRAGON_ARMOUR_4_2794,
        Sounds.DRAGON_ARMOUR_5_2795,
    )
    private val DRAGON_CHAINBODY = intArrayOf(
        Sounds.DRAGON_MAIL_1_2796,
        Sounds.DRAGON_MAIL_2_2797,
        Sounds.DRAGON_MAIL_3_2798,
        Sounds.DRAGON_MAIL_4_2799,
        Sounds.DRAGON_MAIL_5_2800,
    )
    private val MAIL = intArrayOf(
        Sounds.SWORD_HIT2_MAIL_1_2761,
        Sounds.SWORD_HIT2_MAIL_2_2762,
        Sounds.SWORD_HIT2_MAIL_3_2763,
        Sounds.SWORD_HIT2_MAIL_4_2764,
        Sounds.SWORD_HIT2_MAIL_5_2765,
    )
    private val VOID_TOP = intArrayOf(
        Sounds.SWORD_HIT2_1_2766,
        Sounds.SWORD_HIT2_2_2767,
        Sounds.SWORD_HIT2_3_2768,
        Sounds.SWORD_HIT2_4_2769,
        Sounds.SWORD_HIT2_5_2770,
    )
    private val LEATHER_BODY = intArrayOf(
        Sounds.LEATHER_HIT_1_2811,
        Sounds.LEATHER_HIT_2_2812,
        Sounds.LEATHER_HIT_3_2813,
        Sounds.LEATHER_HIT_4_2814,
        Sounds.LEATHER_HIT_5_2815,
    )
    private val GRANITE_BODY = intArrayOf(
        Sounds.STONE_ARMOUR1_31,
        Sounds.STONE_ARMOUR2_32,
        Sounds.STONE_ARMOUR3_33,
        Sounds.STONE_ARMOUR4_2846,
        Sounds.STONE_ARMOUR5_2847,
    )
    private val ROCK_SHELL_BODY = intArrayOf(
        Sounds.DAGGANOTH_PLATE_BODY_1_2327,
        Sounds.DAGGANOTH_PLATE_BODY_2_2328,
        Sounds.DAGGANOTH_PLATE_BODY_3_2329,
        Sounds.DAGGANOTH_PLATE_BODY_4_2334,
        Sounds.DAGGANOTH_PLATE_BODY_5_2335,
    )
    private val SPINED_BODY = intArrayOf(
        Sounds.DAGGANOTH_RANGE_BODY_1_2337,
        Sounds.DAGGANOTH_RANGE_BODY_2_2338,
        Sounds.DAGGANOTH_RANGE_BODY_3_2339,
        Sounds.DAGGANOTH_RANGE_BODY_4_2341,
        Sounds.DAGGANOTH_RANGE_BODY_5_2342,
    )
    private val SKELETAL_BODY = intArrayOf(
        Sounds.DAGGANOTH_SHELL_BODY_1_2343,
        Sounds.DAGGANOTH_SHELL_BODY_2_2345,
        Sounds.DAGGANOTH_SHELL_BODY_3_2347,
        Sounds.DAGGANOTH_SHELL_BODY_4_2349,
        Sounds.DAGGANOTH_SHELL_BODY_5_2351,
    )
    private val TORSO = intArrayOf(
        Sounds.SWORDCLASH3_1_2831,
        Sounds.SWORDCLASH3_2_2832,
        Sounds.SWORDCLASH3_3_2833,
        Sounds.SWORDCLASH3_4_2834,
        Sounds.SWORDCLASH3_5_2835,
    )
    private val CHESTPLATE = intArrayOf(
        Sounds.BLADE2_1_2841,
        Sounds.BLADE2_2_2842,
        Sounds.BLADE2_3_2843,
        Sounds.BLADE2_4_2844,
        Sounds.BLADE2_5_2845,
    )

    fun play(player: Player) {
        val shield = player.equipment[EquipmentContainer.SLOT_SHIELD]
        val body = player.equipment[EquipmentContainer.SLOT_CHEST]

        val sounds = shield?.let(::shieldSounds)
            ?: body?.let(::bodySounds)
            ?: HUMAN

        playAudio(player, sounds.random())
    }

    private fun shieldSounds(item: Item): IntArray? = when (item.id) {
        Items.TOKTZ_KET_XIL_6524,
        Items.GRANITE_SHIELD_3122,
        Items.GRANITE_SHIELD_13788 -> GRANITE_SHIELD
        Items.WOODEN_SHIELD_1171,
        Items.FREMENNIK_SHIELD_3758,
        Items.FREMENNIK_ROUND_SHIELD_10826 -> WOODEN_SHIELD
        Items.TRAINING_SHIELD_9704,
        Items.FALADOR_SHIELD_1_14577,
        Items.FALADOR_SHIELD_2_14578,
        Items.FALADOR_SHIELD_3_14579 -> KITE_SHIELD
        else -> shieldSoundsByName(item.name.lowercase())
    }

    private fun shieldSoundsByName(name: String): IntArray? = when {
        "crystal shield" in name -> CRYSTAL_SHIELD
        "broodoo shield" in name -> WOODEN_SHIELD
        "dragon sq shield" in name ||
            "anti-dragon shield" in name ||
            "dragonfire shield" in name -> DRAGON_SHIELD
        "kiteshield" in name ||
            "sq shield" in name ||
            "shield(h" in name -> KITE_SHIELD
        "spikeshield" in name ||
            "berserker shield" in name -> SPIKED_SHIELD
        else -> null
    }

    private fun bodySounds(item: Item): IntArray = when (item.id) {
        Items.VOID_KNIGHT_TOP_8839 -> VOID_TOP
        Items.DRAGON_PLATEBODY_14479,
        Items.DRAGON_PLATEBODY_14481 -> DRAGON_BODY
        Items.GRANITE_BODY_10564,
        Items.GRANITE_BODY_13785 -> GRANITE_BODY
        Items.ROCK_SHELL_PLATE_6129,
        Items.ROCK_SHELL_PLATE_13412 -> ROCK_SHELL_BODY
        Items.SPINED_BODY_6133,
        Items.SPINED_BODY_13415 -> SPINED_BODY
        Items.SKELETAL_TOP_6139,
        Items.SKELETAL_TOP_13418 -> SKELETAL_BODY
        Items.YAK_HIDE_ARMOUR_10822,
        Items.SNAKESKIN_BODY_6322,
        Items.THIRD_AGE_RANGE_TOP_10330,
        Items.THIRD_AGE_RANGE_TOP_13544 -> LEATHER_BODY
        Items.FIGHTER_TORSO_10551 -> TORSO
        Items.ARMADYL_CHESTPLATE_11720,
        Items.ARMADYL_CHESTPLATE_13456,
        Items.BANDOS_CHESTPLATE_11724,
        Items.BANDOS_CHESTPLATE_13458 -> CHESTPLATE
        else -> bodySoundsByName(item.name.lowercase())
    }

    private fun bodySoundsByName(name: String): IntArray = when {
        "torag's" in name ||
            "dharok's" in name -> TORAG_DHAROK_BODY
        "guthan's" in name -> GUTHAN_BODY
        "karil's" in name -> KARIL_BODY
        "verac's" in name -> VERAC_BODY
        "platebody" in name ||
            "hauberk" in name -> PLATEBODY
        "dragon chainbody" in name -> DRAGON_CHAINBODY
        "chainbody" in name ||
            "robetop" in name ||
            "ahrim's top" in name -> MAIL
        "leather body" in name ||
            "studded body" in name ||
            "d'hide" in name ||
            "dragonhide" in name -> LEATHER_BODY
        else -> HUMAN
    }
}
