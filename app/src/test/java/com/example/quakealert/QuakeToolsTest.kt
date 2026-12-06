package com.example.quakealert

import com.example.quakealert.data.SizeFilter
import com.example.quakealert.data.roundToOneDecimal
import com.example.quakealert.screens.getSizeLevel
import com.example.quakealert.screens.timeAgo
import org.junit.Assert.assertEquals
import org.junit.Test

class QuakeToolsTest {

    @Test
    fun strongEarthquakeHasStrongLevel() {
        assertEquals("Strong earthquake", getSizeLevel(5.4))
    }

    @Test
    fun mediumEarthquakeHasMediumLevel() {
        assertEquals("Medium earthquake", getSizeLevel(3.5))
    }

    @Test
    fun smallEarthquakeHasSmallLevel() {
        assertEquals("Small earthquake", getSizeLevel(1.2))
    }

    @Test
    fun locationIsRoundedToOneDecimal() {
        assertEquals(35.7, roundToOneDecimal(35.6762), 0.0001)
    }

    @Test
    fun timeAgoShowsMinutes() {
        val now = 30L * 60 * 1000
        assertEquals("30 min ago", timeAgo(0L, now))
    }

    @Test
    fun timeAgoShowsHours() {
        val now = 3L * 60 * 60 * 1000
        assertEquals("3 h ago", timeAgo(0L, now))
    }

    @Test
    fun sizeFilterFourStartsAtFour() {
        assertEquals(4.0, SizeFilter.FOUR.minMagnitude, 0.0001)
    }
}