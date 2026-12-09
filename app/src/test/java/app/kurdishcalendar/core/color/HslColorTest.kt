package app.kurdishcalendar.core.color

import org.junit.Assert.assertEquals
import org.junit.Test

class HslColorTest {

    @Test
    fun primaryColorsAreExact() {
        assertEquals(0xFFFF0000.toInt(), hslToArgb(0f, 1f, 0.5f))
        assertEquals(0xFF00FF00.toInt(), hslToArgb(120f, 1f, 0.5f))
        assertEquals(0xFF0000FF.toInt(), hslToArgb(240f, 1f, 0.5f))
    }

    @Test
    fun blackWhiteAndGray() {
        assertEquals(0xFF000000.toInt(), hslToArgb(0f, 0f, 0f))
        assertEquals(0xFFFFFFFF.toInt(), hslToArgb(0f, 0f, 1f))
        assertEquals(0xFF808080.toInt(), hslToArgb(0f, 0f, 0.5f))
    }

    @Test
    fun hueWrapsAround() {
        assertEquals(hslToArgb(0f, 1f, 0.5f), hslToArgb(360f, 1f, 0.5f))
        assertEquals(hslToArgb(240f, 1f, 0.5f), hslToArgb(-120f, 1f, 0.5f))
    }

    @Test
    fun alphaIsApplied() {
        assertEquals(0x80FF0000.toInt(), hslToArgb(0f, 1f, 0.5f, 0.5f))
    }
}
