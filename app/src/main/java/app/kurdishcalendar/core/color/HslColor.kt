package app.kurdishcalendar.core.color

import kotlin.math.abs

/**
 * Converts an HSL color to a packed ARGB Int.
 *
 * @param hue hue in degrees, any value (wrapped into 0..360)
 * @param saturation 0..1
 * @param lightness 0..1
 * @param alpha 0..1
 */
fun hslToArgb(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Int {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)

    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f

    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }

    fun channel(v: Float): Int = ((v + m) * 255f + 0.5f).toInt().coerceIn(0, 255)

    val a = (alpha.coerceIn(0f, 1f) * 255f + 0.5f).toInt()
    return (a shl 24) or (channel(r1) shl 16) or (channel(g1) shl 8) or channel(b1)
}
