package atorch.statspuzzles

import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * MxparserReferenceTest checks most inputs against mXparser. These tests are for what's easier to
 * read side by side, and for where AnswerExpression deliberately differs from mXparser.
 */
class AnswerExpressionTest {

    private fun assertValue(expected: Double, expression: String) {
        val actual = assertNotNull(AnswerExpression.evaluate(expression), "'$expression' is invalid")
        assertEquals(expected, actual, 1e-12 * max(1.0, abs(expected)), "'$expression'")
    }

    private fun assertInvalid(expression: String) {
        assertNull(AnswerExpression.evaluate(expression), "'$expression' should be invalid")
    }

    @Test
    fun numbers() {
        assertValue(3.0, "3")
        assertValue(0.25, "0.25")
        assertValue(0.25, ".25")
        assertValue(0.0025, "2.5e-3")
        assertValue(250.0, "2.5E2")
        assertInvalid("5.")
        assertInvalid("1.2.3")
        assertInvalid("1 000")
        // Only ASCII digits. These pass on the JVM either way: it's on Android that \d matches
        // them, and before numbers were [0-9], they threw NumberFormatException there.
        assertInvalid("0.٥") // Arabic-Indic 5
        assertInvalid("1٣") // Arabic-Indic 3
        assertInvalid("1e٣")
        assertInvalid("1２") // Fullwidth 2
    }

    @Test
    fun `usual precedence`() {
        assertValue(7.0, "1 + 2*3")
        assertValue(9.0, "(1 + 2)*3")
        assertValue(-5.0, "2-3-4")
        assertValue(2.0 / 3 / 4, "2/3/4")
        assertValue(18.0, "2*3^2")
        assertValue(512.0, "2^3^2")
        assertValue(0.25, "2^-2")
        assertValue(-15.0, "5*-3")
    }

    @Test
    fun `factorials and percents`() {
        assertValue(1.0, "0!")
        assertValue(120.0, "5!")
        assertValue(34650.0, "12!/(4!*4!*4!)")
        assertValue(6.0, "(1+2)!")
        // Rounding error doesn't make a whole number not whole.
        assertValue(6.0, "(0.1*30)!")
        assertValue(0.2, "20%")
        assertValue(0.4, "(80%)/2")
        assertValue(-0.1, "70%*(-1) + 20% + 10%*4")
        assertInvalid("(-1)!")
        assertInvalid("171!") // Too big for a Double
        assertInvalid("3!!")
        assertInvalid("20%%")
    }

    @Test
    fun `constants and functions`() {
        assertValue(E, "e")
        assertValue(PI / 4, "pi/4")
        assertValue(10.0, "C(5,3)")
        assertValue(10.0, "C( 5 , 3 )")
        assertValue(0.0, "C(3,5)")
        assertValue(1.0, "C(0,0)")
        assertValue(2598960.0, "C(52,5)")
        assertValue(1.0089134454556417e29, "C(100,50)")
        assertValue(1000.0, "C(1000,999)")
        // Near the top of a Double's range, where mXparser gives NaN: C(1029,514) is the biggest
        // C(n, n/2) that fits.
        assertValue(1.429820686498904e308, "C(1029,514)")
        assertValue(4.481254552098971e306, "C(1024,512)")
        assertValue(sqrt(0.19), "sqrt(0.19)")
        assertValue(1 / E, "exp(-1)")
        assertInvalid("C(5)")
        assertInvalid("C(5,3,1)")
        assertInvalid("C(5,-1)")
        assertInvalid("C(1030,515)") // Too big for a Double
        assertInvalid("C(2000,1000)")
        assertInvalid("C(1e300,2)")
        assertInvalid("(1e300)!")
        assertInvalid("sqrt(-1)")
        assertInvalid("sqrt 4")
        assertInvalid("e(1)")
    }

    @Test
    fun `whitespace is ignored`() {
        assertValue(4.0, "  4  ")
        assertValue(6.0, "3 !")
        assertValue(0.5, "1 /\t2")
        assertInvalid("")
        assertInvalid("   ")
    }

    @Test
    fun `values that aren't finite are invalid`() {
        assertInvalid("1/0")
        assertInvalid("0/0")
        assertInvalid("0^-1")
        assertInvalid("(-2)^0.5")
        assertInvalid("1e400")
        assertInvalid("10^400 - 10^400")
    }

    @Test
    fun `nothing else`() {
        assertInvalid("abc")
        assertInvalid("2pi")
        assertInvalid("2(3)")
        assertInvalid("(1/2)(1/2)")
        assertInvalid("2**3")
        assertInvalid("4,5")
        assertInvalid("PI")
        assertInvalid("π")
        assertInvalid("2×3")
        assertInvalid("( 1 + 5")
        assertInvalid("1 + 5)")
        assertInvalid("()")
        assertInvalid("5 +")
    }

    @Test
    fun `deeply nested input is invalid rather than overflowing the stack`() {
        assertValue(5.0, "(".repeat(50) + "5" + ")".repeat(50))
        assertInvalid("(".repeat(100_000) + "5" + ")".repeat(100_000))
        assertInvalid("-".repeat(100_000) + "5")
        assertInvalid("2" + "^2".repeat(100_000))
    }

    /**
     * Inputs where mXparser 4.2.0 is unconventional, and AnswerExpression follows the usual
     * conventions instead. No puzzle answer depends on any of these.
     */
    @Test
    fun `differences from mXparser`() {
        // mXparser gives a minus sign in front precedence over ^ and !: -2^2 is 4, and -3! is NaN.
        assertValue(-4.0, "-2^2")
        assertValue(-0.25, "-0.5^2")
        assertValue(1.0 / 16, "2^-2^2") // mXparser: 16
        assertValue(-6.0, "-3!")
        // mXparser gives ! and % the same precedence as ^: 2^3! is (2^3)! = 40320.
        assertValue(64.0, "2^3!")
        assertValue(sqrt(2.0), "2^50%") // mXparser: 2^50 / 100
        // mXparser rounds: 2.5! is 3! = 6.
        assertInvalid("2.5!")
        assertInvalid("0.5!") // mXparser: 1
        // mXparser generalizes C(n, k) to any n.
        assertInvalid("C(5.5,2)") // mXparser: 12.375
        assertInvalid("C(-1,2)") // mXparser: 1
        // mXparser takes odd roots of negative numbers.
        assertInvalid("(-8)^(1/3)") // mXparser: -2
        // mXparser rejects two signs in a row.
        assertValue(5.0, "--5")
        assertValue(8.0, "5 - -3")
        // mXparser evaluates comparisons to 0 or 1, so this would be an incorrect answer.
        assertInvalid("6/11 = 0.545") // mXparser: 0
        // mXparser has hundreds of functions and constants. This has the ones puzzle answers need.
        assertInvalid("ln(e)") // mXparser: 1
        assertInvalid("sin(0)") // mXparser: 0
        // Everything is finite along the way, not just the result.
        assertInvalid("1/171!") // mXparser: 1/Infinity = 0
    }
}
