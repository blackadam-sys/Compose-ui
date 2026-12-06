package com.fabulouslife.app.util

import com.fabulouslife.app.data.local.HabitCompletionEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ProgressCalculator {
    fun percent(done: Int, total: Int): Int = if (total <= 0) 0 else ((done.coerceAtLeast(0).toFloat() / total) * 100).toInt().coerceIn(0, 100)

    fun streak(completions: List<HabitCompletionEntity>, habitId: Long, today: LocalDate = LocalDate.now()): Int {
        val dates = completions.asSequence().filter { it.habitId == habitId }.mapNotNull {
            runCatching { LocalDate.parse(it.completedOn) }.getOrNull()
        }.toSet()
        var cursor = if (today in dates) today else today.minusDays(1)
        var count = 0
        while (cursor in dates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun uniqueActiveDays(completions: List<HabitCompletionEntity>): Int = completions.map { it.completedOn }.distinct().size

    fun bestStreak(completions: List<HabitCompletionEntity>, habitId: Long): Int {
        val dates = completions.asSequence().filter { it.habitId == habitId }.mapNotNull { runCatching { LocalDate.parse(it.completedOn) }.getOrNull() }.distinct().sorted().toList()
        if (dates.isEmpty()) return 0
        var best = 1
        var current = 1
        for (index in 1 until dates.size) {
            if (dates[index - 1].plusDays(1) == dates[index]) current++ else current = 1
            best = maxOf(best, current)
        }
        return best
    }

    fun lastSevenDays(completions: List<HabitCompletionEntity>, today: LocalDate = LocalDate.now()): List<Int> {
        return (6L downTo 0L).map { offset ->
            val key = today.minus( offset, ChronoUnit.DAYS).toString()
            completions.count { it.completedOn == key }
        }
    }
}
