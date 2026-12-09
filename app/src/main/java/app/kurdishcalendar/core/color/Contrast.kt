package app.kurdishcalendar.core.color

import kotlin.math.pow

/** Relative luminance (WCAG 2.x) of a packed ARGB color; alpha is ignored. */
fun relativeLuminance(argb: Int): Double {
    fun lin(channel: Int): Double {
        val v = channel / 255.0
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    val r = lin((argb shr 16) and 0xFF)
    val g = lin((argb shr 8) and 0xFF)
    val b = lin(argb and 0xFF)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

/** WCAG contrast ratio between two packed ARGB colors (1.0 .. 21.0). */
fun contrastRatio(a: Int, b: Int): Double {
    val la = relativeLuminance(a)
    val lb = relativeLuminance(b)
    return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
}
