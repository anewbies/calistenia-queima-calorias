package br.com.calisteniaqueimacalorias.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.PlannedStep
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit
import br.com.calisteniaqueimacalorias.domain.model.WorkoutSession
import br.com.calisteniaqueimacalorias.util.WorkoutFeedbackManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class PlayerPhase {
    LOADING,
    COUNTDOWN,
    WORK,
    REST,
    COMPLETED,
    ERROR
}

enum class HealthSyncState {
    IDLE,
    SYNCING,
    SYNCED,
    FAILED
}

data class WorkoutPlayerUiState(
    val phase: PlayerPhase = PlayerPhase.LOADING,
    val circuitName: String = "",
    val steps: List<PlannedStep> = emptyList(),
    val currentStepIndex: Int = 0,
    val currentExercise: Exercise? = null,
    val nextExercise: Exercise? = null,
    val nextSetInfo: String? = null,
    val secondsRemaining: Int = 5,
    val phaseTotalSeconds: Int = 5,
    val isPaused: Boolean = false,
    val elapsedActiveSeconds: Int = 0,
    val accumulatedKcal: Double = 0.0,
    val completedExerciseCount: Int = 0,
    val completedExerciseNames: List<String> = emptyList(),
    val weightUsedKg: Double = UserSettings.DEFAULT_WEIGHT_KG,
    val usedDefaultWeight: Boolean = true,
    val savedToHistory: Boolean = false,
    val healthSyncState: HealthSyncState = HealthSyncState.IDLE
)

class WorkoutPlayerViewModel(
    private val circuitId: String,
    private val repository: CalisteniaRepository,
    private val feedbackManager: WorkoutFeedbackManager,
    private val healthConnectManager: HealthConnectManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutPlayerUiState())
    val uiState: StateFlow<WorkoutPlayerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var currentSettings: UserSettings = UserSettings()
    private val completedIndices = mutableSetOf<Int>()

    init {
        loadCircuit()
    }

    private fun loadCircuit() {
        viewModelScope.launch {
            currentSettings = repository.settingsFlow.first()
            val circuit: WorkoutCircuit? = repository.getCircuitById(circuitId)
            val expanded = circuit?.toExpandedSteps().orEmpty()
            if (circuit == null || expanded.isEmpty()) {
                _uiState.value = WorkoutPlayerUiState(phase = PlayerPhase.ERROR)
                return@launch
            }

            val firstEx = repository.exercisesById[expanded.first().exerciseId]
            val secondInfo = getNextExerciseInfo(expanded, 0)

            _uiState.value = WorkoutPlayerUiState(
                phase = PlayerPhase.COUNTDOWN,
                circuitName = circuit.name,
                steps = expanded,
                currentStepIndex = 0,
                currentExercise = firstEx,
                nextExercise = secondInfo.first,
                nextSetInfo = secondInfo.second,
                secondsRemaining = INITIAL_COUNTDOWN_SECONDS,
                phaseTotalSeconds = INITIAL_COUNTDOWN_SECONDS,
                isPaused = false,
                weightUsedKg = currentSettings.effectiveWeightKg,
                usedDefaultWeight = currentSettings.isUsingDefaultWeight
            )
            startTimerLoop()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (state.isPaused) continue
                if (state.phase == PlayerPhase.COMPLETED ||
                    state.phase == PlayerPhase.LOADING ||
                    state.phase == PlayerPhase.ERROR
                ) {
                    break
                }

                val nextElapsed = if (state.phase == PlayerPhase.WORK || state.phase == PlayerPhase.REST) {
                    state.elapsedActiveSeconds + 1
                } else {
                    state.elapsedActiveSeconds
                }

                val addedKcal = when (state.phase) {
                    PlayerPhase.WORK -> {
                        val met = state.currentExercise?.met ?: 5.0
                        CalorieCalculator.calculateKcal(met, currentSettings.weightKg, 1)
                    }
                    PlayerPhase.REST -> {
                        CalorieCalculator.calculateKcal(CalorieCalculator.REST_MET, currentSettings.weightKg, 1)
                    }
                    else -> 0.0
                }

                val nextRemaining = state.secondsRemaining - 1

                if (nextRemaining > 0) {
                    if (nextRemaining in 1..3) {
                        feedbackManager.playCountdownTick(
                            currentSettings.soundEnabled,
                            currentSettings.vibrationEnabled
                        )
                    }
                    _uiState.value = state.copy(
                        secondsRemaining = nextRemaining,
                        elapsedActiveSeconds = nextElapsed,
                        accumulatedKcal = state.accumulatedKcal + addedKcal
                    )
                } else {
                    _uiState.value = state.copy(
                        elapsedActiveSeconds = nextElapsed,
                        accumulatedKcal = state.accumulatedKcal + addedKcal
                    )
                    advancePhase(markWorkCompleted = state.phase == PlayerPhase.WORK)
                }
            }
        }
    }

    fun togglePause() {
        val state = _uiState.value
        if (state.phase == PlayerPhase.COMPLETED || state.phase == PlayerPhase.ERROR) return
        _uiState.value = state.copy(isPaused = !state.isPaused)
    }

    fun skipStep() {
        val state = _uiState.value
        if (state.phase == PlayerPhase.COMPLETED || state.phase == PlayerPhase.ERROR) return
        when (state.phase) {
            PlayerPhase.COUNTDOWN -> startWorkAt(0, playTone = true)
            PlayerPhase.WORK -> advancePhase(markWorkCompleted = false)
            PlayerPhase.REST -> startWorkAt(state.currentStepIndex + 1, playTone = true)
            else -> Unit
        }
    }

    fun previousStep() {
        val state = _uiState.value
        if (state.phase == PlayerPhase.COMPLETED || state.phase == PlayerPhase.ERROR) return
        when (state.phase) {
            PlayerPhase.COUNTDOWN -> {
                _uiState.value = state.copy(
                    secondsRemaining = INITIAL_COUNTDOWN_SECONDS,
                    phaseTotalSeconds = INITIAL_COUNTDOWN_SECONDS
                )
            }
            PlayerPhase.REST -> {
                startWorkAt(state.currentStepIndex, playTone = true)
            }
            PlayerPhase.WORK -> {
                val targetIndex = (state.currentStepIndex - 1).coerceAtLeast(0)
                startWorkAt(targetIndex, playTone = true)
            }
            else -> Unit
        }
    }

    private fun advancePhase(markWorkCompleted: Boolean) {
        val state = _uiState.value
        when (state.phase) {
            PlayerPhase.COUNTDOWN -> {
                startWorkAt(0, playTone = true)
            }
            PlayerPhase.WORK -> {
                if (markWorkCompleted) {
                    completedIndices.add(state.currentStepIndex)
                }
                val currentStep = state.steps.getOrNull(state.currentStepIndex)
                val hasMoreSteps = state.currentStepIndex < state.steps.lastIndex
                if (!hasMoreSteps) {
                    finishWorkout()
                } else if (currentStep != null && currentStep.restSeconds > 0) {
                    startRestAfter(state.currentStepIndex, currentStep.restSeconds)
                } else {
                    startWorkAt(state.currentStepIndex + 1, playTone = true)
                }
            }
            PlayerPhase.REST -> {
                val nextIndex = state.currentStepIndex + 1
                if (nextIndex >= state.steps.size) {
                    finishWorkout()
                } else {
                    startWorkAt(nextIndex, playTone = true)
                }
            }
            else -> Unit
        }
    }

    private fun startWorkAt(index: Int, playTone: Boolean) {
        val state = _uiState.value
        val step = state.steps.getOrNull(index) ?: run {
            finishWorkout()
            return
        }
        val ex = repository.exercisesById[step.exerciseId]
        val nextInfo = getNextExerciseInfo(state.steps, index)

        if (playTone) {
            feedbackManager.playPhaseChange(
                soundEnabled = currentSettings.soundEnabled,
                vibrationEnabled = currentSettings.vibrationEnabled,
                isWorkStart = true
            )
        }

        _uiState.value = state.copy(
            phase = PlayerPhase.WORK,
            currentStepIndex = index,
            currentExercise = ex,
            nextExercise = nextInfo.first,
            nextSetInfo = nextInfo.second,
            secondsRemaining = step.workSeconds,
            phaseTotalSeconds = step.workSeconds,
            completedExerciseCount = completedIndices.size
        )
    }

    private fun startRestAfter(currentIndex: Int, restSeconds: Int) {
        val state = _uiState.value
        val nextIndex = currentIndex + 1
        val nextStep = state.steps.getOrNull(nextIndex)
        val nextEx = nextStep?.let { repository.exercisesById[it.exerciseId] }
        val nextLabel = nextStep?.let { "Série ${it.setNumber}/${it.totalSets}" }

        feedbackManager.playPhaseChange(
            soundEnabled = currentSettings.soundEnabled,
            vibrationEnabled = currentSettings.vibrationEnabled,
            isWorkStart = false
        )

        _uiState.value = state.copy(
            phase = PlayerPhase.REST,
            currentStepIndex = currentIndex,
            currentExercise = nextEx ?: state.currentExercise,
            nextExercise = nextEx,
            nextSetInfo = nextLabel,
            secondsRemaining = restSeconds,
            phaseTotalSeconds = restSeconds,
            completedExerciseCount = completedIndices.size
        )
    }

    private fun finishWorkout() {
        timerJob?.cancel()
        val state = _uiState.value
        if (state.phase == PlayerPhase.COMPLETED) return

        feedbackManager.playWorkoutComplete(
            soundEnabled = currentSettings.soundEnabled,
            vibrationEnabled = currentSettings.vibrationEnabled
        )

        val completedNames = completedIndices.sorted()
            .mapNotNull { idx -> state.steps.getOrNull(idx)?.exerciseId }
            .mapNotNull { id -> repository.exercisesById[id]?.name }
            .distinct()

        val finalCount = completedIndices.size.coerceAtLeast(if (state.elapsedActiveSeconds > 0) 1 else 0)
        val finalDuration = state.elapsedActiveSeconds.coerceAtLeast(1)
        val finalKcal = state.accumulatedKcal

        _uiState.value = state.copy(
            phase = PlayerPhase.COMPLETED,
            isPaused = false,
            secondsRemaining = 0,
            completedExerciseCount = finalCount,
            completedExerciseNames = completedNames
        )

        if (!state.savedToHistory) {
            viewModelScope.launch {
                val endMillis = System.currentTimeMillis()
                val startMillis = (endMillis - finalDuration * 1000L)
                    .coerceAtMost(endMillis - 1000L)

                val savedRowId = repository.saveWorkoutSession(
                    WorkoutSession(
                        circuitName = state.circuitName,
                        timestampMillis = endMillis,
                        durationSeconds = finalDuration,
                        estimatedKcal = finalKcal,
                        exercisesCompleted = finalCount,
                        weightUsedKg = state.weightUsedKg,
                        usedDefaultWeight = state.usedDefaultWeight,
                        syncedToHealthConnect = false
                    )
                )
                _uiState.value = _uiState.value.copy(savedToHistory = true)

                val latestSettings = repository.settingsFlow.first()
                if (latestSettings.healthConnectSyncEnabled) {
                    _uiState.value = _uiState.value.copy(healthSyncState = HealthSyncState.SYNCING)
                    val syncResult = healthConnectManager.writeWorkoutSession(
                        circuitName = state.circuitName,
                        startTimeMillis = startMillis,
                        endTimeMillis = endMillis,
                        estimatedKcal = finalKcal,
                        exercisesCompleted = finalCount
                    )
                    if (syncResult.isSuccess) {
                        repository.markSessionSyncedToHealthConnect(savedRowId)
                        _uiState.value = _uiState.value.copy(healthSyncState = HealthSyncState.SYNCED)
                    } else {
                        _uiState.value = _uiState.value.copy(healthSyncState = HealthSyncState.FAILED)
                    }
                }
            }
        }
    }

    private fun getNextExerciseInfo(
        steps: List<PlannedStep>,
        currentIndex: Int
    ): Pair<Exercise?, String?> {
        val nextStep = steps.getOrNull(currentIndex + 1) ?: return null to null
        val ex = repository.exercisesById[nextStep.exerciseId]
        val setLabel = "Série ${nextStep.setNumber}/${nextStep.totalSets}"
        return ex to setLabel
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        const val INITIAL_COUNTDOWN_SECONDS = 5

        fun factory(
            circuitId: String,
            repository: CalisteniaRepository,
            feedbackManager: WorkoutFeedbackManager,
            healthConnectManager: HealthConnectManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorkoutPlayerViewModel(
                    circuitId,
                    repository,
                    feedbackManager,
                    healthConnectManager
                ) as T
            }
        }
    }
}
