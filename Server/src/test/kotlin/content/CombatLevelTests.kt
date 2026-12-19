package content

import TestUtils
import core.game.node.entity.skill.Skills
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CombatLevelTests {
    init {
        TestUtils.preTestSetup()
    }

    private fun combatLevel(vararg levels: Pair<Int, Int>): Int {
        TestUtils.getMockPlayer("cblevel").use { p ->
            for ((skill, level) in levels) p.skills.setStaticLevel(skill, level)
            p.skills.updateCombatLevel()
            return p.properties.currentCombatLevel
        }
    }

    @Test
    fun oddRangeAndMagicLevelsRoundDownAfterMultiplying() {
        for (style in intArrayOf(Skills.RANGE, Skills.MAGIC)) {
            assertEquals(69, combatLevel(style to 75, Skills.DEFENCE to 40, Skills.HITPOINTS to 70, Skills.PRAYER to 43))
        }
    }

    @Test
    fun summoningIsAddedBeforeTheFinalRounding() {
        assertEquals(122, combatLevel(
            Skills.RANGE to 99, Skills.DEFENCE to 99, Skills.HITPOINTS to 99,
            Skills.PRAYER to 99, Skills.SUMMONING to 99
        ))
    }

    @Test
    fun maxedMeleeIsStill138() {
        assertEquals(138, combatLevel(
            Skills.ATTACK to 99, Skills.STRENGTH to 99, Skills.DEFENCE to 99,
            Skills.HITPOINTS to 99, Skills.PRAYER to 99, Skills.SUMMONING to 99
        ))
    }
}
