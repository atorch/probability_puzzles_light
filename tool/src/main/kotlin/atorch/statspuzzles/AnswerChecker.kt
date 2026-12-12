package atorch.statspuzzles

import kotlin.math.abs

/** Compares a player's answer with a puzzle's correct answer, as the Android app does. */
object AnswerChecker {

    enum class Result {
        /** Within [CORRECT_TOLERANCE] of the correct answer. */
        CORRECT,

        /** Within [INACCURATE_TOLERANCE]: close, but maybe a lucky guess, or rounded too much. */
        INACCURATE,
        INCORRECT,

        /** Not an expression that [AnswerExpression] can evaluate. */
        INVALID,
    }

    const val CORRECT_TOLERANCE = 0.00001
    const val INACCURATE_TOLERANCE = 0.001

    /**
     * Checks [userAnswer] against [correctAnswer]. Both are expressions that [AnswerExpression]
     * evaluates, and [correctAnswer] must be valid (every puzzle's answer is tested).
     */
    fun check(correctAnswer: String, userAnswer: String): Result {
        val user = AnswerExpression.evaluate(userAnswer) ?: return Result.INVALID
        val correct =
            requireNotNull(AnswerExpression.evaluate(correctAnswer)) {
                "Invalid correct answer: $correctAnswer"
            }
        val error = abs(user - correct)
        return when {
            error < CORRECT_TOLERANCE -> Result.CORRECT
            error < INACCURATE_TOLERANCE -> Result.INACCURATE
            else -> Result.INCORRECT
        }
    }
}
