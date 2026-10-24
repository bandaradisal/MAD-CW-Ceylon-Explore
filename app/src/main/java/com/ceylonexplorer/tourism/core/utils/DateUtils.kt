package com.ceylonexplorer.tourism.core.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    fun formatDisplayDate(timestamp: Long): String {
        return if (timestamp <= 0) "" else displayDateFormat.format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        return if (timestamp <= 0) "" else dateTimeFormat.format(Date(timestamp))
    }

    fun formatIsoDate(timestamp: Long): String {
        return if (timestamp <= 0) "" else isoDateFormat.format(Date(timestamp))
    }

    fun parseIsoDate(dateString: String): Long? {
        return try {
            isoDateFormat.parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }

    fun isDateRangeValid(startDate: Long, endDate: Long): Boolean {
        return startDate > 0 && endDate >= startDate
    }
}
