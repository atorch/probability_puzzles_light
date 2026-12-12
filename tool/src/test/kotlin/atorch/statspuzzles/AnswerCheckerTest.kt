package atorch.statspuzzles

import atorch.statspuzzles.AnswerChecker.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The Android app's AnswerCheckerTest, plus a few more cases. */
class AnswerCheckerTest {

    @Test
    fun `correct answers`() {
        assertEquals(Result.CORRECT, AnswerChecker.check("2+2", "4"))
        assertEquals(Result.CORRECT, AnswerChecker.check("1/2", "0.5"))
        assertEquals(Result.CORRECT, AnswerChecker.check("3!", "6.0"))
        assertEquals(Result.CORRECT, AnswerChecker.check("1/(3!)", "0.16666666"))
        // Note that we have a Result.INACCURATE version of this test as well
        assertEquals(Result.CORRECT, AnswerChecker.check("1/3", "0.33333333333333"))
        assertEquals(Result.CORRECT, AnswerChecker.check("C(5, 3)", "10"))
        assertEquals(Result.CORRECT, AnswerChecker.check("0.49^3", ".49*.49*.49"))
        assertEquals(Result.CORRECT, AnswerChecker.check("1 - e^(-1)", "0.63212"))
    }

    @Test
    fun `inaccurate answers`() {
        assertEquals(Result.INACCURATE, AnswerChecker.check("1/3", "0.333"))
        assertEquals(Result.INACCURATE, AnswerChecker.check("pi/4", "0.785"))
    }

    @Test
    fun `incorrect answers`() {
        assertEquals(Result.INCORRECT, AnswerChecker.check("1", "2"))
        // The user's answer is not close enough to be considered merely inaccurate.
        assertEquals(Result.INCORRECT, AnswerChecker.check("1/3", "0.33"))
        assertEquals(Result.INCORRECT, AnswerChecker.check("-1/2", "1/2"))
    }

    @Test
    fun `invalid answers`() {
        assertEquals(Result.INVALID, AnswerChecker.check("1", "abc"))
        assertEquals(Result.INVALID, AnswerChecker.check("1", ""))
        // Imbalanced parentheses
        assertEquals(Result.INVALID, AnswerChecker.check("( 1 + 5", ""))
        // Undefined, should be invalid
        assertEquals(Result.INVALID, AnswerChecker.check("1", "0/0"))
        assertEquals(Result.INVALID, AnswerChecker.check("1", "hello world, this is not math"))
    }

    @Test
    fun `an invalid correct answer is a bug`() {
        assertFailsWith<IllegalArgumentException> { AnswerChecker.check("( 1 + 5", "6") }
    }
}
