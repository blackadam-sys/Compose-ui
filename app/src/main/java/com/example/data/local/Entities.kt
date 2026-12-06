package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val ageRange: String,
    val wakeTime: String,
    val bedtime: String,
    val goalsCsv: String,
    val lifestyleCsv: String,
    val reminderTime: String,
    val themeMode: String,
    val challengeDifficulty: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits", indices = [Index("isArchived"), Index("createdAt")])
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val icon: String,
    val frequency: String = "Daily",
    val repeatDaysCsv: String = "1,2,3,4,5,6,7",
    val reminderTime: String? = null,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habitId", "completedOn"],
    indices = [Index("completedOn")],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class HabitCompletionEntity(
    val habitId: Long,
    val completedOn: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routines", indices = [Index("period")])
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val period: String,
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "routine_steps",
    indices = [Index("routineId")],
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RoutineStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val title: String,
    val durationMinutes: Int = 0,
    val sortOrder: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "routine_step_completions",
    primaryKeys = ["stepId", "completedOn"],
    indices = [Index("completedOn")],
    foreignKeys = [
        ForeignKey(
            entity = RoutineStepEntity::class,
            parentColumns = ["id"],
            childColumns = ["stepId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RoutineStepCompletionEntity(
    val stepId: Long,
    val completedOn: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journeys")
data class JourneyEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val durationDays: Int,
    val sortOrder: Int = 0
)

@Entity(tableName = "journey_progress", indices = [Index("isCompleted")])
data class JourneyProgressEntity(
    @PrimaryKey val journeyId: String,
    val title: String,
    val startedAt: Long = System.currentTimeMillis(),
    val currentDay: Int = 1,
    val completedDays: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(tableName = "journal_entries", indices = [Index("dateKey")])
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val prompt: String,
    val response: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mood_records", indices = [Index("dateKey")])
data class MoodRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mood: String,
    val emotionLabelsCsv: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val progress: Int = 0,
    @ColumnInfo(defaultValue = "1") val target: Int = 1,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)

@Entity(tableName = "reminders", indices = [Index("enabled")])
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val time: String,
    val weekdaysMask: Int = 127,
    val enabled: Boolean = true,
    val quietHoursStart: String? = null,
    val quietHoursEnd: String? = null
)

@Entity(tableName = "wellness_sessions", indices = [Index("startedAt")])
data class WellnessSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val durationSeconds: Int,
    val startedAt: Long = System.currentTimeMillis()
)
