package content.global.skill.farming

import org.rs09.consts.Items

class Seedling(val id: Int, val ttl: Long, val sapling: Int) {
    companion object {
        val seedlingMap = mapOf(
            Items.ACORN_5312 to             Items.OAK_SEEDLING_5358,
            Items.WILLOW_SEED_5313 to       Items.WILLOW_SEEDLING_5359,
            Items.MAPLE_SEED_5314 to        Items.MAPLE_SEEDLING_5360,
            Items.YEW_SEED_5315 to          Items.YEW_SEEDLING_5361,
            Items.MAGIC_SEED_5316 to        Items.MAGIC_SEEDLING_5362,
            Items.APPLE_TREE_SEED_5283 to   Items.APPLE_SEEDLING_5480,
            Items.BANANA_TREE_SEED_5284 to  Items.BANANA_SEEDLING_5481,
            Items.ORANGE_TREE_SEED_5285 to  Items.ORANGE_SEEDLING_5482,
            Items.CURRY_TREE_SEED_5286 to   Items.CURRY_SEEDLING_5483,
            Items.PINEAPPLE_SEED_5287 to    Items.PINEAPPLE_SEEDLING_5484,
            Items.PAPAYA_TREE_SEED_5288 to  Items.PAPAYA_SEEDLING_5485,
            Items.PALM_TREE_SEED_5289 to    Items.PALM_SEEDLING_5486,
            Items.SPIRIT_SEED_5317 to       Items.SPIRIT_SEEDLING_5363,
            Items.WHITE_TREE_SHOOT_6461 to  Items.WHITE_TREE_SHOOT_6462,
            Items.CALQUAT_TREE_SEED_5290 to Items.CALQUAT_SEEDLING_5487
        )
        val seedMap = seedlingMap.entries.associate { it.value to it.key }
        fun seedToSeedling(id: Int) = seedlingMap.getOrDefault(id, -1)
        fun seedlingToSeed(id: Int) = seedMap.getOrDefault(id, -1)
        fun advanceGrowth(id: Int) = when {
            id in setOf(Items.WHITE_TREE_SHOOT_6462, Items.WHITE_TREE_SHOOT_6463) -> id + 1
            id > 5400 -> id + 8
            else -> id + 6
        }
        fun saplingToSeed(sapling: Int): Int { // inverts the above, twice
            val seedling = when {
                sapling == Items.WHITE_TREE_SAPLING_6464 -> Items.WHITE_TREE_SHOOT_6462
                sapling > 5400 -> sapling - 16
                else -> sapling - 12
            }
            return seedlingToSeed(seedling)
        }
    }
}