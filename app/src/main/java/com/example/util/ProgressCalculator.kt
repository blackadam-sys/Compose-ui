package com.example.util

import com.example.data.local.HabitCompletionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ProgressCalculator {
    private const val ONE_DAY_MS = 86_400_000L

    fun percent(done: Int, total: Int): Int =
        if (total <= 0) 0 else ((done.coerceAtLeast(0).toFloat() / total) * 100f).toInt().coerceIn(0, 100)

    fun streak(completions: List<HabitCompletionEntity>, habitId: Long): Int {
        val dayNumbers = completions
            .asSequence()
            .filter { it.habitId == habitId }
            .mapNotNull { parseEpochDay(it.completedOn) }
            .toSet()

        val todayDay = parseEpochDay(DateKeys.today()) ?: return 0
        var cursor = if (todayDay in dayNumbers) todayDay else todayDay - 1L
        var count = 0
        while (cursor in dayNumbers) {
            count++
            cursor--
        }
        return count
    }

    fun uniqueActiveDays(completions: List<HabitCompletionEntity>): Int =
        completions.map { it.completedOn }.distinct().size

    fun bestStreak(completions: List<HabitCompletionEntity>, habitId: Long): Int {
        val dayNumbers = completions
            .asSequence()
            .filter { it.habitId == habitId }
            .mapNotNull { parseEpochDay(it.completedOn) }
            .distinct()
            .sorted()
            .toList()
        if (dayNumbers.isEmpty()) return 0
        var best = 1
        var current = 1
        for (index in 1 until dayNumbers.size) {
            if (dayNumbers[index - 1] + 1L == dayNumbers[index]) {
                current++
            } else {
                current = 1
            }
            if (current > best) best = current
        }
        return best
    }

    fun lastSevenDays(completions: List<HabitCompletionEntity>): List<Int> {
        return (6 downTo 0).map { offset ->
            val key = DateKeys.daysAgo(offset)
            completions.count { it.completedOn == key }
        }
    }

    private fun parseEpochDay(isoDate: String): Long? {
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val date = sdf.parse(isoDate) ?: return null
            val cal = Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            cal.timeInMillis / ONE_DAY_MS
        }.getOrNull()
    }
}
