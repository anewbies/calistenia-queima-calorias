package br.com.calisteniaqueimacalorias.data.repository

import br.com.calisteniaqueimacalorias.data.catalog.CircuitCatalog
import br.com.calisteniaqueimacalorias.data.catalog.ExerciseCatalog
import br.com.calisteniaqueimacalorias.data.local.AppDatabase
import br.com.calisteniaqueimacalorias.data.local.CustomWorkoutEntity
import br.com.calisteniaqueimacalorias.data.local.FavoriteExerciseEntity
import br.com.calisteniaqueimacalorias.data.local.UserPreferencesRepository
import br.com.calisteniaqueimacalorias.data.local.WorkoutHistoryEntity
import br.com.calisteniaqueimacalorias.domain.model.CircuitExerciseItem
import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.ImpactType
import br.com.calisteniaqueimacalorias.domain.model.ThemeMode
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit
import br.com.calisteniaqueimacalorias.domain.model.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CalisteniaRepository(
    private val database: AppDatabase,
    private val preferences: UserPreferencesRepository
) {
    val allExercises: List<Exercise> = ExerciseCatalog.allExercises
    val exercisesById: Map<String, Exercise> = ExerciseCatalog.byId
    val presetCircuits: List<WorkoutCircuit> = CircuitCatalog.presetCircuits

    val settingsFlow: Flow<UserSettings> = preferences.settingsFlow

    val favoriteIdsFlow: Flow<Set<String>> = database.favoriteDao()
        .observeFavoriteIds()
        .map { it.toSet() }

    val historyFlow: Flow<List<WorkoutSession>> = database.workoutHistoryDao()
        .observeAll()
        .map { list ->
            list.map { entity ->
                WorkoutSession(
                    id = entity.id,
                    circuitName = entity.circuitName,
                    timestampMillis = entity.timestampMillis,
                    durationSeconds = entity.durationSeconds,
                    estimatedKcal = entity.estimatedKcal,
                    exercisesCompleted = entity.exercisesCompleted,
                    weightUsedKg = entity.weightUsedKg,
                    usedDefaultWeight = entity.usedDefaultWeight,
                    syncedToHealthConnect = entity.syncedToHealthConnect
                )
            }
        }

    val customWorkoutsFlow: Flow<List<WorkoutCircuit>> = database.customWorkoutDao()
        .observeAll()
        .map { entities -> entities.map { it.toWorkoutCircuit(exercisesById) } }

    suspend fun toggleFavorite(exerciseId: String) {
        val dao = database.favoriteDao()
        if (dao.isFavorite(exerciseId)) {
            dao.removeFavorite(exerciseId)
        } else {
            dao.addFavorite(FavoriteExerciseEntity(exerciseId))
        }
    }

    suspend fun saveWorkoutSession(session: WorkoutSession): Long {
        return database.workoutHistoryDao().insert(
            WorkoutHistoryEntity(
                circuitName = session.circuitName,
                timestampMillis = session.timestampMillis,
                durationSeconds = session.durationSeconds,
                estimatedKcal = session.estimatedKcal,
                exercisesCompleted = session.exercisesCompleted,
                weightUsedKg = session.weightUsedKg,
                usedDefaultWeight = session.usedDefaultWeight,
                syncedToHealthConnect = session.syncedToHealthConnect
            )
        )
    }

    suspend fun markSessionSyncedToHealthConnect(id: Long) {
        database.workoutHistoryDao().markSyncedToHealthConnect(id)
    }

    suspend fun deleteHistorySession(id: Long) {
        database.workoutHistoryDao().deleteById(id)
    }

    suspend fun saveCustomWorkout(
        existingId: Long? = null,
        name: String,
        items: List<CircuitExerciseItem>
    ): Long {
        val serialized = serializeItems(items)
        val trimmedName = name.trim().ifEmpty { "Meu Treino Livre" }
        return if (existingId != null && existingId > 0) {
            val existing = database.customWorkoutDao().getById(existingId)
            database.customWorkoutDao().update(
                CustomWorkoutEntity(
                    id = existingId,
                    name = trimmedName,
                    serializedItems = serialized,
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            existingId
        } else {
            database.customWorkoutDao().insert(
                CustomWorkoutEntity(
                    name = trimmedName,
                    serializedItems = serialized,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteCustomWorkout(id: Long) {
        database.customWorkoutDao().deleteById(id)
    }

    suspend fun getCircuitById(id: String): WorkoutCircuit? {
        CircuitCatalog.getById(id)?.let { return it }
        if (id.startsWith(CUSTOM_PREFIX)) {
            val dbId = id.removePrefix(CUSTOM_PREFIX).toLongOrNull() ?: return null
            return database.customWorkoutDao().getById(dbId)?.toWorkoutCircuit(exercisesById)
        }
        return null
    }

    suspend fun setWeightKg(weightKg: Double?) = preferences.setWeightKg(weightKg)
    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    suspend fun setSoundEnabled(enabled: Boolean) = preferences.setSoundEnabled(enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = preferences.setVibrationEnabled(enabled)
    suspend fun setHealthConnectSyncEnabled(enabled: Boolean) =
        preferences.setHealthConnectSyncEnabled(enabled)

    companion object {
        const val CUSTOM_PREFIX = "custom_"

        fun serializeItems(items: List<CircuitExerciseItem>): String {
            return items.joinToString(";") { item ->
                "${item.exerciseId}|${item.sets}|${item.workSeconds}|${item.restSeconds}"
            }
        }

        fun deserializeItems(raw: String): List<CircuitExerciseItem> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";").mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size < 4) return@mapNotNull null
                val exId = parts[0]
                val sets = parts[1].toIntOrNull()?.coerceIn(1, 10) ?: 2
                val work = parts[2].toIntOrNull()?.coerceIn(10, 300) ?: 30
                val rest = parts[3].toIntOrNull()?.coerceIn(0, 180) ?: 15
                CircuitExerciseItem(exId, sets, work, rest)
            }
        }
    }
}

private fun CustomWorkoutEntity.toWorkoutCircuit(
    exercisesById: Map<String, Exercise>
): WorkoutCircuit {
    val items = CalisteniaRepository.deserializeItems(serializedItems)
        .filter { exercisesById.containsKey(it.exerciseId) }
    val exercises = items.mapNotNull { exercisesById[it.exerciseId] }
    val maxLevel = when {
        exercises.any { it.level == DifficultyLevel.AVANCADO } -> DifficultyLevel.AVANCADO
        exercises.any { it.level == DifficultyLevel.INTERMEDIARIO } -> DifficultyLevel.INTERMEDIARIO
        else -> DifficultyLevel.INICIANTE
    }
    val lowImpact = exercises.all { it.impact == ImpactType.SEM_IMPACTO }
    val avgWork = if (items.isNotEmpty()) items.map { it.workSeconds }.average().toInt() else 30
    val avgRest = if (items.isNotEmpty()) items.map { it.restSeconds }.average().toInt() else 15
    val maxSets = items.maxOfOrNull { it.sets } ?: 1

    return WorkoutCircuit(
        id = "${CalisteniaRepository.CUSTOM_PREFIX}$id",
        name = name,
        subtitle = "Treino personalizado • ${items.size} exercício(s)",
        goal = "Treino livre personalizado",
        level = maxLevel,
        isLowImpact = lowImpact,
        sets = maxSets,
        workSeconds = avgWork,
        restSeconds = avgRest,
        exerciseIds = items.map { it.exerciseId },
        isCustom = true,
        customItems = items
    )
}
