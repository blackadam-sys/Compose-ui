package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 0 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: UserProfileEntity)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_completions WHERE completedOn = :dateKey")
    fun observeCompletionsForDate(dateKey: String): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions ORDER BY completedOn DESC")
    fun observeAllCompletions(): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Query("SELECT COUNT(*) FROM habits WHERE isArchived = 0")
    suspend fun countActiveHabits(): Int

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Query("UPDATE habits SET isArchived = 1 WHERE id = :habitId")
    suspend fun archiveHabit(habitId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND completedOn = :dateKey")
    suspend fun removeCompletion(habitId: Long, dateKey: String)

    @Query("SELECT COUNT(*) FROM habit_completions")
    suspend fun countCompletions(): Int
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun observeActiveRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT COUNT(*) FROM routines")
    suspend fun countRoutines(): Int

    @Query("SELECT * FROM routine_steps ORDER BY routineId, sortOrder")
    fun observeAllSteps(): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY sortOrder ASC")
    fun observeSteps(routineId: Long): Flow<List<RoutineStepEntity>>

    @Query("SELECT * FROM routine_steps WHERE routineId = :routineId ORDER BY sortOrder ASC")
    suspend fun getStepsOnce(routineId: Long): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_step_completions WHERE completedOn = :dateKey")
    fun observeCompletions(dateKey: String): Flow<List<RoutineStepCompletionEntity>>

    @Insert
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Insert
    suspend fun insertStep(step: RoutineStepEntity): Long

    @Update
    suspend fun updateStep(step: RoutineStepEntity)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routine_steps WHERE id = :stepId")
    suspend fun deleteStep(stepId: Long)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun completeStep(completion: RoutineStepCompletionEntity)

    @Query("DELETE FROM routine_step_completions WHERE stepId = :stepId AND completedOn = :dateKey")
    suspend fun undoStep(stepId: Long, dateKey: String)

    @Query("SELECT COUNT(*) FROM routine_step_completions")
    suspend fun countCompletions(): Int
}

@Dao
interface JourneyDao {
    @Query("SELECT * FROM journeys ORDER BY sortOrder ASC")
    fun observeJourneys(): Flow<List<JourneyEntity>>

    @Query("SELECT COUNT(*) FROM journeys")
    suspend fun countJourneys(): Int

    @Query("SELECT * FROM journey_progress ORDER BY startedAt DESC")
    fun observeProgress(): Flow<List<JourneyProgressEntity>>

    @Query("SELECT * FROM journey_progress WHERE journeyId = :id LIMIT 1")
    suspend fun getProgress(id: String): JourneyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveJourney(journey: JourneyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun startJourney(progress: JourneyProgressEntity)

    @Update
    suspend fun updateProgress(progress: JourneyProgressEntity)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun observeEntries(): Flow<List<JournalEntryEntity>>

    @Insert
    suspend fun insert(entry: JournalEntryEntity): Long
}

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_records ORDER BY createdAt DESC")
    fun observeRecords(): Flow<List<MoodRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(record: MoodRecordEntity): Long
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY title ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(achievement: AchievementEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY time ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(reminder: ReminderEntity): Long

    @Query("DELETE FROM reminders WHERE id = :reminderId")
    suspend fun delete(reminderId: Long)
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM wellness_sessions ORDER BY startedAt DESC")
    fun observeSessions(): Flow<List<WellnessSessionEntity>>

    @Insert
    suspend fun insert(session: WellnessSessionEntity): Long
}
