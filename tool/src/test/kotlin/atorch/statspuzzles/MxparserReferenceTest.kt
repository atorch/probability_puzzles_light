package atorch.statspuzzles

import atorch.statspuzzles.MxparserReference.RESOURCE
import kotlin.math.abs
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Checks that [AnswerExpression] agrees with mXparser 4.2.0, which the Android app uses, on every
 * expression in mxparser-reference.tsv: every puzzle answer, what the puzzles suggest typing, and
 * edge cases.
 */
class MxparserReferenceTest {

    @Test
    fun `agrees with mXparser`() {
        val disagreements =
            MxparserReference.entries.mapNotNull { reference ->
                val expected = reference.mxparserValue.toDoubleOrNull()?.takeIf { it.isFinite() }
                val actual = AnswerExpression.evaluate(reference.expression)
                // mXparser rounds its results to about 15 significant digits.
                val agrees =
                    if (expected == null || actual == null) expected == actual
                    else abs(actual - expected) <= 1e-12 * max(1.0, abs(expected))
                if (agrees) null
                else
                    "$RESOURCE:${reference.lineNumber}: '${reference.expression}' is $actual, " +
                        "mXparser says ${reference.mxparserValue}"
            }
        assertTrue(disagreements.isEmpty(), disagreements.joinToString("\n"))
    }
}
