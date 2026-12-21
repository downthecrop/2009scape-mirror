package content.global.skill.construction

import core.game.node.entity.player.Player
import core.game.node.item.Item
import org.rs09.consts.Scenery
import org.rs09.consts.Items

/**
 * Represents the decorations.
 * @author Emperor, Player Name
 */
enum class Decoration {
    /**
     * Garden centrepiece decorations.
     */
    PORTAL(arrayOf(Scenery.PORTAL_13405), 8168, 1, 100, arrayOf(Item(Items.IRON_BAR_2351, 10))),
    ROCK(arrayOf(Scenery.ROCK_13406), 8169, 5, 100, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 5))),
    POND(arrayOf(Scenery.POND_13407), 8170, 10, 100, arrayOf(Item(Items.SOFT_CLAY_1761, 10))),
    IMP_STATUE(arrayOf(Scenery.IMP_STATUE_13408), 8171, 15, 150, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 5), Item(Items.SOFT_CLAY_1761, 5))),
    SMALL_OBELISK(arrayOf(Scenery.SMALL_OBELISK_42004), 14657, 41, 676, arrayOf(Item(Items.MARBLE_BLOCK_8786), Item(Items.SPIRIT_SHARDS_12183, 1000), Item(Items.CRIMSON_CHARM_12160, 10), Item(Items.BLUE_CHARM_12163, 10))),
    DUNGEON_ENTRANCE(arrayOf(Scenery.DUNGEON_ENTRANCE_13409), 8172, 70, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786))),

    /**
     * Garden big tree decorations.
     */
    BIG_DEAD_TREE(arrayOf(Scenery.BIG_DEAD_TREE_13411), 8173, 5, 31, arrayOf(Item(Items.BAGGED_DEAD_TREE_8417)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_TREE(arrayOf(Scenery.BIG_TREE_13412), 8174, 10, 44, arrayOf(Item(Items.BAGGED_NICE_TREE_8419)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_OAK_TREE(arrayOf(Scenery.BIG_OAK_TREE_13413), 8175, 15, 70, arrayOf(Item(Items.BAGGED_OAK_TREE_8421)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_WILLOW_TREE(arrayOf(Scenery.BIG_WILLOW_TREE_13414), 8176, 30, 100, arrayOf(Item(Items.BAGGED_WILLOW_TREE_8423)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_MAPLE_TREE(arrayOf(Scenery.BIG_MAPLE_TREE_13415), 8177, 45, 122, arrayOf(Item(Items.BAGGED_MAPLE_TREE_8425)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_YEW_TREE(arrayOf(Scenery.BIG_YEW_TREE_13416), 8178, 60, 141, arrayOf(Item(Items.BAGGED_YEW_TREE_8427)), arrayOf(Items.WATERING_CAN8_5340)),
    BIG_MAGIC_TREE(arrayOf(Scenery.BIG_MAGIC_TREE_13417), 8179, 75, 223, arrayOf(Item(Items.BAGGED_MAGIC_TREE_8429)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Garden tree decorations.
     */
    DEAD_TREE(arrayOf(Scenery.DEAD_TREE_13418), 8173, 5, 31, arrayOf(Item(Items.BAGGED_DEAD_TREE_8417)), arrayOf(Items.WATERING_CAN8_5340)),
    TREE(arrayOf(Scenery.TREE_13419), 8174, 10, 44, arrayOf(Item(Items.BAGGED_NICE_TREE_8419)), arrayOf(Items.WATERING_CAN8_5340)),
    OAK_TREE(arrayOf(Scenery.OAK_TREE_13420), 8175, 15, 70, arrayOf(Item(Items.BAGGED_OAK_TREE_8421)), arrayOf(Items.WATERING_CAN8_5340)),
    WILLOW_TREE(arrayOf(Scenery.WILLOW_TREE_13421), 8176, 30, 100, arrayOf(Item(Items.BAGGED_WILLOW_TREE_8423)), arrayOf(Items.WATERING_CAN8_5340)),
    MAPLE_TREE(arrayOf(Scenery.MAPLE_TREE_13423), 8177, 45, 122, arrayOf(Item(Items.BAGGED_MAPLE_TREE_8425)), arrayOf(Items.WATERING_CAN8_5340)),
    YEW_TREE(arrayOf(Scenery.YEW_TREE_13422), 8178, 60, 141, arrayOf(Item(Items.BAGGED_YEW_TREE_8427)), arrayOf(Items.WATERING_CAN8_5340)),
    MAGIC_TREE(arrayOf(Scenery.MAGIC_TREE_13424), 8179, 75, 223, arrayOf(Item(Items.BAGGED_MAGIC_TREE_8429)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Garden big plant 1 decorations.
     */
    FERN(arrayOf(Scenery.FERN_13425), 8186, 1, 31, arrayOf(Item(Items.BAGGED_PLANT_1_8431)), arrayOf(Items.WATERING_CAN8_5340)),
    BUSH(arrayOf(Scenery.BUSH_13426), 8187, 6, 70, arrayOf(Item(Items.BAGGED_PLANT_2_8433)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_PLANT(arrayOf(Scenery.TALL_PLANT_13427), 8188, 12, 100, arrayOf(Item(Items.BAGGED_PLANT_3_8435)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Garden big plant 2 decorations.
     */
    SHORT_PLANT(arrayOf(Scenery.SHORT_PLANT_13428), 8189, 1, 31, arrayOf(Item(Items.BAGGED_PLANT_1_8431)), arrayOf(Items.WATERING_CAN8_5340)),
    LARGE_LEAF_PLANT(arrayOf(Scenery.LARGE_LEAF_PLANT_13429), 8190, 6, 70, arrayOf(Item(Items.BAGGED_PLANT_2_8433)), arrayOf(Items.WATERING_CAN8_5340)),
    HUGE_PLANT(arrayOf(Scenery.HUGE_PLANT_13430), 8191, 12, 100, arrayOf(Item(Items.BAGGED_PLANT_3_8435)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Garden small plant 1 decorations.
     */
    PLANT(arrayOf(Scenery.PLANT_13431), 8180, 1, 31, arrayOf(Item(Items.BAGGED_PLANT_1_8431)), arrayOf(Items.WATERING_CAN8_5340)),
    SMALL_FERN(arrayOf(Scenery.SMALL_FERN_13432), 8181, 6, 70, arrayOf(Item(Items.BAGGED_PLANT_2_8433)), arrayOf(Items.WATERING_CAN8_5340)),
    FERN_SP(arrayOf(Scenery.FERN_SP_13433), 8182, 12, 100, arrayOf(Item(Items.BAGGED_PLANT_3_8435)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Garden small plant 2 decorations.
     */
    DOCK_LEAF(arrayOf(Scenery.DOCK_LEAF_13434), 8183, 1, 31, arrayOf(Item(Items.BAGGED_PLANT_1_8431)), arrayOf(Items.WATERING_CAN8_5340)),
    THISTLE(arrayOf(Scenery.THISTLE_13435), 8184, 6, 70, arrayOf(Item(Items.BAGGED_PLANT_2_8433)), arrayOf(Items.WATERING_CAN8_5340)),
    REEDS(arrayOf(Scenery.REEDS_13436), 8185, 12, 100, arrayOf(Item(Items.BAGGED_PLANT_3_8435)), arrayOf(Items.WATERING_CAN8_5340)),

    /**
     * Parlour chair spot
     */
    CRUDE_CHAIR(arrayOf(Scenery.CRUDE_CHAIR_13581), 8309, 1, 58, arrayOf(Item(Items.PLANK_960, 2)), flatpackId = Items.CRUDE_WOODEN_CHAIR_8496),
    WOODEN_CHAIR(arrayOf(Scenery.WOODEN_CHAIR_13582), 8310, 8, 87, arrayOf(Item(Items.PLANK_960, 3)), flatpackId = Items.WOODEN_CHAIR_8498),
    ROCKING_CHAIR(arrayOf(Scenery.ROCKING_CHAIR_13583), 8311, 14, 87, arrayOf(Item(Items.PLANK_960, 3)), flatpackId = Items.ROCKING_CHAIR_8500),
    OAK_CHAIR(arrayOf(Scenery.OAK_CHAIR_13584), 8312, 19, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2)), flatpackId = Items.OAK_CHAIR_8502),
    OAK_ARMCHAIR(arrayOf(Scenery.OAK_ARMCHAIR_13585), 8313, 26, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3)), flatpackId = Items.OAK_ARMCHAIR_8504),
    TEAK_ARMCHAIR(arrayOf(Scenery.TEAK_ARMCHAIR_13586), 8314, 35, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2)), flatpackId = Items.TEAK_ARMCHAIR_8506),
    MAHOGANY_ARMCHAIR(arrayOf(Scenery.MAHOGANY_ARMCHAIR_13587), 8315, 50, 280, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2)), flatpackId = Items.MAHOGANY_ARMCHAIR_8508),

    /**
     * Rugs rugs rugs
     */
    BROWN_RUG_CORNER(arrayOf(Scenery.BROWN_RUG_CORNER_13588), 8316, 2, 30, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 2))),
    RED_RUG_CORNER(arrayOf(Scenery.RED_RUG_CORNER_13591), 8317, 13, 60, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4))),
    OPULENT_RUG_CORNER(arrayOf(Scenery.OPULENT_RUG_CORNER_13594), 8318, 65, 360, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4), Item(Items.GOLD_LEAF_8784))),
    BROWN_RUG_END(arrayOf(Scenery.BROWN_RUG_END_13589), 8316, 2, 30, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 2))),
    RED_RUG_END(arrayOf(Scenery.RED_RUG_END_13592), 8317, 13, 60, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4))),
    OPULENT_RUG_END(arrayOf(Scenery.OPULENT_RUG_END_13595), 8318, 65, 360, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4), Item(Items.GOLD_LEAF_8784))),
    BROWN_RUG_CENTER(arrayOf(Scenery.BROWN_RUG_CENTER_13590), 8316, 2, 30, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 2))),
    RED_RUG_CENTER(arrayOf(Scenery.RED_RUG_CENTER_13593), 8317, 13, 60, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4))),
    OPULENT_RUG_CENTER(arrayOf(Scenery.OPULENT_RUG_CENTER_13596), 8318, 65, 360, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4), Item(Items.GOLD_LEAF_8784))),

    /**
     * Parlour fireplaces
     */
    CLAY_FIREPLACE(arrayOf(Scenery.CLAY_FIREPLACE_13609), 8325, 3, 30, arrayOf(Item(Items.SOFT_CLAY_1761, 3))),
    STONE_FIREPLACE(arrayOf(Scenery.STONE_FIREPLACE_13611), 8326, 33, 40, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 2))),
    MARBLE_FIREPLACE(arrayOf(Scenery.MARBLE_FIREPLACE_13613), 8327, 63, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786))),

    /**
     * Parlour curtain spot
     */
    TORN_CURTAINS(arrayOf(Scenery.TORN_CURTAINS_13603), 8322, 2, 132, arrayOf(Item(Items.PLANK_960, 3), Item(Items.BOLT_OF_CLOTH_8790, 3))),
    CURTAINS(arrayOf(Scenery.CURTAINS_13604), 8323, 18, 225, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.BOLT_OF_CLOTH_8790, 3))),
    OPULENT_CURTAINS(arrayOf(Scenery.OPULENT_CURTAINS_13605), 8324, 40, 315, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.BOLT_OF_CLOTH_8790, 3))),

    /**
     * Bookcases
     */
    WOODEN_BOOKCASE(arrayOf(Scenery.WOODEN_BOOKCASE_13597), 8319, 4, 115, arrayOf(Item(Items.PLANK_960, 4)), flatpackId = Items.WOODEN_BOOKCASE_8510),
    OAK_BOOKCASE(arrayOf(Scenery.OAK_BOOKCASE_13598), 8320, 29, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3)), flatpackId = Items.OAK_BOOKCASE_8512),
    MAHOGANY_BOOKCASE(arrayOf(Scenery.MAHOGANY_BOOKCASE_13599), 8321, 40, 420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3)), flatpackId = Items.MAHOGANY_BKCASE_8514),

    /**
     * Kitchen Beer Barrels
     */
    BASIC_BEER_BARREL(arrayOf(Scenery.BASIC_BEER_BARREL_13568), 8239, 7, 87, arrayOf(Item(Items.PLANK_960, 3)), flatpackId = Items.BEER_BARREL_8516),
    CIDER_BARREL(arrayOf(Scenery.CIDER_BARREL_13569), 8240, 12, 91, arrayOf(Item(Items.PLANK_960, 3), Item(Items.CIDER_5763, 8)), flatpackId = Items.CIDER_BARREL_8518),
    ASGARNIAN_ALE_BARREL(arrayOf(Scenery.ASGARNIAN_ALE_BARREL_13570), 8241, 18, 184, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.ASGARNIAN_ALE_1905, 8)), flatpackId = Items.ASGARNIAN_ALE_8520),
    GREENMANS_ALE_BARREL(arrayOf(Scenery.GREENMANS_ALE_BARREL_13571), 8242, 26, 184, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.GREENMANS_ALE_1909, 8)), flatpackId = Items.GREENMANS_ALE_8522),
    DRAGON_BITTER_BARREL(arrayOf(Scenery.DRAGON_BITTER_BARREL_13572), 8243, 36, 224, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.DRAGON_BITTER_1911, 8), Item(Items.STEEL_BAR_2353, 2)), flatpackId = Items.DRAGON_BITTER_8524),
    CHEFS_DELIGHT_BARREL(arrayOf(Scenery.CHEFS_DELIGHT_BARREL_13573), 8244, 48, 224, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.CHEFS_DELIGHT_5755, 8), Item(Items.STEEL_BAR_2353, 2)), flatpackId = Items.CHEFS_DELIGHT_8526),

    /**
     * Kitchen Tables!
     */
    KITCHEN_WOODEN_TABLE(arrayOf(Scenery.KITCHEN_WOODEN_TABLE_13577), 8246, 12, 87, arrayOf(Item(Items.PLANK_960, 3)), flatpackId = Items.WOOD_KITCHEN_TABLE_8528),
    KITCHEN_OAK_TABLE(arrayOf(Scenery.KITCHEN_OAK_TABLE_13578), 8247, 32, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3)), flatpackId = Items.OAK_KITCHEN_TABLE_8530),
    KITCHEN_TEAK_TABLE(arrayOf(Scenery.KITCHEN_TEAK_TABLE_13579), 8248, 52, 270, arrayOf(Item(Items.TEAK_PLANK_8780, 3)), flatpackId = Items.TEAK_KITCHEN_TABLE_8532),

    /**
     * Kitchen Stoves
     */
    BASIC_FIREPIT(arrayOf(Scenery.BASIC_FIREPIT_13528), 8216, 5, 40, arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353))),
    FIREPIT_WITH_HOOK(arrayOf(Scenery.FIREPIT_WITH_HOOK_13529), 8217, 11, 60, arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 2))),
    FIREPIT_WITH_POT(arrayOf(Scenery.FIREPIT_WITH_POT_13531), 8218, 17, 80, arrayOf(Item(Items.SOFT_CLAY_1761, 2), Item(Items.STEEL_BAR_2353, 3))),
    SMALL_OVEN(arrayOf(Scenery.SMALL_OVEN_13533), 8219, 24, 80, arrayOf(Item(Items.STEEL_BAR_2353, 4))),
    LARGE_OVEN(arrayOf(Scenery.LARGE_OVEN_13536), 8220, 29, 100, arrayOf(Item(Items.STEEL_BAR_2353, 5))),
    BASIC_RANGE(arrayOf(Scenery.BASIC_RANGE_13539), 8221, 34, 120, arrayOf(Item(Items.STEEL_BAR_2353, 6))),
    FANCY_RANGE(arrayOf(Scenery.FANCY_RANGE_13542), 8222, 42, 160, arrayOf(Item(Items.STEEL_BAR_2353, 8))),

    /**
     * Kitchen larders
     */
    WOODEN_LARDER(arrayOf(Scenery.WOODEN_LARDER_13565), 8233, 9, 228, arrayOf(Item(Items.PLANK_960, 8))),
    OAK_LARDER(arrayOf(Scenery.OAK_LARDER_13566), 8234, 33, 480, arrayOf(Item(Items.OAK_PLANK_8778, 8))),
    TEAK_LARDER(arrayOf(Scenery.TEAK_LARDER_13567), 8235, 43, 750, arrayOf(Item(Items.TEAK_PLANK_8780, 8), Item(Items.BOLT_OF_CLOTH_8790, 2))),

    /**
     * Kitchen shelves
     */
    WOODEN_SHELVES_1(arrayOf(Scenery.WOODEN_SHELVES_1_13545), 8223, 6, 87, arrayOf(Item(Items.PLANK_960, 3))),
    WOODEN_SHELVES_2(arrayOf(Scenery.WOODEN_SHELVES_2_13546), 8224, 12, 147, arrayOf(Item(Items.PLANK_960, 3), Item(Items.SOFT_CLAY_1761, 6))),
    WOODEN_SHELVES_3(arrayOf(Scenery.WOODEN_SHELVES_3_13547), 8225, 23, 147, arrayOf(Item(Items.PLANK_960, 3), Item(Items.SOFT_CLAY_1761, 6))),
    OAK_SHELVES_1(arrayOf(Scenery.OAK_SHELVES_1_13548), 8226, 34, 240, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.SOFT_CLAY_1761, 6))),
    OAK_SHELVES_2(arrayOf(Scenery.OAK_SHELVES_2_13549), 8227, 45, 240, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.SOFT_CLAY_1761, 6))),
    TEAK_SHELVES_1(arrayOf(Scenery.TEAK_SHELVES_1_13550), 8228, 56, 330, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SOFT_CLAY_1761, 6))),
    TEAK_SHELVES_2(arrayOf(Scenery.TEAK_SHELVES_2_13551), 8229, 67, 930, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SOFT_CLAY_1761, 6), Item(Items.GOLD_LEAF_8784, 2))),

    /**
     * Kitchen sinks
     */
    PUMP_AND_DRAIN(arrayOf(Scenery.PUMP_AND_DRAIN_13559), 8230, 7, 100, arrayOf(Item(Items.STEEL_BAR_2353, 5))),
    PUMP_AND_TUB(arrayOf(Scenery.PUMP_AND_TUB_13561), 8231, 27, 200, arrayOf(Item(Items.STEEL_BAR_2353, 10))),
    SINK(arrayOf(Scenery.SINK_13563), 8232, 47, 300, arrayOf(Item(Items.STEEL_BAR_2353, 15))),

    /**
     * Kitchen cat baskets/blankets
     */
    CAT_BLANKET(arrayOf(Scenery.CAT_BLANKET_13574), 8236, 5, 15, arrayOf(Item(Items.BOLT_OF_CLOTH_8790))),
    CAT_BASKET(arrayOf(Scenery.CAT_BASKET_13575), 8237, 19, 58, arrayOf(Item(Items.PLANK_960, 2))),
    CAT_BASKET_CUSHIONED(arrayOf(Scenery.CAT_BASKET_CUSHIONED_13576), 8238, 33, 58, arrayOf(Item(Items.PLANK_960, 2), Item(Items.WOOL_1737, 2))),

    /**
     * Dining room tables
     */
    DINING_TABLE_WOOD(arrayOf(Scenery.DINING_TABLE_WOOD_13293), 8246, 10, 115, arrayOf(Item(Items.PLANK_960, 4)), flatpackId = Items.WOOD_DINING_TABLE_8548),
    DINING_TABLE_OAK(arrayOf(Scenery.DINING_TABLE_OAK_13294), 8247, 22, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4)), flatpackId = Items.OAK_DINING_TABLE_8550),
    DINING_TABLE_CARVED_OAK(arrayOf(Scenery.DINING_TABLE_CARVED_OAK_13295), 8247, 31, 360, arrayOf(Item(Items.OAK_PLANK_8778, 6)), flatpackId = Items.CARVED_OAK_TABLE_8552),
    DINING_TABLE_TEAK(arrayOf(Scenery.DINING_TABLE_TEAK_13296), 8248, 38, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4)), flatpackId = Items.TEAK_TABLE_8554),
    DINING_TABLE_CARVED_TEAK(arrayOf(Scenery.DINING_TABLE_CARVED_TEAK_13297), 8248, 45, 600, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.BOLT_OF_CLOTH_8790, 4)), flatpackId = Items.CARVED_TEAK_TABLE_8556),
    DINING_TABLE_MAHOGANY(arrayOf(Scenery.DINING_TABLE_MAHOGANY_13298), 8120, 52, 840, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6)), flatpackId = Items.MAHOGANY_TABLE_8558),
    DINING_TABLE_OPULENT(arrayOf(Scenery.DINING_TABLE_OPULENT_13299), 8121, 72, 3100, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6), Item(Items.BOLT_OF_CLOTH_8790, 4), Item(Items.GOLD_LEAF_8784, 4), Item(Items.MARBLE_BLOCK_8786, 2)), flatpackId = Items.OPULENT_TABLE_8560),

    /**
     * Dining room benches
     */
    BENCH_WOODEN(arrayOf(Scenery.BENCH_WOODEN_13300), 8108, 10, 115, arrayOf(Item(Items.PLANK_960, 4)), flatpackId = Items.WOODEN_BENCH_8562),
    BENCH_OAK(arrayOf(Scenery.BENCH_OAK_13301), 8109, 22, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4)), flatpackId = Items.OAK_BENCH_8564),
    BENCH_CARVED_OAK(arrayOf(Scenery.BENCH_CARVED_OAK_13302), 8110, 31, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4)), flatpackId = Items.CARVED_OAK_BENCH_8566),
    BENCH_TEAK(arrayOf(Scenery.BENCH_TEAK_13303), 8111, 38, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4)), flatpackId = Items.TEAK_DINING_BENCH_8568),
    BENCH_CARVED_TEAK(arrayOf(Scenery.BENCH_CARVED_TEAK_13304), 8112, 44, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4)), flatpackId = Items.CARVED_TEAK_BENCH_8570),
    BENCH_MAHOGANY(arrayOf(Scenery.BENCH_MAHOGANY_13305), 8113, 52, 560, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6)), flatpackId = Items.MAHOGANY_BENCH_8572),
    BENCH_GILDED(arrayOf(Scenery.BENCH_GILDED_13306), 8114, 61, 1760, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784, 4)), flatpackId = Items.GILDED_BENCH_8574),

    /**
     * Dining room bell-pulls
     */
    ROPE_PULL(arrayOf(Scenery.ROPE_PULL_13307), 8099, 5, 15, arrayOf(Item(Items.ROPE_954), Item(Items.OAK_PLANK_8778))),
    BELL_PULL(arrayOf(Scenery.BELL_PULL_13308), 8100, 19, 58, arrayOf(Item(Items.TEAK_PLANK_8780), Item(Items.BOLT_OF_CLOTH_8790, 2))),
    FANCY_BELL_PULL(arrayOf(Scenery.FANCY_BELL_PULL_13309), 8101, 33, 58, arrayOf(Item(Items.TEAK_PLANK_8780), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.GOLD_LEAF_8784))),

    /**
     * Workshop workbenches
     */
    WORKBENCH_WOODEN(arrayOf(Scenery.WORKBENCH_WOODEN_13704), 8375, 17, 143, arrayOf(Item(Items.PLANK_960, 5))),
    WORKBENCH_OAK(arrayOf(Scenery.WORKBENCH_OAK_13705), 8376, 32, 300, arrayOf(Item(Items.OAK_PLANK_8778, 5))),
    WORKBENCH_STEEL_FRAME(arrayOf(Scenery.WORKBENCH_STEEL_FRAME_13706), 8377, 46, 440, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.STEEL_BAR_2353, 4))),
    WORKBENCH_WITH_VICE(arrayOf(Scenery.WORKBENCH_WITH_VICE_13707), 8378, 62, 750, arrayOf(Item(Items.STEEL_FRAMED_BENCH_8377), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),
    WORKBENCH_WITH_LATHE(arrayOf(Scenery.WORKBENCH_WITH_LATHE_13708), 8379, 77, 1000, arrayOf(Item(Items.OAK_WORKBENCH_8376), Item(Items.OAK_PLANK_8778, 2), Item(Items.STEEL_BAR_2353))),

    /**
     * Workshop stools (arrayOf(Scenery. * Workshop stools _)linked to workbench/crafting table hotspots)
     */
    WORKSHOP_STOOL(arrayOf(Scenery.WORKSHOP_STOOL_13719), -1, 1, 0),
    WORKSHOP_STOOL_OAK(arrayOf(Scenery.WORKSHOP_STOOL_OAK_13720), -1, 1, 0),

    /**
     * Workshop repair benches/stands
     */
    REPAIR_BENCH(arrayOf(Scenery.REPAIR_BENCH_13713), 8389, 15, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    WHETSTONE(arrayOf(Scenery.WHETSTONE_13714), 8390, 35, 260, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.LIMESTONE_BRICK_3420))),
    ARMOUR_STAND(arrayOf(Scenery.ARMOUR_STAND_13715), 8391, 55, 500, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.LIMESTONE_BRICK_3420))),

    /**
     * Workshop easels
     */
    PLUMING_STAND(arrayOf(Scenery.PLUMING_STAND_13716), 8392, 16, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    SHIELD_EASEL(arrayOf(Scenery.SHIELD_EASEL_13717), 8393, 41, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4))),
    BANNER_EASEL(arrayOf(Scenery.BANNER_EASEL_13718), 8394, 66, 510, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.BOLT_OF_CLOTH_8790, 2))),

    /**
     * Workshop crafting tables
     * TODO: These are upgradable hotspots, therefore crafting table 3 would require
     * crafting table 2 to be already built in that spot.
     */
    CRAFTING_TABLE_1(arrayOf(Scenery.CRAFTING_TABLE_1_13709), 8380, 16, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4))),
    CRAFTING_TABLE_2(arrayOf(Scenery.CRAFTING_TABLE_2_13710), 8381, 25, 1, arrayOf(Item(Items.MOLTEN_GLASS_1775))),
    CRAFTING_TABLE_3(arrayOf(Scenery.CRAFTING_TABLE_3_13711), 8382, 34, 2, arrayOf(Item(Items.MOLTEN_GLASS_1775, 2))),
    CRAFTING_TABLE_4(arrayOf(Scenery.CRAFTING_TABLE_4_13712), 8383, 42, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),

    /**
     * Workshop tool stores
     * These are also upgradable just like the tables above.
     */
    TOOL_STORE_1(arrayOf(Scenery.TOOL_STORE_1_13699), 8384, 15, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TOOL_STORE_2(arrayOf(Scenery.TOOL_STORE_2_13700), 8385, 25, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TOOL_STORE_3(arrayOf(Scenery.TOOL_STORE_3_13701), 8386, 35, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TOOL_STORE_4(arrayOf(Scenery.TOOL_STORE_4_13702), 8387, 44, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TOOL_STORE_5(arrayOf(Scenery.TOOL_STORE_5_13703), 8388, 55, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),

    /**
     * Wall-mounted decorations
     */
    OAK_DECORATION(arrayOf(Scenery.OAK_DECORATION_13606), 8102, 16, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TEAK_DECORATION(arrayOf(Scenery.TEAK_DECORATION_13608), 8103, 36, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2))),
    GILDED_DECORATION(arrayOf(Scenery.GILDED_DECORATION_13607), 8104, 56, 1020, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 2))),

    /**
     * Staircases.
     */
    OAK_STAIRCASE(arrayOf(Scenery.OAK_STAIRCASE_13497), 8249, 27, 680, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 4))),
    TEAK_STAIRCASE(arrayOf(Scenery.TEAK_STAIRCASE_13499), 8252, 48, 980, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 4))),
    SPIRAL_STAIRCASE(arrayOf(Scenery.SPIRAL_STAIRCASE_13503), 8258, 67, 1040, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.LIMESTONE_BRICK_3420, 7))),
    MARBLE_STAIRCASE(arrayOf(Scenery.MARBLE_STAIRCASE_13501), 8257, 82, 3200, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MARBLE_BLOCK_8786, 5))),
    MARBLE_SPIRAL(arrayOf(Scenery.MARBLE_SPIRAL_13505), 8259, 97, 4400, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.MARBLE_BLOCK_8786, 7))),

    /**
     * Staircases going down.
     */
    OAK_STAIRS_DOWN(arrayOf(Scenery.OAK_STAIRS_DOWN_13498), 8249, 27, 680, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 4))),
    TEAK_STAIRS_DOWN(arrayOf(Scenery.TEAK_STAIRS_DOWN_13500), 8252, 48, 980, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 4))),
    SPIRAL_STAIRS_DOWN(arrayOf(Scenery.SPIRAL_STAIRS_DOWN_13504), 8258, 67, 1040, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.LIMESTONE_BRICK_3420, 7))),
    MARBLE_STAIRS_DOWN(arrayOf(Scenery.MARBLE_STAIRS_DOWN_13502), 8257, 82, 3200, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MARBLE_BLOCK_8786, 5))),
    MARBLE_SPIRAL_DOWN(arrayOf(Scenery.MARBLE_SPIRAL_DOWN_13506), 8259, 97, 4400, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.MARBLE_BLOCK_8786, 7))),

    /**
     * Portal room decorations.
     */
    TEAK_PORTAL(arrayOf(Scenery.TEAK_PORTAL_13636), 8328, 50, 270, arrayOf(Item(Items.TEAK_PLANK_8780, 3))),
    MAHOGANY_PORTAL(arrayOf(Scenery.MAHOGANY_PORTAL_13637), 8329, 65, 420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3))),
    MARBLE_PORTAL(arrayOf(Scenery.MARBLE_PORTAL_13638), 8330, 80, 1500, arrayOf(Item(Items.MARBLE_BLOCK_8786, 3))),
    TELEPORT_FOCUS(arrayOf(Scenery.TELEPORT_FOCUS_13640), 8331, 50, 40, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 2))),
    GREATER_TELEPORT_FOCUS(arrayOf(Scenery.GREATER_TELEPORT_FOCUS_13641), 8332, 65, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786))),
    SCRYING_POOL(arrayOf(Scenery.SCRYING_POOL_13639), 8333, 80, 2000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 4))),
    TEAK_VARROCK_PORTAL(arrayOf(Scenery.TEAK_VARROCK_PORTAL_13615), isInvisibleNode = true),
    MAHOGANY_VARROCK_PORTAL(arrayOf(Scenery.MAHOGANY_VARROCK_PORTAL_13622), isInvisibleNode = true),
    MARBLE_VARROCK_PORTAL(arrayOf(Scenery.MARBLE_VARROCK_PORTAL_13629), isInvisibleNode = true),
    TEAK_LUMBRIDGE_PORTAL(arrayOf(Scenery.TEAK_LUMBRIDGE_PORTAL_13616), isInvisibleNode = true),
    MAHOGANY_LUMBRIDGE_PORTAL(arrayOf(Scenery.MAHOGANY_LUMBRIDGE_PORTAL_13623), isInvisibleNode = true),
    MARBLE_LUMBRIDGE_PORTAL(arrayOf(Scenery.MARBLE_LUMBRIDGE_PORTAL_13630), isInvisibleNode = true),
    TEAK_FALADOR_PORTAL(arrayOf(Scenery.TEAK_FALADOR_PORTAL_13617), isInvisibleNode = true),
    MAHOGANY_FALADOR_PORTAL(arrayOf(Scenery.MAHOGANY_FALADOR_PORTAL_13624), isInvisibleNode = true),
    MARBLE_FALADOR_PORTAL(arrayOf(Scenery.MARBLE_FALADOR_PORTAL_13631), isInvisibleNode = true),
    TEAK_CAMELOT_PORTAL(arrayOf(Scenery.TEAK_CAMELOT_PORTAL_13618), isInvisibleNode = true),
    MAHOGANY_CAMELOT_PORTAL(arrayOf(Scenery.MAHOGANY_CAMELOT_PORTAL_13625), isInvisibleNode = true),
    MARBLE_CAMELOT_PORTAL(arrayOf(Scenery.MARBLE_CAMELOT_PORTAL_13632), isInvisibleNode = true),
    TEAK_ARDOUGNE_PORTAL(arrayOf(Scenery.TEAK_ARDOUGNE_PORTAL_13619), isInvisibleNode = true),
    MAHOGANY_ARDOUGNE_PORTAL(arrayOf(Scenery.MAHOGANY_ARDOUGNE_PORTAL_13626), isInvisibleNode = true),
    MARBLE_ARDOUGNE_PORTAL(arrayOf(Scenery.MARBLE_ARDOUGNE_PORTAL_13633), isInvisibleNode = true),
    TEAK_YANILLE_PORTAL(arrayOf(Scenery.TEAK_YANILLE_PORTAL_13620), isInvisibleNode = true),
    MAHOGANY_YANILLE_PORTAL(arrayOf(Scenery.MAHOGANY_YANILLE_PORTAL_13627), isInvisibleNode = true),
    MARBLE_YANILLE_PORTAL(arrayOf(Scenery.MARBLE_YANILLE_PORTAL_13634), isInvisibleNode = true),
    TEAK_KHARYRLL_PORTAL(arrayOf(Scenery.TEAK_KHARYRLL_PORTAL_13621), isInvisibleNode = true),
    MAHOGANY_KHARYRLL_PORTAL(arrayOf(Scenery.MAHOGANY_KHARYRLL_PORTAL_13628), isInvisibleNode = true),
    MARBLE_KHARYRLL_PORTAL(arrayOf(Scenery.MARBLE_KHARYRLL_PORTAL_13635), isInvisibleNode = true),

    /**
     * Skill hall decorations.
     */
    MITHRIL_ARMOUR(arrayOf(Scenery.MITHRIL_ARMOUR_13491), 8270, 28, 135, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1)), refundItems = arrayOf(Item(Items.MITHRIL_FULL_HELM_1159, 1), Item(Items.MITHRIL_PLATEBODY_1121, 1), Item(Items.MITHRIL_PLATESKIRT_1085, 1))),
    ADAMANT_ARMOUR(arrayOf(Scenery.ADAMANT_ARMOUR_13492), 8271, 28, 150, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1)), refundItems = arrayOf(Item(Items.ADAMANT_FULL_HELM_1161, 1), Item(Items.ADAMANT_PLATEBODY_1123, 1), Item(Items.ADAMANT_PLATESKIRT_1091, 1))),
    RUNE_ARMOUR(arrayOf(Scenery.RUNE_ARMOUR_13493), 8272, 28, 165, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1)), refundItems = arrayOf(Item(Items.RUNE_FULL_HELM_1163, 1), Item(Items.RUNE_PLATEBODY_1127, 1), Item(Items.RUNE_PLATESKIRT_1093, 1))),
    CRAWLING_HAND(arrayOf(Scenery.CRAWLING_HAND_13481), 8260, 38, 211, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.CRAWLING_HAND_7982))),
    COCKATRICE_HEAD(arrayOf(Scenery.COCKATRICE_HEAD_13482), 8261, 38, 224, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.COCKATRICE_HEAD_7983))),
    BASILISK_HEAD(arrayOf(Scenery.BASILISK_HEAD_13483), 8262, 38, 243, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.BASILISK_HEAD_7984))),
    KURASK_HEAD(arrayOf(Scenery.KURASK_HEAD_13484), 8263, 58, 357, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.KURASK_HEAD_7985))),
    ABYSSAL_DEMON_HEAD(arrayOf(Scenery.ABYSSAL_DEMON_HEAD_13485), 8264, 58, 389, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.ABYSSAL_HEAD_7986))),
    KBD_HEAD(arrayOf(Scenery.KBD_HEAD_13486), 8265, 78, 1103, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784, 2), Item(Items.KBD_HEADS_7987))),
    KQ_HEAD(arrayOf(Scenery.KQ_HEAD_13487), 8266, 78, 1103, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784, 2), Item(Items.KQ_HEAD_7988))),
    MOUNTED_BASS(arrayOf(Scenery.MOUNTED_BASS_13488), 8267, 36, 151, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.BIG_BASS_7990))),
    MOUNTED_SWORDFISH(arrayOf(Scenery.MOUNTED_SWORDFISH_13489), 8268, 56, 230, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.BIG_SWORDFISH_7992))),
    MOUNTED_SHARK(arrayOf(Scenery.MOUNTED_SHARK_13490), 8269, 76, 350, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.BIG_SHARK_7994))),
    RUNE_CASE1(arrayOf(Scenery.RUNE_CASE1_13507), 8095, 41, 190, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.FIRE_RUNE_554, 1), Item(Items.AIR_RUNE_556, 1), Item(Items.EARTH_RUNE_557, 1), Item(Items.WATER_RUNE_555, 1))),
    RUNE_CASE2(arrayOf(Scenery.RUNE_CASE2_13508), 8095, 41, 212, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.BODY_RUNE_559, 1), Item(Items.COSMIC_RUNE_564, 1), Item(Items.CHAOS_RUNE_562, 1), Item(Items.NATURE_RUNE_561, 1))),

    /**
     * Games room decorations.
     */
    CLAY_STONE(arrayOf(Scenery.CLAY_STONE_13392), 8153, 39, 100, arrayOf(Item(Items.SOFT_CLAY_1761, 10))),
    LIMESTONE_STONE(arrayOf(Scenery.LIMESTONE_STONE_13393), 8154, 59, 200, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 10))),
    MARBLE_STONE(arrayOf(Scenery.MARBLE_STONE_13394), 8155, 79, 2000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 4))),
    HOOP_AND_STICK(arrayOf(Scenery.HOOP_AND_STICK_13398), 8162, 30, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    DARTBOARD(arrayOf(Scenery.DARTBOARD_13400), 8163, 54, 290, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.STEEL_BAR_2353))),
    ARCHERY_TARGET(arrayOf(Scenery.ARCHERY_TARGET_13402), 8164, 81, 600, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.STEEL_BAR_2353, 3))),
    BALANCE_1(arrayOf(Scenery.BALANCE_1_13395), 8156, 37, 176, arrayOf(Item(Items.FIRE_RUNE_554, 500), Item(Items.AIR_RUNE_556, 500), Item(Items.EARTH_RUNE_557, 500), Item(Items.WATER_RUNE_555, 500))),
    BALANCE_2(arrayOf(Scenery.BALANCE_2_13396), 8157, 57, 252, arrayOf(Item(Items.FIRE_RUNE_554, 1000), Item(Items.AIR_RUNE_556, 1000), Item(Items.EARTH_RUNE_557, 1000), Item(Items.WATER_RUNE_555, 1000))),
    BALANCE_3(arrayOf(Scenery.BALANCE_3_13397), 8158, 77, 356, arrayOf(Item(Items.FIRE_RUNE_554, 2000), Item(Items.AIR_RUNE_556, 2000), Item(Items.EARTH_RUNE_557, 2000), Item(Items.WATER_RUNE_555, 2000))),
    OAK_CHEST(arrayOf(Scenery.OAK_CHEST_13385), 8165, 34, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4))),
    TEAK_CHEST(arrayOf(Scenery.TEAK_CHEST_13387), 8166, 44, 660, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784))),
    MAHOGANY_CHEST(arrayOf(Scenery.MAHOGANY_CHEST_13389), 8167, 54, 860, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784))),
    JESTER(arrayOf(Scenery.JESTER_13390), 8159, 39, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    TREASURE_HUNT(arrayOf(Scenery.TREASURE_HUNT_13379), 8160, 49, 800, arrayOf(Item(Items.TEAK_PLANK_8780, 8), Item(Items.STEEL_BAR_2353, 4))),
    HANGMAN(arrayOf(Scenery.HANGMAN_13404), 8161, 59, 1200, arrayOf(Item(Items.TEAK_PLANK_8780, 12), Item(Items.STEEL_BAR_2353, 6))),

    /**
     * Combat room decorations.
     */
    BOXING_RING(arrayOf(Scenery.BOXING_RING_13129), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    FENCING_RING(arrayOf(Scenery.FENCING_RING_13133), 8024, 41, 570, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    COMBAT_RING(arrayOf(Scenery.COMBAT_RING_13137), 8025, 51, 630, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    BALANCE_BEAM_LEFT(arrayOf(Scenery.BALANCE_BEAM_LEFT_13143), 8027, 81, 1000, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 5))),
    BALANCE_BEAM_CENTER(arrayOf(Scenery.BALANCE_BEAM_CENTER_13142), 8027, 81, 1000, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 5))),
    BALANCE_BEAM_RIGHT(arrayOf(Scenery.BALANCE_BEAM_RIGHT_13144), 8027, 81, 1000, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 5))),
    RANGING_PEDESTALS(arrayOf(Scenery.RANGING_PEDESTALS_13147), 8026, 71, 720, arrayOf(Item(Items.TEAK_PLANK_8780, 8))),
    MAGIC_BARRIER(arrayOf(Scenery.MAGIC_BARRIER_13145), 8026, 71, 720, arrayOf(Item(Items.TEAK_PLANK_8780, 8))),
    NOTHING(arrayOf(Scenery.NOTHING_13721), 8027, 81, 1000, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 5))),
    NOTHING2(arrayOf(Scenery.NOTHING_13721), 8026, 71, 720, arrayOf(Item(Items.TEAK_PLANK_8780, 8))),
    INVISIBLE_WALL(arrayOf(Scenery.CR_INVISIBLE_WALL_15283), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    INVISIBLE_WALL2(arrayOf(Scenery.CR_INVISIBLE_WALL2_15284), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    INVISIBLE_WALL3(arrayOf(Scenery.CR_INVISIBLE_WALL3_15285), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    GLOVE_RACK(arrayOf(Scenery.GLOVE_RACK_13381), 8028, 34, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    WEAPONS_RACK(arrayOf(Scenery.WEAPONS_RACK_13382), 8029, 44, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2))),
    EXTRA_WEAPONS_RACK(arrayOf(Scenery.EXTRA_WEAPONS_RACK_13383), 8030, 54, 440, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.STEEL_BAR_2353, 4))),
    BOXING_MAT_CORNER(arrayOf(Scenery.BOXING_MAT_CORNER_13126), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    FENCING_MAT_CORNER(arrayOf(Scenery.FENCING_MAT_CORNER_13135), 8024, 41, 570, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    COMBAT_MAT_CORNER(arrayOf(Scenery.COMBAT_MAT_CORNER_13138), 8025, 51, 630, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    BOXING_MAT_SIDE(arrayOf(Scenery.BOXING_MAT_SIDE_13128), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    FENCING_MAT_SIDE(arrayOf(Scenery.FENCING_MAT_SIDE_13134), 8024, 41, 570, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    COMBAT_MAT_SIDE(arrayOf(Scenery.COMBAT_MAT_SIDE_13139), 8025, 51, 630, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    BOXING_MAT(arrayOf(Scenery.BOXING_MAT_13127), 8023, 32, 570, arrayOf(Item(Items.OAK_PLANK_8778, 6), Item(Items.BOLT_OF_CLOTH_8790, 4))),
    FENCING_MAT(arrayOf(Scenery.FENCING_MAT_13136), 8024, 41, 570, arrayOf(Item(Items.OAK_PLANK_8778, 8), Item(Items.BOLT_OF_CLOTH_8790, 6))),
    COMBAT_MAT(arrayOf(Scenery.COMBAT_MAT_13140), 8025, 51, 630, arrayOf(Item(Items.TEAK_PLANK_8780, 6), Item(Items.BOLT_OF_CLOTH_8790, 6))),

    /**
     * Formal garden decorations
     */
    GAZEBO(arrayOf(Scenery.GAZEBO_13477), 8192, 65, 1200, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 8), Item(Items.STEEL_BAR_2353, 4))),
    SMALL_FOUNTAIN(arrayOf(Scenery.SMALL_FOUNTAIN_13478), 8193, 71, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786))),
    LARGE_FOUNTAIN(arrayOf(Scenery.LARGE_FOUNTAIN_13479), 8194, 75, 1000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 2))),
    POSH_FOUNTAIN(arrayOf(Scenery.POSH_FOUNTAIN_13480), 8195, 81, 1500, arrayOf(Item(Items.MARBLE_BLOCK_8786, 3))),
    SUNFLOWER(arrayOf(Scenery.SUNFLOWER_13446), 8213, 66, 70, arrayOf(Item(Items.BAGGED_SUNFLOWER_8457)), arrayOf(Items.WATERING_CAN8_5340)),
    MARIGOLDS(arrayOf(Scenery.MARIGOLDS_13447), 8214, 71, 100, arrayOf(Item(Items.BAGGED_MARIGOLDS_8459)), arrayOf(Items.WATERING_CAN8_5340)),
    ROSES(arrayOf(Scenery.ROSES_13448), 8215, 76, 122, arrayOf(Item(Items.BAGGED_ROSES_8461)), arrayOf(Items.WATERING_CAN8_5340)),
    SUNFLOWER_BIG(arrayOf(Scenery.SUNFLOWER_BIG_13443), 8213, 66, 70, arrayOf(Item(Items.BAGGED_SUNFLOWER_8457)), arrayOf(Items.WATERING_CAN8_5340)),
    MARIGOLDS_BIG(arrayOf(Scenery.MARIGOLDS_BIG_13444), 8214, 71, 100, arrayOf(Item(Items.BAGGED_MARIGOLDS_8459)), arrayOf(Items.WATERING_CAN8_5340)),
    ROSES_BIG(arrayOf(Scenery.ROSES_BIG_13445), 8215, 76, 122, arrayOf(Item(Items.BAGGED_ROSES_8461)), arrayOf(Items.WATERING_CAN8_5340)),
    ROSEMARY(arrayOf(Scenery.ROSEMARY_13440), 8210, 66, 70, arrayOf(Item(Items.BAGGED_ROSEMARY_8451)), arrayOf(Items.WATERING_CAN8_5340)),
    DAFFODILS(arrayOf(Scenery.DAFFODILS_13441), 8211, 71, 100, arrayOf(Item(Items.BAGGED_DAFFODILS_8453)), arrayOf(Items.WATERING_CAN8_5340)),
    BLUEBELLS(arrayOf(Scenery.BLUEBELLS_13442), 8212, 76, 122, arrayOf(Item(Items.BAGGED_BLUEBELLS_8455)), arrayOf(Items.WATERING_CAN8_5340)),
    ROSEMARY_BIG(arrayOf(Scenery.ROSEMARY_BIG_13437), 8210, 66, 70, arrayOf(Item(Items.BAGGED_ROSEMARY_8451)), arrayOf(Items.WATERING_CAN8_5340)),
    DAFFODILS_BIG(arrayOf(Scenery.DAFFODILS_BIG_13438), 8211, 71, 100, arrayOf(Item(Items.BAGGED_DAFFODILS_8453)), arrayOf(Items.WATERING_CAN8_5340)),
    BLUEBELLS_BIG(arrayOf(Scenery.BLUEBELLS_BIG_13439), 8212, 76, 122, arrayOf(Item(Items.BAGGED_BLUEBELLS_8455)), arrayOf(Items.WATERING_CAN8_5340)),
    THORNY_HEDGE1(arrayOf(Scenery.THORNY_HEDGE1_13456), 8203, 56, 70, arrayOf(Item(Items.THORNY_HEDGE_8437)), arrayOf(Items.WATERING_CAN8_5340)),
    THORNY_HEDGE2(arrayOf(Scenery.THORNY_HEDGE2_13457), 8203, 56, 70, arrayOf(Item(Items.THORNY_HEDGE_8437)), arrayOf(Items.WATERING_CAN8_5340)),
    THORNY_HEDGE3(arrayOf(Scenery.THORNY_HEDGE3_13458), 8203, 56, 70, arrayOf(Item(Items.THORNY_HEDGE_8437)), arrayOf(Items.WATERING_CAN8_5340)),
    NICE_HEDGE1(arrayOf(Scenery.NICE_HEDGE1_13459), 8204, 60, 100, arrayOf(Item(Items.NICE_HEDGE_8439)), arrayOf(Items.WATERING_CAN8_5340)),
    NICE_HEDGE2(arrayOf(Scenery.NICE_HEDGE2_13461), 8204, 60, 100, arrayOf(Item(Items.NICE_HEDGE_8439)), arrayOf(Items.WATERING_CAN8_5340)),
    NICE_HEDGE3(arrayOf(Scenery.NICE_HEDGE3_13460), 8204, 60, 100, arrayOf(Item(Items.NICE_HEDGE_8439)), arrayOf(Items.WATERING_CAN8_5340)),
    SMALL_BOX_HEDGE1(arrayOf(Scenery.SMALL_BOX_HEDGE1_13462), 8205, 64, 122, arrayOf(Item(Items.SMALL_BOX_HEDGE_8441)), arrayOf(Items.WATERING_CAN8_5340)),
    SMALL_BOX_HEDGE2(arrayOf(Scenery.SMALL_BOX_HEDGE2_13464), 8205, 64, 122, arrayOf(Item(Items.SMALL_BOX_HEDGE_8441)), arrayOf(Items.WATERING_CAN8_5340)),
    SMALL_BOX_HEDGE3(arrayOf(Scenery.SMALL_BOX_HEDGE3_13463), 8205, 64, 122, arrayOf(Item(Items.SMALL_BOX_HEDGE_8441)), arrayOf(Items.WATERING_CAN8_5340)),
    TOPIARY_HEDGE1(arrayOf(Scenery.TOPIARY_HEDGE1_13465), 8206, 68, 141, arrayOf(Item(Items.TOPIARY_HEDGE_8443)), arrayOf(Items.WATERING_CAN8_5340)),
    TOPIARY_HEDGE2(arrayOf(Scenery.TOPIARY_HEDGE2_13467), 8206, 68, 141, arrayOf(Item(Items.TOPIARY_HEDGE_8443)), arrayOf(Items.WATERING_CAN8_5340)),
    TOPIARY_HEDGE3(arrayOf(Scenery.TOPIARY_HEDGE3_13466), 8206, 68, 141, arrayOf(Item(Items.TOPIARY_HEDGE_8443)), arrayOf(Items.WATERING_CAN8_5340)),
    FANCY_HEDGE1(arrayOf(Scenery.FANCY_HEDGE1_13468), 8207, 72, 158, arrayOf(Item(Items.FANCY_HEDGE_8445)), arrayOf(Items.WATERING_CAN8_5340)),
    FANCY_HEDGE2(arrayOf(Scenery.FANCY_HEDGE2_13470), 8207, 72, 158, arrayOf(Item(Items.FANCY_HEDGE_8445)), arrayOf(Items.WATERING_CAN8_5340)),
    FANCY_HEDGE3(arrayOf(Scenery.FANCY_HEDGE3_13469), 8207, 72, 158, arrayOf(Item(Items.FANCY_HEDGE_8445)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_FANCY_HEDGE1(arrayOf(Scenery.TALL_FANCY_HEDGE1_13471), 8208, 76, 223, arrayOf(Item(Items.TALL_FANCY_HEDGE_8447)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_FANCY_HEDGE2(arrayOf(Scenery.TALL_FANCY_HEDGE2_13473), 8208, 76, 223, arrayOf(Item(Items.TALL_FANCY_HEDGE_8447)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_FANCY_HEDGE3(arrayOf(Scenery.TALL_FANCY_HEDGE3_13472), 8208, 76, 223, arrayOf(Item(Items.TALL_FANCY_HEDGE_8447)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_BOX_HEDGE1(arrayOf(Scenery.TALL_BOX_HEDGE1_13474), 8209, 80, 316, arrayOf(Item(Items.TALL_BOX_HEDGE_8449)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_BOX_HEDGE2(arrayOf(Scenery.TALL_BOX_HEDGE2_13476), 8209, 80, 316, arrayOf(Item(Items.TALL_BOX_HEDGE_8449)), arrayOf(Items.WATERING_CAN8_5340)),
    TALL_BOX_HEDGE3(arrayOf(Scenery.TALL_BOX_HEDGE3_13475), 8209, 80, 316, arrayOf(Item(Items.TALL_BOX_HEDGE_8449)), arrayOf(Items.WATERING_CAN8_5340)),
    BOUNDARY_STONES(arrayOf(Scenery.BOUNDARY_STONES_13449), 8196, 55, 100, arrayOf(Item(Items.SOFT_CLAY_1761, 10))),
    WOODEN_FENCE(arrayOf(Scenery.WOODEN_FENCE_13450), 8197, 59, 280, arrayOf(Item(Items.PLANK_960, 10))),
    STONE_WALL(arrayOf(Scenery.STONE_WALL_13451), 8198, 63, 200, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 10))),
    IRON_RAILINGS(arrayOf(Scenery.IRON_RAILINGS_13452), 8199, 67, 220, arrayOf(Item(Items.IRON_BAR_2351, 10), Item(Items.LIMESTONE_BRICK_3420, 6))),
    PICKET_FENCE(arrayOf(Scenery.PICKET_FENCE_13453), 8200, 71, 640, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 2))),
    GARDEN_FENCE(arrayOf(Scenery.GARDEN_FENCE_13454), 8201, 75, 940, arrayOf(Item(Items.TEAK_PLANK_8780, 10), Item(Items.STEEL_BAR_2353, 2))),
    MARBLE_WALL(arrayOf(Scenery.MARBLE_WALL_13455), 8202, 79, 4000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 10))),

    /**
     * Bedroom decorations.
     */
    WOODEN_BED(arrayOf(Scenery.WOODEN_BED_13148), 8031, 20, 117, arrayOf(Item(Items.PLANK_960, 3), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.WOODEN_BED_8576),
    OAK_BED(arrayOf(Scenery.OAK_BED_13149), 8032, 30, 210, arrayOf(Item(Items.OAK_PLANK_8778, 3), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.OAK_BED_8578),
    LARGE_OAK_BED(arrayOf(Scenery.LARGE_OAK_BED_13150), 8033, 34, 330, arrayOf(Item(Items.OAK_PLANK_8778, 5), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.LARGE_OAK_BED_8580),
    TEAK_BED(arrayOf(Scenery.TEAK_BED_13151), 8034, 40, 300, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.TEAK_BED_8582),
    LARGE_TEAK_BED(arrayOf(Scenery.LARGE_TEAK_BED_13152), 8035, 45, 480, arrayOf(Item(Items.TEAK_PLANK_8780, 5), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.LARGE_TEAK_BED_8584),
    FOUR_POSTER(arrayOf(Scenery.FOUR_POSTER_13153), 8036, 53, 450, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.BOLT_OF_CLOTH_8790, 2)), flatpackId = Items.FOUR_POSTER_8586),
    GILDED_FOUR_POSTER(arrayOf(Scenery.GILDED_FOUR_POSTER_13154), 8037, 60, 1330, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.GOLD_LEAF_8784, 2)), flatpackId = Items.GILDED_4_POSTER_8588),
    OAK_CLOCK(arrayOf(Scenery.OAK_CLOCK_13169), 8052, 25, 142, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.CLOCKWORK_8792)), flatpackId = Items.OAK_CLOCK_8590),
    TEAK_CLOCK(arrayOf(Scenery.TEAK_CLOCK_13170), 8053, 55, 202, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.CLOCKWORK_8792)), flatpackId = Items.TEAK_CLOCK_8592),
    GILDED_CLOCK(arrayOf(Scenery.GILDED_CLOCK_13171), 8054, 85, 602, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.CLOCKWORK_8792), Item(Items.GOLD_LEAF_8784)), flatpackId = Items.GILDED_CLOCK_8594),
    SHAVING_STAND(arrayOf(Scenery.SHAVING_STAND_13162), 8045, 21, 30, arrayOf(Item(Items.PLANK_960), Item(Items.MOLTEN_GLASS_1775)), flatpackId = Items.SHAVING_STAND_8596),
    OAK_SHAVING_STAND(arrayOf(Scenery.OAK_SHAVING_STAND_13163), 8046, 29, 61, arrayOf(Item(Items.OAK_PLANK_8778), Item(Items.MOLTEN_GLASS_1775)), flatpackId = Items.OAK_SHAVING_STAND_8598),
    OAK_DRESSER(arrayOf(Scenery.OAK_DRESSER_13164), 8047, 37, 121, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.MOLTEN_GLASS_1775)), flatpackId = Items.OAK_DRESSER_8600),
    TEAK_DRESSER(arrayOf(Scenery.TEAK_DRESSER_13165), 8048, 46, 181, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775)), flatpackId = Items.TEAK_DRESSER_8602),
    FANCY_TEAK_DRESSER(arrayOf(Scenery.FANCY_TEAK_DRESSER_13166), 8049, 56, 182, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775, 2)), flatpackId = Items.FANCY_TEAK_DRESSER_8604),
    MAHOGANY_DRESSER(arrayOf(Scenery.MAHOGANY_DRESSER_13167), 8050, 64, 281, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.MOLTEN_GLASS_1775)), flatpackId = Items.MAHOGANY_DRESSER_8606),
    GILDED_DRESSER(arrayOf(Scenery.GILDED_DRESSER_13168), 8051, 74, 582, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.MOLTEN_GLASS_1775, 2), Item(Items.GOLD_LEAF_8784)), flatpackId = Items.GILDED_DRESSER_8608),
    SHOE_BOX(arrayOf(Scenery.SHOE_BOX_13155), 8038, 20, 58, arrayOf(Item(Items.PLANK_960, 2)), flatpackId = Items.SHOE_BOX_8610),
    OAK_DRAWERS(arrayOf(Scenery.OAK_DRAWERS_13156), 8039, 27, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2)), flatpackId = Items.OAK_DRAWERS_8612),
    OAK_WARDROBE(arrayOf(Scenery.OAK_WARDROBE_13157), 8040, 39, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3)), flatpackId = Items.OAK_WARDROBE_8614),
    TEAK_DRAWERS(arrayOf(Scenery.TEAK_DRAWERS_13158), 8041, 51, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2)), flatpackId = Items.TEAK_DRAWERS_8616),
    TEAK_WARDROBE(arrayOf(Scenery.TEAK_WARDROBE_13159), 8042, 63, 270, arrayOf(Item(Items.TEAK_PLANK_8780, 3)), flatpackId = Items.TEAK_WARDROBE_8618),
    MAHOGANY_WARDROBE(arrayOf(Scenery.MAHOGANY_WARDROBE_13160), 8043, 75, 420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2)), flatpackId = Items.MAHOGANY_DROBE_8620),
    GILDED_WARDROBE(arrayOf(Scenery.GILDED_WARDROBE_13161), 8044, 87, 720, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784)), flatpackId = Items.GILDED_WARDROBE_8622),

    /**
     * Quest hall decorations.
     */
    ANTIDRAGON_SHIELD(arrayOf(Scenery.ANTIDRAGON_SHIELD_13522), 8282, 47, 280, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ANTI_DRAGON_SHIELD_1540)), refundItems = arrayOf(Item(Items.ANTI_DRAGON_SHIELD_1540))),
    AMULET_OF_GLORY(arrayOf(Scenery.AMULET_OF_GLORY_13523), 8283, 47, 290, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.AMULET_OF_GLORY_1704)), refundItems = arrayOf(Item(Items.AMULET_OF_GLORY_1704)), reqsText = arrayOf("Teak plank: 3", "Amulet of Glory", "(uncharged): 1", "")),
    CAPE_OF_LEGENDS(arrayOf(Scenery.CAPE_OF_LEGENDS_13524), 8284, 47, 300, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.CAPE_OF_LEGENDS_1052)), refundItems = arrayOf(Item(Items.CAPE_OF_LEGENDS_1052))),
    KING_ARTHUR(arrayOf(Scenery.KING_ARTHUR_13510), 8285, 35, 211, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ARTHUR_PORTRAIT_7995))),
    ELENA(arrayOf(Scenery.ELENA_13511), 8286, 35, 211, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.ELENA_PORTRAIT_7996))),
    GIANT_DWARF(arrayOf(Scenery.GIANT_DWARF_13512), 8287, 35, 211, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.KELDAGRIM_PORTRAIT_7997))),
    MISCELLANIANS(arrayOf(Scenery.MISCELLANIANS_13513), 8288, 35, 311, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.MISC_PORTRAIT_7998))),
    LUMBRIDGE(arrayOf(Scenery.LUMBRIDGE_13517), 8289, 44, 314, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.LUMBRIDGE_PAINTING_8002))),
    THE_DESERT(arrayOf(Scenery.THE_DESERT_13514), 8290, 44, 314, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.DESERT_PAINTING_7999))),
    MORYTANIA(arrayOf(Scenery.MORYTANIA_13518), 8291, 44, 314, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.MORYTANIA_PAINTING_8003))),
    KARAMJA(arrayOf(Scenery.KARAMJA_13516), 8292, 65, 464, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.KARAMJA_PAINTING_8001))),
    ISAFDAR(arrayOf(Scenery.ISAFDAR_13515), 8293, 65, 464, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.ISAFDAR_PAINTING_8000))),
    SILVERLIGHT(arrayOf(Scenery.SILVERLIGHT_13519), 8279, 42, 187, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SILVERLIGHT_2402)), refundItems = arrayOf(Item(Items.SILVERLIGHT_2402))),
    EXCALIBUR(arrayOf(Scenery.EXCALIBUR_13521), 8280, 42, 194, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.EXCALIBUR_35)), refundItems = arrayOf(Item(Items.EXCALIBUR_35))),
    DARKLIGHT(arrayOf(Scenery.DARKLIGHT_13520), 8281, 42, 202, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.DARKLIGHT_6746)), refundItems = arrayOf(Item(Items.DARKLIGHT_6746))),
    SMALL_MAP(arrayOf(Scenery.SMALL_MAP_13525), 8294, 38, 211, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.SMALL_MAP_8004))),
    MEDIUM_MAP(arrayOf(Scenery.MEDIUM_MAP_13526), 8295, 58, 451, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.MEDIUM_MAP_8005))),
    LARGE_MAP(arrayOf(Scenery.LARGE_MAP_13527), 8296, 78, 591, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.LARGE_MAP_8006))),

    /**
     * Study decorations.
     */
    GLOBE(arrayOf(Scenery.GLOBE_13649), 8341, 41, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3))),
    ORNAMENTAL_GLOBE(arrayOf(Scenery.ORNAMENTAL_GLOBE_13650), 8342, 50, 270, arrayOf(Item(Items.TEAK_PLANK_8780, 3))),
    LUNAR_GLOBE(arrayOf(Scenery.LUNAR_GLOBE_13651), 8343, 59, 570, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.GOLD_LEAF_8784))),
    CELESTIAL_GLOBE(arrayOf(Scenery.CELESTIAL_GLOBE_13652), 8344, 68, 570, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.GOLD_LEAF_8784))),
    ARMILLARY_SPHERE(arrayOf(Scenery.ARMILLARY_SPHERE_13653), 8345, 77, 960, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784, 2), Item(Items.STEEL_BAR_2353, 4))),
    SMALL_ORREY(arrayOf(Scenery.SMALL_ORREY_13654), 8346, 86, 1320, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 3))),
    LARGE_ORREY(arrayOf(Scenery.LARGE_ORREY_13655), 8347, 95, 1420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 5))),
    OAK_LECTERN(arrayOf(Scenery.OAK_LECTERN_13642), 8334, 40, 60, arrayOf(Item(Items.OAK_PLANK_8778))),
    EAGLE_LECTERN(arrayOf(Scenery.EAGLE_LECTERN_13643), 8335, 47, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    DEMON_LECTERN(arrayOf(Scenery.DEMON_LECTERN_13644), 8336, 47, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TEAK_EAGLE_LECTERN(arrayOf(Scenery.TEAK_EAGLE_LECTERN_13645), 8337, 57, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2))),
    TEAK_DEMON_LECTERN(arrayOf(Scenery.TEAK_DEMON_LECTERN_13646), 8338, 57, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2))),
    MAHOGANY_EAGLE_LECTERN(arrayOf(Scenery.MAHOGANY_EAGLE_LECTERN_13647), 8339, 67, 580, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784))),
    MAHOGANY_DEMON_LECTERN(arrayOf(Scenery.MAHOGANY_DEMON_LECTERN_13648), 8340, 67, 580, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.GOLD_LEAF_8784))),
    CRYSTAL_BALL(arrayOf(Scenery.CRYSTAL_BALL_13659), 8351, 42, 280, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.UNPOWERED_ORB_567))),
    ELEMENTAL_SPHERE(arrayOf(Scenery.ELEMENTAL_SPHERE_13660), 8352, 54, 580, arrayOf(Item(Items.TEAK_PLANK_8780, 3), Item(Items.UNPOWERED_ORB_567), Item(Items.GOLD_LEAF_8784))),
    CRYSTAL_OF_POWER(arrayOf(Scenery.CRYSTAL_OF_POWER_13661), 8353, 66, 890, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.UNPOWERED_ORB_567), Item(Items.GOLD_LEAF_8784, 2))),
    ALCHEMICAL_CHART(arrayOf(Scenery.ALCHEMICAL_CHART_13662), 8354, 43, 30, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 2))),
    ASTRONOMICAL_CHART(arrayOf(Scenery.ASTRONOMICAL_CHART_13663), 8355, 63, 45, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 3))),
    INFERNAL_CHART(arrayOf(Scenery.INFERNAL_CHART_13664), 8356, 83, 60, arrayOf(Item(Items.BOLT_OF_CLOTH_8790, 4))),
    TELESCOPE1(arrayOf(Scenery.TELESCOPE1_13656), 8348, 44, 121, arrayOf(Item(Items.OAK_PLANK_8778, 2), Item(Items.MOLTEN_GLASS_1775))),
    TELESCOPE2(arrayOf(Scenery.TELESCOPE2_13657), 8349, 64, 181, arrayOf(Item(Items.TEAK_PLANK_8780, 2), Item(Items.MOLTEN_GLASS_1775))),
    TELESCOPE3(arrayOf(Scenery.TELESCOPE3_13658), 8350, 84, 580, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2), Item(Items.MOLTEN_GLASS_1775))),

    /**
     * Costume room decorations.
     */
    OAK_TREASURE_CHEST(arrayOf(Scenery.OAK_TREASURE_CHEST_18804), 9839, 48, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2)), flatpackId = Items.OAK_TREASURE_CHEST_9862),
    TEAK_TREASURE_CHEST(arrayOf(Scenery.TEAK_TREASURE_CHEST_18806), 9840, 66, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2)), flatpackId = Items.TEAK_TREAS_CHEST_9863),
    MAHOGANY_TREASURE_CHEST(arrayOf(Scenery.MAHOGANY_TREASURE_CHEST_18808), 9841, 84, 280, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2)), flatpackId = Items.MGANY_TREAS_CHEST_9864),
    OAK_ARMOUR_CASE(arrayOf(Scenery.OAK_ARMOUR_CASE_18778), 9826, 46, 180, arrayOf(Item(Items.OAK_PLANK_8778, 3)), flatpackId = Items.OAK_ARMOUR_CASE_9859),
    TEAK_ARMOUR_CASE(arrayOf(Scenery.TEAK_ARMOUR_CASE_18780), 9827, 64, 270, arrayOf(Item(Items.TEAK_PLANK_8780, 3)), flatpackId = Items.TEAK_ARMOUR_CASE_9860),
    MGANY_ARMOUR_CASE(arrayOf(Scenery.MGANY_ARMOUR_CASE_18782), 9828, 82, 420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3)), flatpackId = Items.MGANY_ARMR_CASE_9861),
    OAK_MAGIC_WARDROBE(arrayOf(Scenery.OAK_MAGIC_WARDROBE_18784), 9829, 42, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4)), flatpackId = Items.OAK_MAGIC_WARDROBE_9852),
    C_OAK_MAGIC_WARDROBE(arrayOf(Scenery.C_OAK_MAGIC_WARDROBE_18786), 9830, 51, 360, arrayOf(Item(Items.OAK_PLANK_8778, 6)), flatpackId = Items.CARVED_OAK_MAGIC_WARDROBE_9853),
    TEAK_MAGIC_WARDROBE(arrayOf(Scenery.TEAK_MAGIC_WARDROBE_18788), 9831, 60, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4)), flatpackId = Items.TEAK_MAGIC_WARDROBE_9854),
    C_TEAK_MAGIC_WARDROBE(arrayOf(Scenery.C_TEAK_MAGIC_WARDROBE_18790), 9832, 69, 540, arrayOf(Item(Items.TEAK_PLANK_8780, 6)), flatpackId = Items.CARVED_TEAK_MAGIC_WARDROBE_9855),
    MGANY_MAGIC_WARDROBE(arrayOf(Scenery.MGANY_MAGIC_WARDROBE_18792), 9833, 78, 560, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4)), flatpackId = Items.MAHOGANY_MAGIC_WARDROBE_9856),
    GILDED_MAGIC_WARDROBE(arrayOf(Scenery.GILDED_MAGIC_WARDROBE_18794), 9834, 87, 860, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784)), flatpackId = Items.GILDED_MAGIC_WARDROBE_9857),
    MARBLE_MAGIC_WARDROBE(arrayOf(Scenery.MARBLE_MAGIC_WARDROBE_18796), 9835, 96, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786)), flatpackId = Items.MARBLE_MAGIC_WARDROBE_9858),
    OAK_CAPE_RACK(arrayOf(Scenery.OAK_CAPE_RACK_18766), 9817, 54, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4)), flatpackId = Items.OAK_CAPE_RACK_9843),
    TEAK_CAPE_RACK(arrayOf(Scenery.TEAK_CAPE_RACK_18767), 9818, 63, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4)), flatpackId = Items.TEAK_CAPE_RACK_9844),
    MGANY_CAPE_RACK(arrayOf(Scenery.MGANY_CAPE_RACK_18768), 9819, 72, 560, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4)), flatpackId = Items.MGANY_CAPE_RACK_9845),
    GILDED_CAPE_RACK(arrayOf(Scenery.GILDED_CAPE_RACK_18769), 9820, 81, 860, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784)), flatpackId = Items.GILDED_CAPE_RACK_9846),
    MARBLE_CAPE_RACK(arrayOf(Scenery.MARBLE_CAPE_RACK_18770), 9821, 90, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786)), flatpackId = Items.MARBLE_CAPE_RACK_9847),
    MAGIC_CAPE_RACK(arrayOf(Scenery.MAGIC_CAPE_RACK_18771), 9822, 99, 1000, arrayOf(Item(Items.MAGIC_STONE_8788)), flatpackId = Items.MAGICAL_CAPE_RACK_9848),
    OAK_TOY_BOX(arrayOf(Scenery.OAK_TOY_BOX_18798), 9836, 50, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2)), flatpackId = Items.OAK_TOY_BOX_9849),
    TEAK_TOY_BOX(arrayOf(Scenery.TEAK_TOY_BOX_18800), 9837, 68, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2)), flatpackId = Items.TEAK_TOY_BOX_9850),
    MAHOGANY_TOY_BOX(arrayOf(Scenery.MAHOGANY_TOY_BOX_18802), 9838, 86, 280, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2)), flatpackId = Items.MAHOGANY_TOY_BOX_9851),
    OAK_COSTUME_BOX(arrayOf(Scenery.OAK_COSTUME_BOX_18772), 9823, 44, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2)), flatpackId = Items.OAK_COSTUME_BOX_9865),
    TEAK_COSTUME_BOX(arrayOf(Scenery.TEAK_COSTUME_BOX_18774), 9824, 62, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2)), flatpackId = Items.TEAK_COSTUME_BOX_9866),
    MAHOGANY_COSTUME_BOX(arrayOf(Scenery.FANCY_DRESS_BOX_18776), 9825, 80, 280, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 2)), flatpackId = Items.MAHOGANY_COS_BOX_9867),

    /**
     * Chapel decorations.
     */
    OAK_ALTAR(arrayOf(Scenery.OAK_ALTAR_13179), 8062, 45, 240, arrayOf(Item(Items.OAK_PLANK_8778, 4))),
    TEAK_ALTAR(arrayOf(Scenery.TEAK_ALTAR_13182), 8063, 50, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    CLOTH_ALTAR(arrayOf(Scenery.CLOTH_ALTAR_13185), 8064, 56, 390, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.BOLT_OF_CLOTH_8790, 2))),
    MAHOGANY_ALTAR(arrayOf(Scenery.MAHOGANY_ALTAR_13188), 8065, 60, 590, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.BOLT_OF_CLOTH_8790, 2))),
    LIMESTONE_ALTAR(arrayOf(Scenery.LIMESTONE_ALTAR_13191), 8066, 64, 910, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 6), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.LIMESTONE_BRICK_3420, 2))),
    MARBLE_ALTAR(arrayOf(Scenery.MARBLE_ALTAR_13194), 8067, 70, 1030, arrayOf(Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.BOLT_OF_CLOTH_8790, 2))),
    GILDED_ALTAR(arrayOf(Scenery.GILDED_ALTAR_13197), 8068, 75, 2230, arrayOf(Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.BOLT_OF_CLOTH_8790, 2), Item(Items.GOLD_LEAF_8784, 4))),
    SMALL_STATUE(arrayOf(Scenery.SMALL_STATUE_13271), 8082, 49, 40, arrayOf(Item(Items.LIMESTONE_BRICK_3420, 2))),
    MEDIUM_STATUE(arrayOf(Scenery.MEDIUM_STATUE_13272), 8083, 69, 500, arrayOf(Item(Items.MARBLE_BLOCK_8786))),
    LARGE_STATUE(arrayOf(Scenery.LARGE_STATUE_13282), 8084, 89, 1500, arrayOf(Item(Items.MARBLE_BLOCK_8786, 3))),
    WINDCHIMES(arrayOf(Scenery.WINDCHIMES_13214), 8079, 49, 323, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.STEEL_BAR_2353, 4))),
    BELLS(arrayOf(Scenery.BELLS_13215), 8080, 58, 480, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.STEEL_BAR_2353, 6))),
    ORGAN(arrayOf(Scenery.ORGAN_13216), 8081, 69, 680, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.STEEL_BAR_2353, 6))),
    SARADOMIN_SYMBOL(arrayOf(Scenery.SARADOMIN_SYMBOL_13172), 8055, 48, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    ZAMORAK_SYMBOL(arrayOf(Scenery.ZAMORAK_SYMBOL_13173), 8056, 48, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    GUTHIX_SYMBOL(arrayOf(Scenery.GUTHIX_SYMBOL_13174), 8057, 48, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    SARADOMIN_ICON(arrayOf(Scenery.SARADOMIN_ICON_13175), 8058, 59, 960, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784, 2))),
    ZAMORAK_ICON(arrayOf(Scenery.ZAMORAK_ICON_13176), 8059, 59, 960, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784, 2))),
    GUTHIX_ICON(arrayOf(Scenery.GUTHIX_ICON_13177), 8060, 59, 960, arrayOf(Item(Items.TEAK_PLANK_8780, 4), Item(Items.GOLD_LEAF_8784, 2))),
    ICON_OF_BOB(arrayOf(Scenery.ICON_OF_BOB_13178), 8061, 71, 1160, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784, 2))),
    STEEL_TORCHES(arrayOf(Scenery.STEEL_TORCHES_13202), 8070, 45, 80, arrayOf(Item(Items.STEEL_BAR_2353, 2))),
    WOODEN_TORCHES(arrayOf(Scenery.WOODEN_TORCHES_13200), 8069, 49, 58, arrayOf(Item(Items.PLANK_960, 2))),
    STEEL_CANDLESTICKS(arrayOf(Scenery.STEEL_CANDLESTICKS_13204), 8071, 53, 124, arrayOf(Item(Items.STEEL_BAR_2353, 6), Item(Items.CANDLE_36, 6))),
    GOLD_CANDLESTICKS(arrayOf(Scenery.GOLD_CANDLESTICKS_13206), 8072, 57, 46, arrayOf(Item(Items.GOLD_BAR_2357, 6), Item(Items.CANDLE_36, 6))),
    INCENSE_BURNERS(arrayOf(Scenery.INCENSE_BURNERS_13208), 8073, 61, 280, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.STEEL_BAR_2353, 2))),
    MAHOGANY_BURNERS(arrayOf(Scenery.MAHOGANY_BURNERS_13210), 8074, 65, 600, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.STEEL_BAR_2353, 2))),
    MARBLE_BURNERS(arrayOf(Scenery.MARBLE_BURNERS_13212), 8075, 69, 1600, arrayOf(Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.STEEL_BAR_2353, 2))),
    SHUTTERED_WINDOW(arrayOf(Scenery.SHUTTERED_WINDOW_13253, 13226, 13235, 13244, 13217, 13262), 8076, 49, 228, arrayOf(Item(Items.PLANK_960, 8))),
    DECORATIVE_WINDOW(arrayOf(Scenery.DECORATIVE_WINDOW_13254, 13227, 13236, 13245, 13218, 13263), 8077, 69, 200, arrayOf(Item(Items.MOLTEN_GLASS_1775, 8))),
    STAINED_GLASS(arrayOf(Scenery.STAINED_GLASS_13255, 13228, 13237, 13246, 13219, 13264), 8078, 89, 400, arrayOf(Item(Items.MOLTEN_GLASS_1775, 16))),

    /**
     * Throne room
     */
    OAK_THRONE(arrayOf(Scenery.OAK_THRONE_13665), 8357, 60, 800, arrayOf(Item(Items.OAK_PLANK_8778, 5), Item(Items.MARBLE_BLOCK_8786))),
    TEAK_THRONE(arrayOf(Scenery.TEAK_THRONE_13666), 8358, 67, 1450, arrayOf(Item(Items.TEAK_PLANK_8780, 5), Item(Items.MARBLE_BLOCK_8786, 2))),
    MAHOGANY_THRONE(arrayOf(Scenery.MAHOGANY_THRONE_13667), 8359, 74, 2200, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MARBLE_BLOCK_8786, 3))),
    GILDED_THRONE(arrayOf(Scenery.GILDED_THRONE_13668), 8360, 81, 1700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MARBLE_BLOCK_8786, 2), Item(Items.GOLD_LEAF_8784, 3))),
    SKELETON_THRONE(arrayOf(Scenery.SKELETON_THRONE_13669), 8361, 88, 7003, arrayOf(Item(Items.MAGIC_STONE_8788, 5), Item(Items.MARBLE_BLOCK_8786, 4), Item(Items.BONES_526, 5), Item(Items.SKULL_964, 2))),
    CRYSTAL_THRONE(arrayOf(Scenery.CRYSTAL_THRONE_13670), 8362, 95, 15000, arrayOf(Item(Items.MAGIC_STONE_8788, 15))),
    DEMONIC_THRONE(arrayOf(Scenery.DEMONIC_THRONE_13671), 8363, 99, 25000, arrayOf(Item(Items.MAGIC_STONE_8788, 25))),
    OAK_LEVER(arrayOf(Scenery.OAK_LEVER_13672), 8364, 68, 300, arrayOf(Item(Items.OAK_PLANK_8778, 5))),
    TEAK_LEVER(arrayOf(Scenery.TEAK_LEVER_13673), 8365, 78, 450, arrayOf(Item(Items.TEAK_PLANK_8780, 5))),
    MAHOGANY_LEVER(arrayOf(Scenery.MAHOGANY_LEVER_13674), 8366, 88, 700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5))),
    FLOOR_DECORATION(arrayOf(Scenery.FLOOR_DECORATION_13689, Scenery.FLOOR_DECORATION_13686, Scenery.FLOOR_DECORATION_13687, Scenery.FLOOR_DECORATION_13688, Scenery.FLOOR_DECORATION_13684, Scenery.FLOOR_DECORATION_13685), 8370, 61, 700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5))),
    STEEL_CAGE(arrayOf(Scenery.FLOOR_DECORATION_13689, Scenery.FLOOR_DECORATION_13686, Scenery.FLOOR_DECORATION_13687, Scenery.FLOOR_DECORATION_13688, Scenery.FLOOR_DECORATION_13684, Scenery.FLOOR_DECORATION_13685), 8371, 68, 1100, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.STEEL_BAR_2353, 20))),
    FLOOR_TRAP(arrayOf(Scenery.FLOOR_DECORATION_13689, Scenery.FLOOR_DECORATION_13686, Scenery.FLOOR_DECORATION_13687, Scenery.FLOOR_DECORATION_13688, Scenery.FLOOR_DECORATION_13684, Scenery.FLOOR_DECORATION_13685), 8372, 74, 770, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.CLOCKWORK_8792, 10))),
    MAGIC_CIRCLE(arrayOf(Scenery.FLOOR_DECORATION_13689, Scenery.FLOOR_DECORATION_13686, Scenery.FLOOR_DECORATION_13687, Scenery.FLOOR_DECORATION_13688, Scenery.FLOOR_DECORATION_13684, Scenery.FLOOR_DECORATION_13685), 8373, 82, 2700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MAGIC_STONE_8788, 2))),
    MAGIC_CAGE(arrayOf(Scenery.FLOOR_DECORATION_13689, Scenery.FLOOR_DECORATION_13686, Scenery.FLOOR_DECORATION_13687, Scenery.FLOOR_DECORATION_13688, Scenery.FLOOR_DECORATION_13684, Scenery.FLOOR_DECORATION_13685), 8374, 89, 4700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.MAGIC_STONE_8788, 4))),
    OAK_TRAPDOOR(arrayOf(Scenery.OAK_TRAPDOOR_13675), 8367, 68, 300, arrayOf(Item(Items.OAK_PLANK_8778, 5))),
    TEAK_TRAPDOOR(arrayOf(Scenery.TEAK_TRAPDOOR_13676), 8368, 78, 450, arrayOf(Item(Items.TEAK_PLANK_8780, 5))),
    MAHOGANY_TRAPDOOR(arrayOf(Scenery.MAHOGANY_TRAPDOOR_13677), 8369, 88, 700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5))),
    CARVED_TEAK_BENCH(arrayOf(Scenery.CARVED_TEAK_BENCH_13694), 8112, 44, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    MAHOGANY_BENCH(arrayOf(Scenery.MAHOGANY_BENCH_13695), 8113, 52, 560, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4))),
    GILDED_BENCH(arrayOf(Scenery.GILDED_BENCH_13696), 8114, 61, 1760, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 4), Item(Items.GOLD_LEAF_8784, 4))),
    OAK_DECO(arrayOf(Scenery.OAK_DECO_13798), 8102, 16, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    TEAK_DECO(arrayOf(Scenery.TEAK_DECO_13814), 8103, 36, 180, arrayOf(Item(Items.TEAK_PLANK_8780, 2))),
    GILDED_DECO(arrayOf(Scenery.GILDED_DECO_13782), 8104, 56, 1020, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3), Item(Items.GOLD_LEAF_8784, 2))),
    ROUND_SHIELD(arrayOf(Scenery.ROUND_SHIELD_13734), 8105, 66, 120, arrayOf(Item(Items.OAK_PLANK_8778, 2))),
    SQUARE_SHIELD(arrayOf(Scenery.SQUARE_SHIELD_13766), 8106, 76, 360, arrayOf(Item(Items.TEAK_PLANK_8780, 4))),
    KITE_SHIELD(arrayOf(Scenery.KITE_SHIELD_13750), 8107, 86, 420, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 3))),

    /**
     * Oubliette
     */
    SPIKES_MID(arrayOf(Scenery.SPIKES_MID_13334), 8302, 65, 623, arrayOf(Item(Items.STEEL_BAR_2353, 20), Item(Items.COINS_995, 50000))),
    SPIKES_SIDE(arrayOf(Scenery.SPIKES_SIDE_13335), 8302, 65, 623, arrayOf(Item(Items.STEEL_BAR_2353, 20), Item(Items.COINS_995, 50000))),
    SPIKES_CORNER(arrayOf(Scenery.SPIKES_CORNER_13336), 8302, 65, 623, arrayOf(Item(Items.STEEL_BAR_2353, 20), Item(Items.COINS_995, 50000))),
    SPIKES_FL(arrayOf(Scenery.FLOOR_13338), 8302, 65, 623, arrayOf(Item(Items.STEEL_BAR_2353, 20), Item(Items.COINS_995, 50000))),
    TENTACLE_MID(arrayOf(Scenery.TENTACLE_MID_13331), 8303, 71, 326, arrayOf(Item(Items.BUCKET_OF_WATER_1929, 20), Item(Items.COINS_995, 100000))),
    TENTACLE_SIDE(arrayOf(Scenery.TENTACLE_SIDE_13332), 8303, 71, 326, arrayOf(Item(Items.BUCKET_OF_WATER_1929, 20), Item(Items.COINS_995, 100000))),
    TENTACLE_CORNER(arrayOf(Scenery.TENTACLE_CORNER_13333), 8303, 71, 326, arrayOf(Item(Items.BUCKET_OF_WATER_1929, 20), Item(Items.COINS_995, 100000))),
    TENTACLE_FL(arrayOf(Scenery.FLOOR_13338), 8303, 71, 326, arrayOf(Item(Items.BUCKET_OF_WATER_1929, 20), Item(Items.COINS_995, 100000))),
    FP_FLOOR_MID(arrayOf(Scenery.FLOOR_13371), 8304, 77, 357, arrayOf(Item(Items.TINDERBOX_590, 20), Item(Items.COINS_995, 125000))),
    FP_FLOOR_SIDE(arrayOf(Scenery.FLOOR_13371), 8304, 77, 357, arrayOf(Item(Items.TINDERBOX_590, 20), Item(Items.COINS_995, 125000))),
    FP_FLOOR_CORNER(arrayOf(Scenery.FLOOR_13371), 8304, 77, 357, arrayOf(Item(Items.TINDERBOX_590, 20), Item(Items.COINS_995, 125000))),
    FLAME_PIT(arrayOf(Scenery.FLAME_PIT_13337), 8304, 77, 357, arrayOf(Item(Items.TINDERBOX_590, 20), Item(Items.COINS_995, 125000))),
    ROCNAR_FLOOR_MID(arrayOf(Scenery.FLOOR_13371), 8305, 83, 387, arrayOf(Item(Items.COINS_995, 150000))),
    ROCNAR_FLOOR_SIDE(arrayOf(Scenery.FLOOR_13371), 8305, 83, 387, arrayOf(Item(Items.COINS_995, 150000))),
    ROCNAR_FLOOR_CORNER(arrayOf(Scenery.FLOOR_13371), 8305, 83, 387, arrayOf(Item(Items.COINS_995, 150000))),
    ROCNAR(arrayOf(Scenery.ROCNAR_13373), 8305, 83, 387, arrayOf(Item(Items.COINS_995, 150000))),
    ROCNAR_FL(arrayOf(Scenery.FLOOR_13338), 8305, 83, 387, arrayOf(Item(Items.COINS_995, 150000))),
    OAK_CAGE(arrayOf(Scenery.OAK_CAGE_13313), 8297, 65, 640, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 2))),
    OAK_CAGE_DOOR(arrayOf(Scenery.OAK_CAGE_DOOR_13314), 8297, 65, 640, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 2))),
    OAK_STEEL_CAGE(arrayOf(Scenery.OAK_STEEL_CAGE_13316), 8298, 70, 800, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 10))),
    OAK_STEEL_CAGE_DOOR(arrayOf(Scenery.OAK_STEEL_CAGE_DOOR_13317), 8298, 70, 800, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 10))),
    STEEL_CAGE_OU(arrayOf(Scenery.STEEL_CAGE_OU_13319), 8299, 75, 400, arrayOf(Item(Items.STEEL_BAR_2353, 20))),
    STEEL_CAGE_DOOR(arrayOf(Scenery.STEEL_CAGE_DOOR_13320), 8299, 75, 400, arrayOf(Item(Items.STEEL_BAR_2353, 20))),
    SPIKED_CAGE(arrayOf(Scenery.SPIKED_CAGE_13322), 8300, 80, 500, arrayOf(Item(Items.STEEL_BAR_2353, 25))),
    SPIKED_CAGE_DOOR(arrayOf(Scenery.SPIKED_CAGE_DOOR_13323), 8300, 80, 500, arrayOf(Item(Items.STEEL_BAR_2353, 25))),
    BONE_CAGE(arrayOf(Scenery.BONE_CAGE_13325), 8301, 85, 603, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.BONES_526, 10))),
    BONE_CAGE_DOOR(arrayOf(Scenery.BONE_CAGE_DOOR_13326), 8301, 85, 603, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.BONES_526, 10))),
    SKELETON_GUARD(arrayOf(Scenery.SKELETON_GUARD_13366), 8131, 70, 223, arrayOf(Item(Items.COINS_995, 50000))),
    GUARD_DOG(arrayOf(Scenery.GUARD_DOG_13367), 8132, 74, 273, arrayOf(Item(Items.COINS_995, 75000))),
    HOBGOBLIN(arrayOf(Scenery.HOBGOBLIN_13368), 8133, 78, 316, arrayOf(Item(Items.COINS_995, 100000))),
    BABY_RED_DRAGON(arrayOf(Scenery.BABY_RED_DRAGON_13372), 8134, 82, 387, arrayOf(Item(Items.COINS_995, 150000))),
    HUGE_SPIDER(arrayOf(Scenery.HUGE_SPIDER_13370), 8135, 86, 447, arrayOf(Item(Items.COINS_995, 200000))),
    TROLL(arrayOf(Scenery.TROLL_13369), 8136, 90, 1000, arrayOf(Item(Items.COINS_995, 1000000))),
    HELLHOUND(arrayOf(Scenery.HELLHOUND_2715), 8137, 94, 2236, arrayOf(Item(Items.COINS_995, 5000000))),
    OAK_LADDER(arrayOf(Scenery.OAK_LADDER_13328), 8306, 68, 300, arrayOf(Item(Items.OAK_PLANK_8778, 5))),
    TEAK_LADDER(arrayOf(Scenery.TEAK_LADDER_13329), 8307, 78, 450, arrayOf(Item(Items.TEAK_PLANK_8780, 5))),
    MAHOGANY_LADDER(arrayOf(Scenery.MAHOGANY_LADDER_13330), 8308, 88, 700, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5))),
    DECORATIVE_BLOOD(arrayOf(Scenery.DECORATIVE_BLOOD_13312), 8125, 72, 4, arrayOf(Item(Items.RED_DYE_1763, 4))),
    DECORATIVE_PIPE(arrayOf(Scenery.DECORATIVE_PIPE_13311), 8126, 83, 120, arrayOf(Item(Items.STEEL_BAR_2353, 6))),
    HANGING_SKELETON(arrayOf(Scenery.HANGING_SKELETON_13310), 8127, 94, 3, arrayOf(Item(Items.SKULL_964, 2), Item(Items.BONES_526, 6))),
    CANDLE(arrayOf(Scenery.CANDLE_13342), 8128, 72, 243, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.LIT_CANDLE_33, 4))),
    TORCH(arrayOf(Scenery.TORCH_13341), 8129, 84, 244, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.LIT_TORCH_594, 4))),
    SKULL_TORCH(arrayOf(Scenery.SKULL_TORCH_13343), 8130, 94, 246, arrayOf(Item(Items.OAK_PLANK_8778, 4), Item(Items.LIT_TORCH_594, 4), Item(Items.SKULL_964, 4))),

    /**
     * Dungeon corridor, junction, stairs & pit
     */
    OAK_DOOR_LEFT(arrayOf(Scenery.OAK_DOOR_LEFT_13344), 8122, 74, 600, arrayOf(Item(Items.OAK_PLANK_8778, 10))),
    OAK_DOOR_RIGHT(arrayOf(Scenery.OAK_DOOR_RIGHT_13345), 8122, 74, 600, arrayOf(Item(Items.OAK_PLANK_8778, 10))),
    STEEL_DOOR_LEFT(arrayOf(Scenery.STEEL_DOOR_LEFT_13346), 8123, 84, 800, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 10))),
    STEEL_DOOR_RIGHT(arrayOf(Scenery.STEEL_DOOR_RIGHT_13347), 8123, 84, 800, arrayOf(Item(Items.OAK_PLANK_8778, 10), Item(Items.STEEL_BAR_2353, 10))),
    MARBLE_DOOR_LEFT(arrayOf(Scenery.MARBLE_DOOR_LEFT_13348), 8124, 94, 2000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 4))),
    MARBLE_DOOR_RIGHT(arrayOf(Scenery.MARBLE_DOOR_RIGHT_13349), 8124, 94, 2000, arrayOf(Item(Items.MARBLE_BLOCK_8786, 4))),
    SPIKE_TRAP(arrayOf(Scenery.SPIKE_TRAP_13356), 8143, 72, 223, arrayOf(Item(Items.COINS_995, 50000))),
    MAN_TRAP(arrayOf(Scenery.MAN_TRAP_13357), 8144, 76, 273, arrayOf(Item(Items.COINS_995, 75000))),
    TANGLE_TRAP(arrayOf(Scenery.TANGLE_TRAP_13358), 8145, 80, 316, arrayOf(Item(Items.COINS_995, 100000))),
    MARBLE_TRAP(arrayOf(Scenery.MARBLE_TRAP_13359), 8146, 84, 387, arrayOf(Item(Items.COINS_995, 150000))),
    TELEPORT_TRAP(arrayOf(Scenery.TELEPORT_TRAP_13360), 8147, 88, 447, arrayOf(Item(Items.COINS_995, 200000))),
    PIT_DOG(arrayOf(Scenery.PIT_DOG_39260), 18791, 70, 200, arrayOf(Item(Items.COINS_995, 40000))),
    PIT_OGRE(arrayOf(Scenery.PIT_OGRE_39261), 18792, 73, 234, arrayOf(Item(Items.COINS_995, 55000))),
    PIT_ROCK_PROTECTOR(arrayOf(Scenery.PIT_ROCK_PROTECTOR_39262), 18793, 79, 300, arrayOf(Item(Items.COINS_995, 90000))),
    PIT_SCABARITE(arrayOf(Scenery.PIT_SCABARITE_39263), 18794, 84, 387, arrayOf(Item(Items.COINS_995, 150000))),
    PIT_BLACK_DEMON(arrayOf(Scenery.PIT_BLACK_DEMON_39264), 18795, 89, 547, arrayOf(Item(Items.COINS_995, 300000))),
    PIT_IRON_DRAGON(arrayOf(Scenery.PIT_IRON_DRAGON_39265), 18796, 97, 2738, arrayOf(Item(Items.COINS_995, 7500000))),

    /**
     * Treasure room
     */
    DEMON(arrayOf(Scenery.DEMON_13378), 8138, 75, 707, arrayOf(Item(Items.COINS_995, 500000))),
    KALPHITE_SOLDIER(arrayOf(Scenery.KALPHITE_SOLDIER_13374), 8139, 80, 866, arrayOf(Item(Items.COINS_995, 750000))),
    TOK_XIL(arrayOf(Scenery.TOK_XIL_13377), 8140, 85, 2236, arrayOf(Item(Items.COINS_995, 5000000))),
    DAGANNOTH(arrayOf(Scenery.DAGANNOTH_13376), 8141, 90, 2738, arrayOf(Item(Items.COINS_995, 7500000))),
    STEEL_DRAGON(arrayOf(Scenery.STEEL_DRAGON_13375), 8142, 95, 3162, arrayOf(Item(Items.COINS_995, 1000000))),
    WOODEN_CRATE(arrayOf(Scenery.WOODEN_CRATE_13283), 8148, 75, 143, arrayOf(Item(Items.PLANK_960, 5))),
    OAK_T_CHEST(arrayOf(Scenery.OAK_T_CHEST_13285), 8149, 79, 340, arrayOf(Item(Items.OAK_PLANK_8778, 5), Item(Items.STEEL_BAR_2353, 2))),
    TEAK_T_CHEST(arrayOf(Scenery.TEAK_T_CHEST_13287), 8150, 83, 530, arrayOf(Item(Items.TEAK_PLANK_8780, 5), Item(Items.STEEL_BAR_2353, 4))),
    MGANY_T_CHEST(arrayOf(Scenery.MGANY_T_CHEST_13289), 8151, 87, 1000, arrayOf(Item(Items.MAHOGANY_PLANK_8782, 5), Item(Items.GOLD_LEAF_8784))),
    MAGIC_CHEST(arrayOf(Scenery.MAGIC_CHEST_13291), 8152, 91, 1000, arrayOf(Item(Items.MAGIC_STONE_8788))),

    /**
     * Style related decoration.
     */
    BASIC_WOOD_WINDOW(arrayOf(Scenery.BASIC_WOOD_WINDOW_13099), -1, 1, 0),
    BASIC_STONE_WINDOW(arrayOf(Scenery.BASIC_STONE_WINDOW_13091), -1, 1, 0),
    WHITEWASHED_STONE_WINDOW(arrayOf(Scenery.WHITEWASHED_STONE_WINDOW_13005), -1, 1, 0),
    FREMENNIK_WINDOW(arrayOf(Scenery.FREMENNIK_WINDOW_13112), -1, 1, 0),
    TROPICAL_WOOD_WINDOW(arrayOf(Scenery.TROPICAL_WOOD_WINDOW_10816), -1, 1, 0),
    FANCY_STONE_WINDOW(arrayOf(Scenery.FANCY_STONE_WINDOW_13117), -1, 1, 0),
    ;

    /**
     * Constructs a new object.
     * @param objectIds The object ids.
     * @param interfaceItem The item id for the building interface.
     * @param level The level required.
     * @param experience The experience gained.
     * @param items The items required.
     * @param tools The tools needed.
     * @param refundItems The items to be refunded when the item is removed.
     * @param flatpackId The flatpackId item ID.
     * @param isInvisibleNode Whether this object is invisible in the build menu.
     * @param reqsText The requirements text for this object. THIS MUST BE A 4-ELEMENT ARRAY if you're not using the default.
     */
    constructor(
        objectIds: Array<Int>,
        interfaceItem: Int = -1,
        level: Int = 0,
        experience: Int = 0,
        items: Array<Item> = arrayOf(),
        tools: Array<Int> = arrayOf(Items.HAMMER_2347, Items.SAW_8794),
        refundItems: Array<Item> = arrayOf(),
        flatpackId: Int = -1,
        isInvisibleNode: Boolean = false,
        reqsText: Array<String>? = null
    ) {
        this.objectIds = objectIds
        this.interfaceItem = interfaceItem
        this.level = level
        this.experience = experience
        this.items = items
        this.tools = tools
        this.refundItems = refundItems
        this.flatpackId = flatpackId
        this.isInvisibleNode = isInvisibleNode
        this.reqsText = reqsText ?: generateDefaultReqsText(items)
    }
    
    val objectIds: Array<Int>
    val interfaceItem: Int
    val level: Int
    val experience: Int
    val items: Array<Item>
    val tools: Array<Int>
    val refundItems: Array<Item>
    val flatpackId: Int
    val isInvisibleNode: Boolean
    val reqsText: Array<String>

    private fun generateDefaultReqsText(items: Array<Item>): Array<String> {
        val ret = arrayOf("", "", "", "")
        for (i in 0..3) {
            if (i >= items.size) {
                if (i == items.size && nailAmount > 0) {
                    ret[i] = "Nails: $nailAmount"
                }
            } else {
                ret[i] = "${items[i].name}: ${items[i].amount}"
            }
        }
        return ret
    }

    val nailAmount: Int
        get() {
            for (item in items) {
                if (item.id == Items.PLANK_960) {
                    return item.amount
                }
            }
            return 0
        }

    /**
     * Returns the single object id for the current housing style.
     * @param style The current housing style
     * @return The objectId
     */
    fun getObjectId(style: HousingStyle): Int {
        return if (style.ordinal >= objectIds.size) objectIds[0] else objectIds[style.ordinal]
    }

    /**
     * Returns the object ID adjusted for the player's crest.
     * For CrestType.NULL, maps _DECO decorations to their blank _DECORATION counterparts.
     * Returns -1 for shield decorations with NULL crest (no blank variant exists).
     */
    fun getCrestAdjustedId(style: HousingStyle, crest: CrestType): Int {
        if (crest == CrestType.NULL) {
            return when (this) {
                OAK_DECO -> OAK_DECORATION.getObjectId(style)
                TEAK_DECO -> TEAK_DECORATION.getObjectId(style)
                GILDED_DECO -> GILDED_DECORATION.getObjectId(style)
                else -> -1
            }
        }
        return getObjectId(style) + crest.ordinal
    }

    companion object {
        /**
         * Gets the decoration on the given location.
         * @param player The player.
         * @return The decoration.
         */
        @JvmStatic
        fun getDecoration(player: Player, obj: core.game.node.scenery.Scenery): Decoration? {
            val l = obj.location
            var z = l.z
            if (player.location.region === player.houseManager.dungeonRegion) {
                z = 2
            }
            val room = player.houseManager.rooms[l.chunkX][l.chunkY][z] ?: return null
            for (h in room.hotspots) {
                if (h.currentX == l.chunkOffsetX && h.currentY == l.chunkOffsetY) {
                    if (h.decorationIndex != -1) {
                        val deco = h.hotspot.decorations[h.decorationIndex]
                        val id = if (h.hotspot.type == BuildHotspotType.CREST) {
                            deco.getCrestAdjustedId(player.houseManager.style, player.houseManager.crest
                            )
                        } else {
                            deco.getObjectId(player.houseManager.style)
                        }
                        if (id == obj.id) {
                            return deco
                        }
                    }
                }
            }
            return null
        }

        /**
         * Gets a decoration for the given object id
         * @param objectId - the object id of the built object
         * @return the decoration or null
         */
        @JvmStatic
        fun forObjectId(objectId: Int): Decoration? {
            for (d in values()) {
                for (id in d.objectIds) {
                    if (id == objectId) {
                        return d
                    }
                }
            }
            return null
        }

        @JvmStatic
        fun forName(name: String?): Decoration? {
            for (d in values()) {
                if (d.name == name) {
                    return d
                }
            }
            return null
        }

        fun forFlatpack(flatpackId: Int): Decoration? {
            for (d in values()) {
                if (d.flatpackId == flatpackId) {
                    return d
                }
            }
            return null
        }
    }
}
