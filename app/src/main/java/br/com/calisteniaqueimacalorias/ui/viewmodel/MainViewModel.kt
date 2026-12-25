package br.com.calisteniaqueimacalorias.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.data.health.HealthConnectStatus
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.domain.model.CircuitExerciseItem
import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.ExerciseCategory
import br.com.calisteniaqueimacalorias.domain.model.HistoryStats
import br.com.calisteniaqueimacalorias.domain.model.ImpactType
import br.com.calisteniaqueimacalorias.domain.model.ThemeMode
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit
import br.com.calisteniaqueimacalorias.domain.model.WorkoutSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class ExerciseFilterState(
    val query: String = "",
    val category: ExerciseCategory? = null,
    val level: DifficultyLevel? = null,
    val impact: ImpactType? = null,
    val favoritesOnly: Boolean = false
)

class MainViewModel(
    val repository: CalisteniaRepository,
    val healthConnectManager: HealthConnectManager
) : ViewModel() {

    val allExercises: List<Exercise> = repository.allExercises
    val exercisesById: Map<String, Exercise> = repository.exercisesById
    val presetCircuits: List<WorkoutCircuit> = repository.presetCircuits

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val customWorkouts: StateFlow<List<WorkoutCircuit>> = repository.customWorkoutsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<WorkoutSession>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyStats: StateFlow<HistoryStats> = history
        .map { sessions -> computeHistoryStats(sessions) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HistoryStats(0.0, 0.0, 0, 0)
        )

    private val _healthConnectStatus = MutableStateFlow(HealthConnectStatus())
    val healthConnectStatus: StateFlow<HealthConnectStatus> = _healthConnectStatus.asStateFlow()

    private val _filterState = MutableStateFlow(ExerciseFilterState())
    val filterState: StateFlow<ExerciseFilterState> = _filterState

    val filteredExercises: StateFlow<List<Exercise>> = combine(
        _filterState,
        favoriteIds
    ) { filter, favs ->
        val q = filter.query.trim().lowercase()
        allExercises.filter { ex ->
            val matchQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.musclesWorked.any { it.lowercase().contains(q) } ||
                ex.category.label.lowercase().contains(q)
            val matchCat = filter.category == null || ex.category == filter.category
            val matchLevel = filter.level == null || ex.level == filter.level
            val matchImpact = filter.impact == null || ex.impact == filter.impact
            val matchFav = !filter.favoritesOnly || favs.contains(ex.id)
            matchQuery && matchCat && matchLevel && matchImpact && matchFav
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allExercises)

    init {
        refreshHealthConnectStatus()
    }

    fun refreshHealthConnectStatus() {
        viewModelScope.launch {
            _healthConnectStatus.value = healthConnectManager.getStatus()
        }
    }

    fun onHealthConnectPermissionsResult(granted: Set<String>) {
        viewModelScope.launch {
            val status = healthConnectManager.getStatus()
            _healthConnectStatus.value = status
            if (status.hasWritePermissions) {
                repository.setHealthConnectSyncEnabled(true)
            }
        }
    }

    fun updateHealthConnectSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHealthConnectSyncEnabled(enabled)
        }
    }

    fun importWeightFromHealthConnect(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = healthConnectManager.readLatestWeightKg()
            result.onSuccess { weightKg ->
                if (weightKg != null && weightKg in 25.0..300.0) {
                    repository.setWeightKg(weightKg)
                    onResult("Peso importado do Health Connect: ${String.format("%.1f", weightKg)} kg")
                } else {
                    onResult("Nenhum peso corporal encontrado no Health Connect.")
                }
            }.onFailure { err ->
                onResult(err.message ?: "Não foi possível ler o peso do Health Connect.")
            }
        }
    }

    fun syncHistorySessionToHealthConnect(
        session: WorkoutSession,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            val endMillis = session.timestampMillis
            val startMillis = (endMillis - session.durationSeconds * 1000L)
                .coerceAtMost(endMillis - 1000L)

            val result = healthConnectManager.writeWorkoutSession(
                circuitName = session.circuitName,
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                estimatedKcal = session.estimatedKcal,
                exercisesCompleted = session.exercisesCompleted
            )
            result.onSuccess {
                repository.markSessionSyncedToHealthConnect(session.id)
                onResult("Treino sincronizado com o Health Connect!")
            }.onFailure { err ->
                onResult(err.message ?: "Erro ao sincronizar com o Health Connect.")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategory(category: ExerciseCategory?) {
        _filterState.value = _filterState.value.copy(
            category = if (_filterState.value.category == category) null else category
        )
    }

    fun selectLevel(level: DifficultyLevel?) {
        _filterState.value = _filterState.value.copy(
            level = if (_filterState.value.level == level) null else level
        )
    }

    fun selectImpact(impact: ImpactType?) {
        _filterState.value = _filterState.value.copy(
            impact = if (_filterState.value.impact == impact) null else impact
        )
    }

    fun toggleFavoritesFilter() {
        _filterState.value = _filterState.value.copy(
            favoritesOnly = !_filterState.value.favoritesOnly
        )
    }

    fun clearFilters() {
        _filterState.value = ExerciseFilterState()
    }

    fun toggleFavorite(exerciseId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(exerciseId)
        }
    }

    fun updateWeightKg(weightKg: Double?) {
        viewModelScope.launch {
            repository.setWeightKg(weightKg)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun updateSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
        }
    }

    fun updateVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVibrationEnabled(enabled)
        }
    }

    fun saveCustomWorkout(
        existingId: Long? = null,
        name: String,
        items: List<CircuitExerciseItem>,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = repository.saveCustomWorkout(existingId, name, items)
            onSaved(savedId)
        }
    }

    fun deleteCustomWorkout(circuitId: String) {
        val dbId = circuitId.removePrefix(CalisteniaRepository.CUSTOM_PREFIX).toLongOrNull() ?: return
        viewModelScope.launch {
            repository.deleteCustomWorkout(dbId)
        }
    }

    fun deleteHistorySession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteHistorySession(sessionId)
        }
    }

    fun findCircuitSync(circuitId: String): WorkoutCircuit? {
        return presetCircuits.find { it.id == circuitId }
            ?: customWorkouts.value.find { it.id == circuitId }
    }

    private fun computeHistoryStats(sessions: List<WorkoutSession>): HistoryStats {
        if (sessions.isEmpty()) return HistoryStats(0.0, 0.0, 0, 0)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val weekStart = today.minusDays(6)

        var kcalToday = 0.0
        var kcalWeek = 0.0

        sessions.forEach { session ->
            val date = Instant.ofEpochMilli(session.timestampMillis).atZone(zone).toLocalDate()
            if (date == today) {
                kcalToday += session.estimatedKcal
            }
            if (!date.isBefore(weekStart) && !date.isAfter(today)) {
                kcalWeek += session.estimatedKcal
            }
        }

        val streak = CalorieCalculator.calculateStreakDays(sessions, today = today, zoneId = zone)
        return HistoryStats(
            kcalToday = kcalToday,
            kcalThisWeek = kcalWeek,
            totalWorkouts = sessions.size,
            currentStreakDays = streak
        )
    }

    companion object {
        fun factory(
            repository: CalisteniaRepository,
            healthConnectManager: HealthConnectManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(repository, healthConnectManager) as T
                }
            }
    }
}
