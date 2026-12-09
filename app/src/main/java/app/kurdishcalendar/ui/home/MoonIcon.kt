package app.kurdishcalendar.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import app.kurdishcalendar.core.date.MoonPhase
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/** Draws the moon with its lit part (northern hemisphere view). Decorative: the phase name is shown as text. */
@Composable
fun MoonIcon(moon: MoonPhase, modifier: Modifier = Modifier) {
    val lit = MaterialTheme.colorScheme.tertiary
    val dark = MaterialTheme.colorScheme.outline
    Canvas(modifier = modifier) { drawMoon(moon.cycleFraction, lit, dark) }
}

private fun DrawScope.drawMoon(
    fraction: Double,
    lit: androidx.compose.ui.graphics.Color,
    dark: androidx.compose.ui.graphics.Color,
) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)
    val discTopLeft = Offset(c.x - r, c.y - r)
    val discSize = Size(2f * r, 2f * r)

    drawCircle(color = dark, radius = r, center = c)

    // Waxing: right half is lit. Waning: left half is lit.
    val waxing = fraction < 0.5
    drawArc(
        color = lit,
        startAngle = if (waxing) -90f else 90f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = discTopLeft,
        size = discSize,
    )

    // The terminator is an ellipse: dark over the lit half for crescents, lit over the dark half for gibbous.
    val cosine = cos(2.0 * PI * fraction).toFloat()
    val rx = r * abs(cosine)
    if (rx > 0.5f) {
        drawOval(
            color = if (cosine > 0f) dark else lit,
            topLeft = Offset(c.x - rx, c.y - r),
            size = Size(2f * rx, 2f * r),
        )
    }
}
