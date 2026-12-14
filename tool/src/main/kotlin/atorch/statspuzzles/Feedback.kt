package atorch.statspuzzles

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * What the puzzle screen says about an answer. The Android app shows these as dialogs and toasts;
 * here they appear under the answer.
 */
sealed interface Feedback {

    /** R.string.trouble_parsing_answer */
    data object Invalid : Feedback

    /** R.string.accuracy */
    data object Inaccurate : Feedback

    /** One of R.array.toasts_for_incorrect_answers, picked with [choice]: see [pick]. */
    data class Incorrect(val choice: Int) : Feedback

    data class Correct(val congratulation: Congratulation, val choice: Int) : Feedback

    enum class Congratulation {
        /** One of R.array.congratulations, picked with [Correct.choice]. */
        ANY,

        /** The level's first puzzle solved: [Level.firstCongratulationId]. */
        FIRST_IN_LEVEL,

        /** R.string.solved_all_puzzles, or R.string.solved_all_intro in the intro. */
        LEVEL_DONE,
    }

    companion object {
        /**
         * Picks the congratulation the Android app would: a level's last unsolved puzzle gets
         * [Congratulation.LEVEL_DONE], and so does every puzzle once they're all solved. Before
         * that, a level's first puzzle solved gets [Congratulation.FIRST_IN_LEVEL].
         *
         * [solvedBefore] is which puzzles in the level were solved before this one, [index].
         */
        fun congratulation(solvedBefore: Set<Int>, index: Int, puzzleCount: Int): Congratulation {
            val solvedAfter = solvedBefore + index
            return when {
                (0 until puzzleCount).all { it in solvedAfter } -> Congratulation.LEVEL_DONE
                solvedBefore.isEmpty() -> Congratulation.FIRST_IN_LEVEL
                else -> Congratulation.ANY
            }
        }

        /** Picks one of [messages] with a [Feedback.Incorrect.choice] or [Feedback.Correct.choice]. */
        fun <T> pick(messages: Array<T>, choice: Int): T = messages[Math.floorMod(choice, messages.size)]

        /** Shows the value of an answer to 4 decimal places, as the Android app does: "0.3333". */
        fun approximately(value: Double): String =
            BigDecimal(value).setScale(4, RoundingMode.HALF_EVEN).toPlainString()
    }
}
