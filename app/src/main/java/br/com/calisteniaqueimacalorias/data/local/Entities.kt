package br.com.calisteniaqueimacalorias.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_exercises")
data class FavoriteExerciseEntity(
    @PrimaryKey val exerciseId: String
)

@Entity(tableName = "workout_history")
data class WorkoutHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val circuitName: String,
    val timestampMillis: Long,
    val durationSeconds: Int,
    val estimatedKcal: Double,
    val exercisesCompleted: Int,
    val weightUsedKg: Double,
    val usedDefaultWeight: Boolean,
    val syncedToHealthConnect: Boolean = false
)

/**
 * Treino livre salvo localmente.
 * Os itens são armazenados de forma simples e robusta em formato serializado (id|sets|work|rest;...)
 * para funcionar 100% offline sem precisar de bibliotecas externas de serialização.
 */
@Entity(tableName = "custom_workouts")
data class CustomWorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val serializedItems: String,
    val createdAtMillis: Long
)
