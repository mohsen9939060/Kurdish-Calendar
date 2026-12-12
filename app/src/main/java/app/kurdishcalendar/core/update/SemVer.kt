package app.kurdishcalendar.core.update

/** Semantic version (major.minor.patch with optional pre-release), e.g. 1.2.3 or 1.2.3-beta.1. */
data class SemVer(val major: Int, val minor: Int, val patch: Int, val preRelease: String? = null) : Comparable<SemVer> {

    override fun compareTo(other: SemVer): Int {
        compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch }).let { if (it != 0) return it }
        // A version without pre-release is newer than one with it (1.0.0 > 1.0.0-beta).
        if (preRelease == null && other.preRelease == null) return 0
        if (preRelease == null) return 1
        if (other.preRelease == null) return -1
        return comparePreRelease(preRelease, other.preRelease)
    }

    private fun comparePreRelease(a: String, b: String): Int {
        val left = a.split('.')
        val right = b.split('.')
        for (i in 0 until minOf(left.size, right.size)) {
            val x = left[i]
            val y = right[i]
            val xn = x.toIntOrNull()
            val yn = y.toIntOrNull()
            val result = when {
                xn != null && yn != null -> xn.compareTo(yn)
                xn != null -> -1 // numbers sort before words
                yn != null -> 1
                else -> x.compareTo(y)
            }
            if (result != 0) return result
        }
        return left.size.compareTo(right.size)
    }

    companion object {
        private val pattern = Regex("""^[vV]?(\d{1,6})\.(\d{1,6})\.(\d{1,6})(?:-([0-9A-Za-z.-]+))?(?:\+[0-9A-Za-z.-]+)?$""")

        /** Returns null if [text] is not a valid version. A leading "v" is accepted (tags like v1.2.3). */
        fun parse(text: String): SemVer? {
            val m = pattern.matchEntire(text.trim()) ?: return null
            return SemVer(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt(), m.groupValues[4].ifEmpty { null })
        }
    }
}
