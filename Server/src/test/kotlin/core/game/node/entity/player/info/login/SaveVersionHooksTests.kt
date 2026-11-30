package core.game.node.entity.player.info.login

import content.data.Quests
import content.region.karamja.quest.junglepotion.JunglePotion
import core.api.addItem
import core.api.getQuestStage
import core.game.node.entity.player.Player
import core.game.node.entity.player.link.quest.QuestRepository
import core.game.node.item.Item
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.rs09.consts.Items

class SaveVersionHooksTests {
    companion object {
        init {
            TestUtils.preTestSetup()
            QuestRepository.register(JunglePotion())
        }
    }

    /**
     * Logs in a mock player with the given Jungle Potion stage and save version, runs [check] on them, and then logs
     * them out. Note: you can't actually run the full migration logic because mock players don't have all the bells and
     * whistles that real players do. Instead, break your specific migration logic (here, Jungle Potion) out into a
     * companion function and test specifically that.
     */
    private fun withJunglePotionLogin(name: String, stage: Int, version: Int = 6, setup: (Player) -> Unit = {}, check: (Player) -> Unit) {
        val p = TestUtils.getMockPlayer(name)
        p.use { p ->
            p.questRepository = QuestRepository(p)
            p.questRepository.setStageNonmonotonic(p.questRepository.getQuest(Quests.JUNGLE_POTION), stage)
            setup(p)
            p.version = version
            SaveVersionHooks.migrateJunglePotion(p)
            check(p)
        }
    }

    @Test fun oldJunglePotionStagesShouldMapToNewStages() {
        val expected = mapOf(10 to 1, 20 to 3, 30 to 5, 40 to 7, 50 to 9, 60 to 11)
        for ((old, new) in expected) {
            withJunglePotionLogin("jpot-old-$old", old) { p ->
                Assertions.assertEquals(new, getQuestStage(p, Quests.JUNGLE_POTION), "Old stage $old")
            }
        }
    }

    @Test fun holdingTheHerbShouldMapToThePickedStage() {
        withJunglePotionLogin("jpot-herb-inv", 10, setup = { addItem(it, Items.GRIMY_SNAKE_WEED_1525) }) { p ->
            Assertions.assertEquals(2, getQuestStage(p, Quests.JUNGLE_POTION))
        }
        withJunglePotionLogin("jpot-herb-bank", 50, setup = { it.bank.add(Item(Items.CLEAN_ROGUES_PURSE_1534)) }) { p ->
            Assertions.assertEquals(10, getQuestStage(p, Quests.JUNGLE_POTION))
        }
    }

    @Test fun holdingADifferentHerbShouldMapToTheFindStage() {
        withJunglePotionLogin("jpot-herb-other", 20, setup = { addItem(it, Items.CLEAN_SNAKE_WEED_1526) }) { p ->
            Assertions.assertEquals(3, getQuestStage(p, Quests.JUNGLE_POTION))
        }
    }

    @Test fun unaffectedJunglePotionStagesShouldBeUnchanged() {
        for (stage in listOf(0, 100)) {
            withJunglePotionLogin("jpot-keep-$stage", stage) { p ->
                Assertions.assertEquals(stage, getQuestStage(p, Quests.JUNGLE_POTION), "Stage $stage")
            }
        }
    }
}
