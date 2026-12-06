package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class MonthCalendarModel(
    val monthTitle: String,
    val leadingEmptyCells: Int,
    val daysInMonth: Int,
    val todayDayOfMonth: Int,
    val year: Int,
    val monthOneBased: Int
) {
    fun dateKeyForDay(day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthOneBased, day)
}

object DateKeys {
    private const val ISO_PATTERN = "yyyy-MM-dd"

    fun today(): String = formatIso(Calendar.getInstance())

    fun daysAgo(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -days)
        return formatIso(cal)
    }

    fun readableToday(): String {
        val formatter = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
        return formatter.format(Calendar.getInstance().time)
    }

    /** ISO-8601 day of week: Monday = 1 .. Sunday = 7 */
    fun dayOfWeekIso(): Int {
        val calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        return if (calDay == Calendar.SUNDAY) 7 else calDay - 1
    }

    fun dayOfYear(): Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun lastSevenDayLabels(): List<String> {
        val formatter = SimpleDateFormat("EEEEE", Locale.getDefault())
        return (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -offset)
            formatter.format(cal.time).uppercase(Locale.getDefault())
        }
    }

    fun currentMonthCalendar(): MonthCalendarModel {
        val todayCal = Calendar.getInstance()
        val year = todayCal.get(Calendar.YEAR)
        val monthZeroBased = todayCal.get(Calendar.MONTH)
        val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = todayCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val firstCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = firstCal.get(Calendar.DAY_OF_WEEK)
        val isoFirst = if (firstDayOfWeek == Calendar.SUNDAY) 7 else firstDayOfWeek - 1
        val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(todayCal.time)

        return MonthCalendarModel(
            monthTitle = monthTitle,
            leadingEmptyCells = isoFirst - 1,
            daysInMonth = daysInMonth,
            todayDayOfMonth = todayDay,
            year = year,
            monthOneBased = monthZeroBased + 1
        )
    }

    fun parseTimeMinutes(value: String): Int? {
        val parts = value.trim().split(":")
        if (parts.size != 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour * 60 + minute
    }

    fun normalizeTime(value: String, fallback: String): String {
        val totalMinutes = parseTimeMinutes(value) ?: return fallback
        return String.format(Locale.US, "%02d:%02d", totalMinutes / 60, totalMinutes % 60)
    }

    fun formatTimestamp(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault())
        return formatter.format(java.util.Date(timestampMillis))
    }

    private fun formatIso(cal: Calendar): String {
        val formatter = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return formatter.format(cal.time)
    }
}
