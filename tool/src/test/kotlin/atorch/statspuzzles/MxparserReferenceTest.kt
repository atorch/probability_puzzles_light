package atorch.statspuzzles

import kotlin.math.abs
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Checks that [AnswerExpression] agrees with mXparser 4.2.0, which the Android app uses, on every
 * expression in mxparser-reference.tsv: every puzzle answer, what the puzzles suggest typing, and
 * edge cases.
 */
class MxparserReferenceTest {

    private class Reference(val lineNumber: Int, val expression: String, val mxparserValue: String)

    private val references: List<Reference> by lazy {
        val stream =
            Thread.currentThread().contextClassLoader?.getResourceAsStream(RESOURCE)
                ?: fail("Missing test resource $RESOURCE")
        stream.bufferedReader().readLines().withIndex().mapNotNull { (index, line) ->
            if (line.isEmpty() || line.startsWith("#")) return@mapNotNull null
            val columns = line.split('\t')
            assertEquals(2, columns.size, "$RESOURCE:${index + 1} should have 2 columns: $line")
            Reference(index + 1, columns[0], columns[1])
        }
    }

    @Test
    fun `agrees with mXparser`() {
        val disagreements =
            references.mapNotNull { reference ->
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

    private companion object {
        const val RESOURCE = "mxparser-reference.tsv"
    }
}
