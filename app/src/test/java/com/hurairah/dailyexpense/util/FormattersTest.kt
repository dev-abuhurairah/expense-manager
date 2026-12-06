package com.hurairah.dailyexpense.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {

    @Test
    fun formatPkr_formatsWholeAndDecimalAmounts() {
        assertEquals("Rs 0", Formatters.formatPkr(0.0))
        assertEquals("Rs 1,250", Formatters.formatPkr(1250.0))
        assertEquals("Rs 450.50", Formatters.formatPkr(450.5))
    }

    @Test
    fun pickerRoundTrip_preservesDateKey() {
        val original = "2026-12-06"
        val pickerMillis = Formatters.dateKeyToPickerMillis(original)
        val roundTripped = Formatters.pickerMillisToDateKey(pickerMillis)
        assertEquals(original, roundTripped)
    }

    @Test
    fun shiftMonthKey_handlesYearBoundaries() {
        assertEquals("2026-12", Formatters.shiftMonthKey("2027-01", -1))
        assertEquals("2027-01", Formatters.shiftMonthKey("2026-12", 1))
    }
}
