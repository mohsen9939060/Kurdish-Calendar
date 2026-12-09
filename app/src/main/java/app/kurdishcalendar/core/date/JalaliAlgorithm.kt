package app.kurdishcalendar.core.date

import java.time.LocalDate

/**
 * Arithmetic Jalali (Persian) solar calendar, 33-year-cycle algorithm with break years
 * (same method as the "jalaali-js" library). The Kurdish calendar uses identical month
 * boundaries; only the year number differs (see [KurdishCalendar]).
 *
 * Valid for Jalali years -61 until 3177 (Gregorian 560..3798).
 */
internal object JalaliAlgorithm {
    const val MIN_YEAR = -61
    const val MAX_YEAR_EXCLUSIVE = 3178

    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    )

    /** Leap info of a Jalali year: [leap] is 0 for a leap year, [marchDay] is the Gregorian March day of Nowruz. */
    private class YearInfo(val leap: Int, val gregorianYear: Int, val marchDay: Int)

    private fun yearInfo(jy: Int): YearInfo {
        require(jy >= breaks.first() && jy < breaks.last()) { "Year out of supported range: $jy" }
        val gy = jy + 621
        var leapJ = -14
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) leapJ += 1

        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG

        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = ((n + 1) % 33 - 1) % 4
        if (leap == -1) leap = 4
        return YearInfo(leap, gy, march)
    }

    fun isLeapYear(jy: Int): Boolean = yearInfo(jy).leap == 0

    /** Gregorian epoch day of 1 Farvardin (Nowruz) of Jalali year [jy]. */
    private fun nowrozEpochDay(info: YearInfo): Long =
        LocalDate.of(info.gregorianYear, 3, info.marchDay).toEpochDay()

    fun toEpochDay(jy: Int, jm: Int, jd: Int): Long {
        val info = yearInfo(jy)
        return nowrozEpochDay(info) + (jm - 1) * 31 - (jm / 7) * (jm - 7) + jd - 1
    }

    /** Returns [year, month, day] for a Gregorian epoch day. */
    fun fromEpochDay(epochDay: Long): IntArray {
        val gy = LocalDate.ofEpochDay(epochDay).year
        var jy = gy - 621
        val info = yearInfo(jy)
        var k = (epochDay - nowrozEpochDay(info)).toInt()
        if (k >= 0) {
            if (k <= 185) {
                return intArrayOf(jy, 1 + k / 31, k % 31 + 1)
            }
            k -= 186
        } else {
            jy -= 1
            k += 179
            if (info.leap == 1) k += 1
        }
        return intArrayOf(jy, 7 + k / 30, k % 30 + 1)
    }
}
