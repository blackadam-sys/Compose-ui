package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        RoutineStepCompletionEntity::class,
        JourneyEntity::class,
        JourneyProgressEntity::class,
        JournalEntryEntity::class,
        MoodRecordEntity::class,
        AchievementEntity::class,
        ReminderEntity::class,
        WellnessSessionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun habitDao(): HabitDao
    abstract fun routineDao(): RoutineDao
    abstract fun journeyDao(): JourneyDao
    abstract fun journalDao(): JournalDao
    abstract fun moodDao(): MoodDao
    abstract fun achievementDao(): AchievementDao
    abstract fun reminderDao(): ReminderDao
    abstract fun wellnessDao(): WellnessDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE achievements ADD COLUMN target INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS routine_step_completions (" +
                        "stepId INTEGER NOT NULL, completedOn TEXT NOT NULL, completedAt INTEGER NOT NULL, " +
                        "PRIMARY KEY(stepId, completedOn), " +
                        "FOREIGN KEY(stepId) REFERENCES routine_steps(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_routine_step_completions_completedOn " +
                        "ON routine_step_completions(completedOn)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS wellness_sessions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, kind TEXT NOT NULL, " +
                        "durationSeconds INTEGER NOT NULL, startedAt INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_wellness_sessions_startedAt " +
                        "ON wellness_sessions(startedAt)"
                )
            }
        }
    }
}
