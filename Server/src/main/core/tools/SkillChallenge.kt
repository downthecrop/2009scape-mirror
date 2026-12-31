package core.tools

/**
 * Tools implementing the authentic mathematics for testing a player's skill levels versus
 * a specific challenge. As the player's level increases, so too does the chance of success.
 *
 * @author Bishop
 */

object SkillChallenge {

    /**
     * Calculates the probability of succeeding in a skill challenge out of 256.
     * @param low the numerator over 256 of the chance to succeed at level 1
     * @param high the numerator over 256 of the chance to succeed at level 99
     * @param level the skill level to use for the calculation
     * @return the numerator over 256 of the chance to succeed at the provided level
     */

    fun getSkillSuccessChanceByte(low: Int, high: Int, level: Int): Int {
        return getBaseBenefit(low, level) + getLevelBenefit(high, level) + 1
    }

    /**
     * Calculates the probability of succeeding in a skill challenge out of 1
     * @param low the numerator over 256 of the chance to succeed at level 1
     * @param high the numerator over 256 of the chance to succeed at level 99
     * @param level the skill level to use for the calculation
     * @return the probability to succeed at the provided level
     */

    fun getSkillSuccessChanceRatio(low: Int, high: Int, level: Int): Double {
        return byteToRatio(getSkillSuccessChanceByte(low, high, level))
    }

    /**
     * Calculates whether a skill challenge succeeds.
     * @param low the numerator over 256 of the chance to succeed at level 1
     * @param high the numerator over 256 of the chance to succeed at level 99
     * @param level the skill level to use for the calculation
     * @return true if the challenge succeeded, false if it failed
     */

    fun rollSkillSuccess(low: Int, high: Int, level: Int): Boolean {
        return getSkillSuccessChanceByte(low, high, level) > RandomFunction.random(256)
    }

    /**
     * Calculates the probability of succeeding in a multi-skill challenge out of 256.
     * In a multi-skill challenge, several skill checks are performed at once by compounding the ratio
     * of each of them succeeding. The product ratio is the overall success chance.
     * @param low the numerator over 256 of the chance to succeed at each leg of the challenge at level 1
     * @param high the numerator over 256 of the chance to succeed at each leg of the challenge at level 99
     * @param level the skill levels to use for the calculation
     * @return the numerator over 256 of the chance to succeed at the provided levels
     */

    fun getMultiSkillSuccessChanceByte(low: Int, high: Int, vararg level: Int): Int {
        var byteSuccessChance = 256
        for (lv in level) {
            byteSuccessChance *= getSkillSuccessChanceByte(low, high, lv)
            byteSuccessChance /= 256
        }
        return byteSuccessChance
    }

    /**
     * Calculates the probability of succeeding in a multi-skill challenge out of 1.
     * In a multi-skill challenge, several skill checks are performed at once by compounding the ratio
     * of each of them succeeding. The product ratio is the overall success chance.
     * @param low the numerator over 256 of the chance to succeed at each leg of the challenge at level 1
     * @param high the numerator over 256 of the chance to succeed at each leg of the challenge at level 99
     * @param level the skill levels to use for the calculation
     * @return the probability to succeed at the provided level
     */

    fun getMultiSkillSuccessChanceRatio(low: Int, high: Int, vararg level: Int): Double {
        return byteToRatio(getMultiSkillSuccessChanceByte(low, high, *level))
    }

    /**
     * Calculates whether a multi-skill challenge succeeds.
     * In a multi-skill challenge, several skill checks are performed at once by compounding the ratio
     * of each of them succeeding. The product ratio is the overall success chance.
     * @param low the numerator over 256 of the chance to succeed at each leg of the challenge at level 1
     * @param high the numerator over 256 of the chance to succeed at each leg of the challenge at level 99
     * @param level the skill levels to use for the calculation
     * @return true if the challenge succeeded, false if it failed
     */

    fun rollMultiSkillSuccess(low: Int, high: Int, vararg level: Int): Boolean {
        return getMultiSkillSuccessChanceByte(low, high, *level) > RandomFunction.random(256)
    }

    /**
     * Calculates the waning benefit of the base success chance in a skill challenge.
     * @param low the numerator over 256 of the chance to succeed at level 1
     * @param level the skill level to use for the calculation
     * @return the partial numerator over 256 of the chance to succeed at the provided level
     */

    private fun getBaseBenefit(low: Int, level: Int): Int {
        return ((low * (99.0  - level)) / 98.0).toInt()
    }

    /**
     * Calculates the waxing benefit of levels in a skill challenge.
     * @param high the numerator over 256 of the chance to succeed at level 1
     * @param level the skill level to use for the calculation
     * @return the partial numerator over 256 of the chance to succeed at the provided level
     */

    private fun getLevelBenefit(high: Int, level: Int): Int {
        return ((high * (level - 1.0)) / 98.0).toInt()
    }

    /**
     * Converts a chance to succeed from the format of "numerator over 256" to "ratio of 1.0"
     * @param byte the numerator/byte to convert
     * @return the equivalent ratio of 1.0
     */

    private fun byteToRatio(byte: Int): Double {
        return byte / 256.0
    }
}