package com.ceylonexplorer.tourism

import com.ceylonexplorer.tourism.core.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    @Test
    fun isDateRangeValid_endAfterStart_returnsTrue() {
        val start = 1700000000000L
        val end = 1700100000000L
        assertTrue(DateUtils.isDateRangeValid(start, end))
    }

    @Test
    fun isDateRangeValid_sameDates_returnsTrue() {
        val date = 1700000000000L
        assertTrue(DateUtils.isDateRangeValid(date, date))
    }

    @Test
    fun isDateRangeValid_endBeforeStart_returnsFalse() {
        val start = 1700100000000L
        val end = 1700000000000L
        assertFalse(DateUtils.isDateRangeValid(start, end))
    }

    @Test
    fun isDateRangeValid_negativeTimestamp_returnsFalse() {
        assertFalse(DateUtils.isDateRangeValid(-1L, 1000L))
    }

    @Test
    fun parseIsoDate_validDate_returnsTimestamp() {
        val parsed = DateUtils.parseIsoDate("2026-10-25")
        assertNotNull(parsed)
        assertTrue(parsed!! > 0)
    }

    @Test
    fun formatDisplayDate_positiveTimestamp_returnsNonEmpty() {
        val formatted = DateUtils.formatDisplayDate(1730000000000L)
        assertTrue(formatted.isNotEmpty())
    }
}
