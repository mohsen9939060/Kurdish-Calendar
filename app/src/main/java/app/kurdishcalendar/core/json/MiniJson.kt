package app.kurdishcalendar.core.json

/** Thrown when a JSON text is malformed. */
class JsonException(message: String) : Exception(message)

/**
 * Small strict JSON parser (RFC 8259). Objects become `Map<String, Any?>`, arrays `List<Any?>`,
 * numbers `Long` or `Double`, plus `String`, `Boolean` and `null`.
 *
 * It is pure Kotlin on purpose: unit tests run on the JVM without Android stubs and the app needs no
 * extra dependency for one small data file.
 */
object MiniJson {
    private const val MAX_DEPTH = 64

    fun parse(text: String): Any? {
        val parser = Parser(text)
        val value = parser.readValue(0)
        parser.skipWhitespace()
        if (!parser.atEnd()) parser.fail("Unexpected trailing characters")
        return value
    }

    /**
     * Writes [value] as indented JSON. Supports null, String, Boolean, Int, Long, finite Double,
     * `Map<String, *>` and `Collection`. Other types throw [IllegalArgumentException].
     */
    fun stringify(value: Any?): String {
        val sb = StringBuilder()
        write(value, sb, 0)
        sb.append('\n')
        return sb.toString()
    }

    private fun indent(sb: StringBuilder, level: Int) {
        repeat(level) { sb.append("  ") }
    }

    private fun write(value: Any?, sb: StringBuilder, level: Int) {
        when (value) {
            null -> sb.append("null")
            is String -> quote(value, sb)
            is Boolean, is Int, is Long -> sb.append(value.toString())
            is Double -> {
                require(value.isFinite()) { "JSON cannot hold $value" }
                sb.append(value.toString())
            }
            is Map<*, *> -> {
                if (value.isEmpty()) {
                    sb.append("{}")
                    return
                }
                sb.append("{\n")
                var first = true
                for ((key, item) in value) {
                    require(key is String) { "JSON keys must be strings" }
                    if (!first) sb.append(",\n")
                    first = false
                    indent(sb, level + 1)
                    quote(key, sb)
                    sb.append(": ")
                    write(item, sb, level + 1)
                }
                sb.append('\n')
                indent(sb, level)
                sb.append('}')
            }
            is Collection<*> -> {
                if (value.isEmpty()) {
                    sb.append("[]")
                    return
                }
                sb.append("[\n")
                var first = true
                for (item in value) {
                    if (!first) sb.append(",\n")
                    first = false
                    indent(sb, level + 1)
                    write(item, sb, level + 1)
                }
                sb.append('\n')
                indent(sb, level)
                sb.append(']')
            }
            else -> throw IllegalArgumentException("Unsupported JSON type: ${value::class}")
        }
    }

    private fun quote(text: String, sb: StringBuilder) {
        sb.append('"')
        for (c in text) {
            when {
                c == '"' -> sb.append("\\\"")
                c == '\\' -> sb.append("\\\\")
                c == '\n' -> sb.append("\\n")
                c == '\r' -> sb.append("\\r")
                c == '\t' -> sb.append("\\t")
                c == '\b' -> sb.append("\\b")
                c == '\u000C' -> sb.append("\\f")
                c < ' ' -> sb.append("\\u").append(c.code.toString(16).padStart(4, '0'))
                else -> sb.append(c)
            }
        }
        sb.append('"')
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun atEnd() = i >= s.length

        fun fail(message: String): Nothing = throw JsonException("$message at position $i")

        fun skipWhitespace() {
            while (i < s.length && (s[i] == ' ' || s[i] == '\n' || s[i] == '\r' || s[i] == '\t')) i++
        }

        fun readValue(depth: Int): Any? {
            if (depth > MAX_DEPTH) fail("Nesting too deep")
            skipWhitespace()
            if (atEnd()) fail("Unexpected end of input")
            return when (val c = s[i]) {
                '{' -> readObject(depth)
                '[' -> readArray(depth)
                '"' -> readString()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> if (c == '-' || c in '0'..'9') readNumber() else fail("Unexpected character '$c'")
            }
        }

        private fun literal(word: String, value: Any?): Any? {
            if (!s.startsWith(word, i)) fail("Invalid literal")
            i += word.length
            return value
        }

        private fun readObject(depth: Int): Map<String, Any?> {
            val result = LinkedHashMap<String, Any?>()
            i++ // {
            skipWhitespace()
            if (peek() == '}') { i++; return result }
            while (true) {
                skipWhitespace()
                if (peek() != '"') fail("Expected string key")
                val key = readString()
                skipWhitespace()
                if (peek() != ':') fail("Expected ':'")
                i++
                if (result.containsKey(key)) fail("Duplicate key '$key'")
                result[key] = readValue(depth + 1)
                skipWhitespace()
                when (peek()) {
                    ',' -> i++
                    '}' -> { i++; return result }
                    else -> fail("Expected ',' or '}'")
                }
            }
        }

        private fun readArray(depth: Int): List<Any?> {
            val result = ArrayList<Any?>()
            i++ // [
            skipWhitespace()
            if (peek() == ']') { i++; return result }
            while (true) {
                result.add(readValue(depth + 1))
                skipWhitespace()
                when (peek()) {
                    ',' -> i++
                    ']' -> { i++; return result }
                    else -> fail("Expected ',' or ']'")
                }
            }
        }

        private fun peek(): Char {
            if (atEnd()) fail("Unexpected end of input")
            return s[i]
        }

        private fun readString(): String {
            i++ // opening quote
            val sb = StringBuilder()
            while (true) {
                if (atEnd()) fail("Unterminated string")
                val c = s[i++]
                when {
                    c == '"' -> return sb.toString()
                    c == '\\' -> {
                        if (atEnd()) fail("Unterminated escape")
                        when (val e = s[i++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > s.length) fail("Bad unicode escape")
                                val hex = s.substring(i, i + 4)
                                val code = hex.toIntOrNull(16) ?: fail("Bad unicode escape")
                                sb.append(code.toChar())
                                i += 4
                            }
                            else -> fail("Invalid escape '\\$e'")
                        }
                    }
                    c < ' ' -> fail("Control character in string")
                    else -> sb.append(c)
                }
            }
        }

        private fun readNumber(): Any {
            val start = i
            if (s[i] == '-') i++
            while (i < s.length && s[i] in '0'..'9') i++
            var isDouble = false
            if (i < s.length && s[i] == '.') {
                isDouble = true
                i++
                while (i < s.length && s[i] in '0'..'9') i++
            }
            if (i < s.length && (s[i] == 'e' || s[i] == 'E')) {
                isDouble = true
                i++
                if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
                while (i < s.length && s[i] in '0'..'9') i++
            }
            val token = s.substring(start, i)
            return if (isDouble) token.toDoubleOrNull() ?: fail("Invalid number")
            else token.toLongOrNull() ?: fail("Invalid number")
        }
    }
}
