package atorch.statspuzzles

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.w3c.dom.Element
import org.w3c.dom.NodeList

/**
 * Checks the puzzles in src/main/res/values/puzzles.xml and its translations, which
 * tool/scripts/import_puzzles.py imports from probability_puzzles.
 */
class PuzzleResourcesTest {

    private val res = File("src/main/res")

    /** Each string in a resources file, as a list of one, and each string array, as its items. */
    private fun read(file: File): Map<String, List<String>> {
        assertTrue(file.isFile, "Missing ${file.absolutePath}")
        val resources =
            DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        return resources.childNodes.elements().associate { element ->
            val items =
                if (element.tagName == "string") listOf(element)
                else element.getElementsByTagName("item").elements()
            element.getAttribute("name") to items.map { it.textContent.trim() }
        }
    }

    private fun NodeList.elements(): List<Element> =
        (0 until length).map { item(it) }.filterIsInstance<Element>()

    private val default = read(File(res, "values/puzzles.xml"))

    private val translations: Map<String, Map<String, List<String>>> =
        res.listFiles().orEmpty()
            .filter { it.name.startsWith("values-") && File(it, "puzzles.xml").isFile }
            .associate { it.name to read(File(it, "puzzles.xml")) }

    @Test
    fun `every puzzle has a hint and an answer`() {
        for (level in LEVELS) {
            val puzzles = default.getValue("puzzles_$level")
            assertTrue(puzzles.isNotEmpty(), "puzzles_$level is empty")
            assertEquals(puzzles.size, default.getValue("hints_$level").size, "hints_$level")
            assertEquals(puzzles.size, default.getValue("answers_$level").size, "answers_$level")
        }
        // Every level but the intro has a description.
        assertEquals(LEVELS.size - 1, default.getValue("levelDescriptions").size)
    }

    @Test
    fun `every translation has all of the text, and no answers`() {
        assertTrue(translations.isNotEmpty(), "No translations in ${res.absolutePath}")
        val expected = default.filterKeys { !it.startsWith("answers_") }.mapValues { it.value.size }
        for ((directory, translation) in translations) {
            val actual = translation.mapValues { it.value.size }
            val differences =
                (expected.keys + actual.keys)
                    .filter { expected[it] != actual[it] }
                    .map { "$it has ${actual[it] ?: "no"} items, not ${expected[it] ?: "none"}" }
            assertTrue(differences.isEmpty(), "In $directory, ${differences.joinToString()}")
        }
    }

    @Test
    fun `no text is empty`() {
        for ((directory, resources) in translations + ("values" to default)) {
            for ((name, items) in resources) {
                items.forEachIndexed { index, item ->
                    assertTrue(item.isNotEmpty(), "$name[$index] in $directory is empty")
                }
            }
        }
    }

    @Test
    fun `every answer is valid, and checked against mXparser`() {
        val checked = MxparserReference.entries.map { it.expression }.toSet()
        for (level in LEVELS) {
            default.getValue("answers_$level").forEachIndexed { index, answer ->
                val where = "answers_$level[$index], '$answer',"
                assertNotNull(AnswerExpression.evaluate(answer), "$where is invalid")
                assertTrue(answer in checked, "$where isn't in ${MxparserReference.RESOURCE}")
            }
        }
    }

    private companion object {
        val LEVELS = listOf("intro", "0", "1", "2")
    }
}
