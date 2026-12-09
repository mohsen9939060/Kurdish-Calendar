package app.kurdishcalendar.core.date

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.cos

/** The eight classic moon phases, in cycle order starting at the new moon. */
enum class MoonPhaseKind {
    NEW, WAXING_CRESCENT, FIRST_QUARTER, WAXING_GIBBOUS, FULL, WANING_GIBBOUS, LAST_QUARTER, WANING_CRESCENT
}

/**
 * Moon state for one day. [cycleFraction] is 0..1 (0 = new moon, 0.5 = full moon),
 * [illumination] is the lit fraction 0..1.
 */
data class MoonPhase(val cycleFraction: Double, val illumination: Double, val kind: MoonPhaseKind)

/** Mean-lunation moon phase calculator (no network, no sensors). Accurate to roughly +-0.5 day. */
object MoonCalendar {
    private const val SYNODIC_MONTH_DAYS = 29.530588861
    private const val REFERENCE_NEW_MOON_JD = 2451550.1 // 2000-01-06 ~14:24 UTC
    private const val UNIX_EPOCH_JD = 2440587.5

    /** Phase at 12:00 UTC of [date]. */
    fun phaseOn(date: LocalDate): MoonPhase {
        val jd = date.toEpochDay() + UNIX_EPOCH_JD + 0.5
        val cycles = (jd - REFERENCE_NEW_MOON_JD) / SYNODIC_MONTH_DAYS
        val fraction = cycles - Math.floor(cycles)
        val illumination = (1.0 - cos(2.0 * PI * fraction)) / 2.0
        val sector = Math.floor(fraction * 8.0 + 0.5).toInt() % 8
        return MoonPhase(fraction, illumination, MoonPhaseKind.entries[sector])
    }
}
