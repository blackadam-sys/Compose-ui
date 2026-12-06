package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.*
import com.example.util.DateKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class AppRepository(private val db: AppDatabase) {
    private val profileDao = db.profileDao()
    private val habitDao = db.habitDao()
    private val routineDao = db.routineDao()
    private val journeyDao = db.journeyDao()
    private val journalDao = db.journalDao()
    private val moodDao = db.moodDao()
    private val achievementDao = db.achievementDao()
    private val wellnessDao = db.wellnessDao()

    val profile: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val habits: Flow<List<HabitEntity>> = habitDao.observeActiveHabits()
    val allCompletions: Flow<List<HabitCompletionEntity>> = habitDao.observeAllCompletions()
    val routines: Flow<List<RoutineEntity>> = routineDao.observeActiveRoutines()
    val routineSteps: Flow<List<RoutineStepEntity>> = routineDao.observeAllSteps()
    val journeys: Flow<List<JourneyEntity>> = journeyDao.observeJourneys()
    val journeyProgress: Flow<List<JourneyProgressEntity>> = journeyDao.observeProgress()
    val journalEntries: Flow<List<JournalEntryEntity>> = journalDao.observeEntries()
    val moodRecords: Flow<List<MoodRecordEntity>> = moodDao.observeRecords()
    val achievements: Flow<List<AchievementEntity>> = achievementDao.observeAchievements()
    val wellnessSessions: Flow<List<WellnessSessionEntity>> = wellnessDao.observeSessions()

    fun completionsForToday(): Flow<List<HabitCompletionEntity>> =
        habitDao.observeCompletionsForDate(DateKeys.today())

    fun routineCompletionsForToday(): Flow<List<RoutineStepCompletionEntity>> =
        routineDao.observeCompletions(DateKeys.today())

    suspend fun seedDefaults() = db.withTransaction {
        if (habitDao.countActiveHabits() == 0) {
            listOf(
                HabitEntity(title = "Drink a glass of water", category = "Wellness", icon = "💧"),
                HabitEntity(title = "Move for 10 minutes", category = "Movement", icon = "🌿"),
                HabitEntity(title = "Read or learn", category = "Growth", icon = "📖"),
                HabitEntity(title = "Write one reflection", category = "Mindfulness", icon = "✍️")
            ).forEach { habitDao.insertHabit(it) }
        }
        if (routineDao.countRoutines() == 0) {
            val morning = routineDao.insertRoutine(
                RoutineEntity(title = "Morning reset", period = "Morning", sortOrder = 0)
            )
            listOf(
                "Wake up gently",
                "Drink water",
                "Make your bed",
                "Take five mindful breaths",
                "Move your body",
                "Choose today's priority"
            ).forEachIndexed { index, title ->
                routineDao.insertStep(
                    RoutineStepEntity(
                        routineId = morning,
                        title = title,
                        durationMinutes = if (index == 4) 10 else 2,
                        sortOrder = index
                    )
                )
            }
            val afternoon = routineDao.insertRoutine(
                RoutineEntity(title = "Afternoon recharge", period = "Afternoon", sortOrder = 1)
            )
            listOf(
                "Review your top goal",
                "Step away for a mindful break",
                "Drink some water",
                "Learn something for 15 minutes"
            ).forEachIndexed { index, title ->
                routineDao.insertStep(
                    RoutineStepEntity(
                        routineId = afternoon,
                        title = title,
                        durationMinutes = 5,
                        sortOrder = index
                    )
                )
            }
            val evening = routineDao.insertRoutine(
                RoutineEntity(title = "Evening wind-down", period = "Evening", sortOrder = 2)
            )
            listOf(
                "Notice one small win",
                "Prepare tomorrow's essentials",
                "Put screens away",
                "Relax and get ready for bed"
            ).forEachIndexed { index, title ->
                routineDao.insertStep(
                    RoutineStepEntity(
                        routineId = evening,
                        title = title,
                        durationMinutes = 5,
                        sortOrder = index
                    )
                )
            }
        }
        if (journeyDao.countJourneys() == 0) {
            listOf(
                JourneyEntity("morning", "Build Your Morning", "Create a gentle morning that gives your day direction.", 7, 0),
                JourneyEntity("discipline", "7 Days of Discipline", "Practise keeping one small promise to yourself each day.", 7, 1),
                JourneyEntity("sleep", "Better Sleep", "Build a calmer, more consistent evening rhythm.", 14, 2),
                JourneyEntity("mindful", "Mindful Living", "Bring more attention to ordinary moments.", 7, 3),
                JourneyEntity("confidence", "Build Your Confidence", "Grow confidence through action, reflection and self-trust.", 7, 4),
                JourneyEntity("focus", "Focus & Productivity", "Make space for meaningful work and thoughtful breaks.", 7, 5),
                JourneyEntity("digital", "Healthy Digital Habits", "Use your devices with intention instead of by default.", 7, 6),
                JourneyEntity("consistent", "A Consistent Lifestyle", "Build a flexible system you can return to.", 14, 7)
            ).forEach { journeyDao.saveJourney(it) }
        }
        if (achievementDao.getAllOnce().isEmpty()) {
            listOf(
                AchievementEntity("first_habit", "First Step", "Complete your first habit.", target = 1),
                AchievementEntity("three_days", "Three Active Days", "Log a habit on three different days.", target = 3),
                AchievementEntity("week", "A Week of Showing Up", "Complete habits on seven different days.", target = 7),
                AchievementEntity("ten_habits", "Habit Builder", "Log ten habit completions.", target = 10),
                AchievementEntity("journey", "Journey Starter", "Complete your first journey lesson.", target = 1),
                AchievementEntity("wellness", "Wellness Explorer", "Log a mood or complete a wellness session.", target = 1)
            ).forEach { achievementDao.save(it) }
        }
    }

    suspend fun saveProfile(profile: UserProfileEntity) = profileDao.save(profile)

    suspend fun clearAllData() = db.clearAllTables()

    suspend fun addHabit(
        title: String,
        category: String,
        icon: String,
        repeatDaysCsv: String = "1,2,3,4,5,6,7"
    ) {
        habitDao.insertHabit(
            HabitEntity(
                title = title,
                category = category,
                icon = icon,
                repeatDaysCsv = repeatDaysCsv,
                frequency = when (repeatDaysCsv) {
                    "1,2,3,4,5" -> "Weekdays"
                    "6,7" -> "Weekends"
                    else -> "Daily"
                }
            )
        )
    }

    suspend fun toggleHabit(habitId: Long, isDone: Boolean) {
        val today = DateKeys.today()
        if (isDone) habitDao.setCompletion(HabitCompletionEntity(habitId, today))
        else habitDao.removeCompletion(habitId, today)
        refreshAchievements()
    }

    suspend fun archiveHabit(id: Long) = habitDao.archiveHabit(id)

    suspend fun addRoutine(title: String, period: String) {
        val routineId = routineDao.insertRoutine(
            RoutineEntity(title = title, period = period, sortOrder = 9)
        )
        routineDao.insertStep(
            RoutineStepEntity(routineId = routineId, title = "Choose one small action", durationMinutes = 5)
        )
    }

    suspend fun updateRoutineStep(step: RoutineStepEntity) = routineDao.updateStep(step)

    suspend fun deleteRoutine(id: Long) = routineDao.deleteRoutine(id)

    suspend fun reorderRoutineSteps(ordered: List<RoutineStepEntity>) {
        ordered.forEachIndexed { index, step ->
            routineDao.updateStep(step.copy(sortOrder = index))
        }
    }

    suspend fun addRoutineStep(routineId: Long, title: String, duration: Int) {
        routineDao.insertStep(
            RoutineStepEntity(
                routineId = routineId,
                title = title,
                durationMinutes = duration,
                sortOrder = routineDao.getStepsOnce(routineId).size
            )
        )
    }

    suspend fun toggleRoutineStep(stepId: Long, isDone: Boolean) {
        val today = DateKeys.today()
        if (isDone) routineDao.completeStep(RoutineStepCompletionEntity(stepId, today))
        else routineDao.undoStep(stepId, today)
    }

    suspend fun deleteRoutineStep(stepId: Long) = routineDao.deleteStep(stepId)

    suspend fun startOrAdvanceJourney(journey: JourneyEntity) {
        val existing = journeyDao.getProgress(journey.id)
        val next = when {
            existing == null -> JourneyProgressEntity(
                journeyId = journey.id,
                title = journey.title,
                currentDay = 1,
                completedDays = 0,
                isCompleted = false
            )
            existing.isCompleted -> return
            else -> {
                val completed = (existing.completedDays + 1).coerceAtMost(journey.durationDays)
                existing.copy(
                    currentDay = (completed + 1).coerceAtMost(journey.durationDays),
                    completedDays = completed,
                    isCompleted = completed >= journey.durationDays
                )
            }
        }
        journeyDao.startJourney(next)
        refreshAchievements()
    }

    suspend fun saveMood(mood: String, labels: String, note: String) {
        moodDao.save(
            MoodRecordEntity(
                dateKey = DateKeys.today(),
                mood = mood,
                emotionLabelsCsv = labels,
                note = note
            )
        )
        refreshAchievements()
    }

    suspend fun saveReflection(prompt: String, response: String) {
        journalDao.insert(
            JournalEntryEntity(
                dateKey = DateKeys.today(),
                prompt = prompt,
                response = response
            )
        )
    }

    suspend fun saveWellnessSession(kind: String, seconds: Int) {
        if (seconds > 0) {
            wellnessDao.insert(WellnessSessionEntity(kind = kind, durationSeconds = seconds))
            refreshAchievements()
        }
    }

    suspend fun refreshAchievements() {
        val all = habitDao.observeAllCompletions().first()
        val uniqueDays = all.map { it.completedOn }.distinct().size
        val journeyCount = journeyDao.observeProgress().first().sumOf { it.completedDays }
        val moodCount = moodDao.observeRecords().first().size + wellnessDao.observeSessions().first().size
        val rules = mapOf(
            "first_habit" to all.size,
            "three_days" to uniqueDays,
            "week" to uniqueDays,
            "ten_habits" to all.size,
            "journey" to journeyCount,
            "wellness" to moodCount
        )
        achievementDao.getAllOnce().forEach { item ->
            val computed = (rules[item.id] ?: 0).coerceAtMost(item.target)
            val progress = maxOf(item.progress, computed)
            val unlocked = item.isUnlocked || progress >= item.target
            achievementDao.save(
                item.copy(
                    progress = progress,
                    isUnlocked = unlocked,
                    unlockedAt = if (unlocked) item.unlockedAt ?: System.currentTimeMillis() else null
                )
            )
        }
    }

    suspend fun exportToJson(): String {
        val root = JSONObject()
        val currentProfile = profile.first()
        if (currentProfile != null) {
            root.put("profile", JSONObject().apply {
                put("name", currentProfile.name)
                put("ageRange", currentProfile.ageRange)
                put("wakeTime", currentProfile.wakeTime)
                put("bedtime", currentProfile.bedtime)
                put("goals", currentProfile.goalsCsv)
                put("reminderTime", currentProfile.reminderTime)
                put("themeMode", currentProfile.themeMode)
                put("difficulty", currentProfile.challengeDifficulty)
            })
        }
        root.put("habits", JSONArray().apply {
            habitDao.getAllHabitsOnce().forEach { h ->
                put(JSONObject().apply {
                    put("id", h.id)
                    put("title", h.title)
                    put("category", h.category)
                    put("frequency", h.frequency)
                    put("archived", h.isArchived)
                })
            }
        })
        root.put("habitCompletions", JSONArray().apply {
            allCompletions.first().forEach { c ->
                put(JSONObject().apply {
                    put("habitId", c.habitId)
                    put("completedOn", c.completedOn)
                })
            }
        })
        root.put("journeys", JSONArray().apply {
            journeyProgress.first().forEach { j ->
                put(JSONObject().apply {
                    put("title", j.title)
                    put("completedDays", j.completedDays)
                    put("isCompleted", j.isCompleted)
                })
            }
        })
        root.put("moods", JSONArray().apply {
            moodRecords.first().forEach { m ->
                put(JSONObject().apply {
                    put("date", m.dateKey)
                    put("mood", m.mood)
                    put("labels", m.emotionLabelsCsv)
                    put("note", m.note)
                })
            }
        })
        root.put("reflections", JSONArray().apply {
            journalEntries.first().forEach { e ->
                put(JSONObject().apply {
                    put("date", e.dateKey)
                    put("prompt", e.prompt)
                    put("response", e.response)
                })
            }
        })
        root.put("wellnessSessions", JSONArray().apply {
            wellnessSessions.first().forEach { s ->
                put(JSONObject().apply {
                    put("kind", s.kind)
                    put("durationSeconds", s.durationSeconds)
                })
            }
        })
        return root.toString(2)
    }
}
