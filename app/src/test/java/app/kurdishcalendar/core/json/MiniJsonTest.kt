package app.kurdishcalendar.core.json

import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class MiniJsonTest {
    private fun rejects(text: String) {
        try {
            MiniJson.parse(text)
            fail("should reject: $text")
        } catch (expected: JsonException) {
            // expected
        }
    }

    @Test
    fun parsesAllValueTypes() {
        val v = MiniJson.parse("""{"a":[1,-2,3.5,1e2],"b":"x","c":true,"d":false,"e":null,"f":{}}""") as Map<*, *>
        assertEquals(listOf(1L, -2L, 3.5, 100.0), v["a"])
        assertEquals("x", v["b"])
        assertEquals(true, v["c"])
        assertEquals(false, v["d"])
        assertEquals(null, v["e"])
        assertEquals(true, v.containsKey("e"))
        assertEquals(emptyMap<String, Any?>(), v["f"])
    }

    @Test
    fun parsesEscapesAndUnicode() {
        assertEquals("a\"b\\c/d\n\t", MiniJson.parse("\"a\\\"b\\\\c\\/d\\n\\t\""))
        assertEquals("\u0695\u06C6", MiniJson.parse("\"\\u0695\\u06C6\""))
        assertEquals("نەورۆز", MiniJson.parse("\"نەورۆز\""))
    }

    @Test
    fun toleratesWhitespace() {
        assertEquals(listOf(1L, 2L), MiniJson.parse(" \n[ 1 ,\t2 ]\r\n"))
    }

    @Test
    fun rejectsMalformedInput() {
        rejects("")
        rejects("{")
        rejects("[1,]")
        rejects("{\"a\":1,}")
        rejects("{\"a\" 1}")
        rejects("{a:1}")
        rejects("[1] x")
        rejects("\"abc")
        rejects("\"\\q\"")
        rejects("\"\\u12\"")
        rejects("tru")
        rejects("-")
        rejects("{\"a\":1,\"a\":2}")
        rejects("\"line\nbreak\"")
        rejects("[".repeat(100))
    }
}
