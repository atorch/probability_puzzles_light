package atorch.statspuzzles

import kotlin.test.assertEquals
import kotlin.test.fail

/** The expressions in mxparser-reference.tsv, each with mXparser 4.2.0's value. */
object MxparserReference {
    const val RESOURCE = "mxparser-reference.tsv"

    class Entry(val lineNumber: Int, val expression: String, val mxparserValue: String)

    val entries: List<Entry> by lazy {
        val stream =
            Thread.currentThread().contextClassLoader?.getResourceAsStream(RESOURCE)
                ?: fail("Missing test resource $RESOURCE")
        stream.bufferedReader().readLines().withIndex().mapNotNull { (index, line) ->
            if (line.isEmpty() || line.startsWith("#")) return@mapNotNull null
            val columns = line.split('\t')
            assertEquals(2, columns.size, "$RESOURCE:${index + 1} should have 2 columns: $line")
            Entry(index + 1, columns[0], columns[1])
        }
    }
}
