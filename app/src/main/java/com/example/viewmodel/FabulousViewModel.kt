package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsOnboarding : ProfileUiState
    data class Ready(val profile: UserProfileEntity) : ProfileUiState
}

class FabulousViewModel(private val repository: AppRepository) : ViewModel() {
    val profileUiState: StateFlow<ProfileUiState> = repository.profile
        .map { entity ->
            if (entity == null) ProfileUiState.NeedsOnboarding else ProfileUiState.Ready(entity)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState.Loading)

    val profile = repository.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val habits = repository.habits.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allCompletions = repository.allCompletions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val todayCompletions = repository.completionsForToday().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val routines = repository.routines.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val routineSteps = repository.routineSteps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val todayRoutineCompletions = repository.routineCompletionsForToday().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val journeys = repository.journeys.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val journeyProgress = repository.journeyProgress.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val journalEntries = repository.journalEntries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val moodRecords = repository.moodRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val achievements = repository.achievements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val wellnessSessions = repository.wellnessSessions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun seedDefaults() {
        viewModelScope.launch { repository.seedDefaults() }
    }

    fun saveProfile(profile: UserProfileEntity) {
        viewModelScope.launch { repository.saveProfile(profile) }
    }

    fun completeOnboarding(profile: UserProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            repository.seedDefaults()
        }
    }

    fun clearAllData() {
        viewModelScope.launch { repository.clearAllData() }
    }

    fun addHabit(title: String, category: String, icon: String, repeatDaysCsv: String) {
        viewModelScope.launch { repository.addHabit(title, category, icon, repeatDaysCsv) }
    }

    fun toggleHabit(id: Long, checked: Boolean) {
        viewModelScope.launch { repository.toggleHabit(id, checked) }
    }

    fun archiveHabit(id: Long) {
        viewModelScope.launch { repository.archiveHabit(id) }
    }

    fun addRoutine(title: String, period: String) {
        viewModelScope.launch { repository.addRoutine(title, period) }
    }

    fun addRoutineStep(routineId: Long, title: String, minutes: Int) {
        viewModelScope.launch { repository.addRoutineStep(routineId, title, minutes) }
    }

    fun updateRoutineStep(step: RoutineStepEntity) {
        viewModelScope.launch { repository.updateRoutineStep(step) }
    }

    fun deleteRoutineStep(id: Long) {
        viewModelScope.launch { repository.deleteRoutineStep(id) }
    }

    fun deleteRoutine(id: Long) {
        viewModelScope.launch { repository.deleteRoutine(id) }
    }

    fun reorderRoutineSteps(steps: List<RoutineStepEntity>) {
        viewModelScope.launch { repository.reorderRoutineSteps(steps) }
    }

    fun toggleRoutineStep(id: Long, checked: Boolean) {
        viewModelScope.launch { repository.toggleRoutineStep(id, checked) }
    }

    fun startOrAdvanceJourney(journey: JourneyEntity) {
        viewModelScope.launch { repository.startOrAdvanceJourney(journey) }
    }

    fun saveMood(mood: String, labels: String, note: String) {
        viewModelScope.launch { repository.saveMood(mood, labels, note) }
    }

    fun saveReflection(prompt: String, response: String) {
        viewModelScope.launch { repository.saveReflection(prompt, response) }
    }

    fun saveWellnessSession(kind: String, seconds: Int) {
        viewModelScope.launch { repository.saveWellnessSession(kind, seconds) }
    }

    suspend fun exportJson(): String = repository.exportToJson()

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FabulousViewModel::class.java)) {
                return FabulousViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
