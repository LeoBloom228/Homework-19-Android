package com.example.weatherapp

import org.junit.Assert.assertEquals
import org.junit.Test

class DescribeWeatherTest {
    @Test
    fun codeZeroIsClearSky() {
        assertEquals("Clear sky", describe(0).second)
    }

    @Test
    fun unknownCodeIsHandled() {
        assertEquals("Unknown", describe(999).second)
    }
}