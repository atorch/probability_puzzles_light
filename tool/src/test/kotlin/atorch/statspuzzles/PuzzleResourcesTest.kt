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
 * Checks the puzzles in src/main/res/values/puzzles.xml, the UI's messages in messages.xml, and
 * their translations, which tool/scripts/import_puzzles.py imports from probability_puzzles.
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

    /** Both files in [directory], read into one map. */
    private fun readDirectory(directory: File) =
        read(File(directory, "puzzles.xml")) + read(File(directory, "messages.xml"))

    private val default = readDirectory(File(res, "values"))

    private val translations: Map<String, Map<String, List<String>>> =
        res.listFiles().orEmpty()
            .filter { it.name.startsWith("values-") && File(it, "puzzles.xml").isFile }
            .associate { it.name to readDirectory(it) }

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

    @Test
    fun `every translation takes the same format arguments`() {
        // Like %d in "Puzzle %d". stringResource throws if a translation's don't match.
        val argument = Regex("""(?<!\\)%(\d+\$)?[a-z]""")
        fun arguments(text: String) = argument.findAll(text).map { it.value }.sorted().toList()
        for ((directory, translation) in translations) {
            for ((name, items) in default.filterKeys { it in translation }) {
                items.forEachIndexed { index, item ->
                    assertEquals(
                        arguments(item),
                        arguments(translation.getValue(name)[index]),
                        "$name[$index] in $directory",
                    )
                }
            }
        }
        assertEquals(listOf("%1\$d", "%2\$d"), arguments(default.getValue("solved").single()))
    }

    @Test
    fun `no message mentions a share button, which a tool doesn't have`() {
        // What each language calls it, as in import_puzzles.py's SHARE_BUTTON.
        val shareButton =
            mapOf(
                "values" to "share button",
                "values-ar" to "زر المشاركة",
                "values-de" to "Teilen-Schaltfläche",
                "values-es" to "botón de compartir",
            )
        assertEquals(translations.keys + "values", shareButton.keys)
        for ((directory, words) in shareButton) {
            for ((name, items) in read(File(res, "$directory/messages.xml"))) {
                items.forEachIndexed { index, item ->
                    assertTrue(
                        words.lowercase() !in item.lowercase(),
                        "$name[$index] in $directory mentions the share button: $item",
                    )
                }
            }
        }
        // And in English, nothing about sharing at all.
        for ((name, items) in read(File(res, "values/messages.xml"))) {
            items.forEachIndexed { index, item ->
                assertTrue("share" !in item.lowercase(), "$name[$index] mentions sharing: $item")
            }
        }
    }

    private companion object {
        val LEVELS = listOf("intro", "0", "1", "2")
    }
}
