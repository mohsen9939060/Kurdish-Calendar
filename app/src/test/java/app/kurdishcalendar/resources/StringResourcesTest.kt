package app.kurdishcalendar.resources

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * Keeps both UI languages complete: every string and array exists in Sorani (values/) and in
 * Kurmanji (values-b+kmr/), arrays have the same length and format placeholders (%1$s) match.
 */
class StringResourcesTest {
    // Gradle runs unit tests with the module directory (app/) as working directory.
    private fun load(folder: String): Pair<Map<String, String>, Map<String, List<String>>> {
        val file = File("src/main/res/$folder/strings.xml")
        assertTrue("missing ${file.absolutePath}", file.exists())
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val strings = LinkedHashMap<String, String>()
        val nodes = doc.getElementsByTagName("string")
        for (i in 0 until nodes.length) {
            val e = nodes.item(i) as Element
            strings[e.getAttribute("name")] = e.textContent
        }
        val arrays = LinkedHashMap<String, List<String>>()
        val arrayNodes = doc.getElementsByTagName("string-array")
        for (i in 0 until arrayNodes.length) {
            val e = arrayNodes.item(i) as Element
            val items = e.getElementsByTagName("item")
            arrays[e.getAttribute("name")] = (0 until items.length).map { items.item(it).textContent }
        }
        return strings to arrays
    }

    private val placeholder = Regex("%\\d+\\$[sd]")
    private fun placeholders(text: String) = placeholder.findAll(text).map { it.value }.sorted().toList()

    @Test
    fun bothLanguagesHaveTheSameStrings() {
        val (ckb, _) = load("values")
        val (kmr, _) = load("values-b+kmr")
        assertEquals("missing in kmr: ${ckb.keys - kmr.keys}, missing in ckb: ${kmr.keys - ckb.keys}", ckb.keys, kmr.keys)
        assertTrue("expected many strings, got ${ckb.size}", ckb.size > 60)
    }

    @Test
    fun noStringIsBlankAndPlaceholdersMatch() {
        val (ckb, _) = load("values")
        val (kmr, _) = load("values-b+kmr")
        ckb.forEach { (name, text) ->
            assertTrue("blank ckb string $name", text.isNotBlank())
            assertTrue("blank kmr string $name", kmr.getValue(name).isNotBlank())
            assertEquals("placeholders of $name", placeholders(text), placeholders(kmr.getValue(name)))
        }
    }

    @Test
    fun arraysMatchInSizeAndContainNoBlankItems() {
        val (_, ckb) = load("values")
        val (_, kmr) = load("values-b+kmr")
        assertEquals(ckb.keys, kmr.keys)
        ckb.forEach { (name, items) ->
            assertEquals("size of array $name", items.size, kmr.getValue(name).size)
            assertTrue("blank item in ckb $name", items.all { it.isNotBlank() })
            assertTrue("blank item in kmr $name", kmr.getValue(name).all { it.isNotBlank() })
        }
    }

    @Test
    fun calendarArraysHaveTheRightLengths() {
        val (_, arrays) = load("values")
        mapOf(
            "weekdays" to 7, "weekdays_short" to 7, "months_kurdish" to 12,
            "months_gregorian" to 12, "months_hijri" to 12, "moon_phases" to 8,
        ).forEach { (name, size) -> assertEquals(name, size, arrays.getValue(name).size) }
    }
}
