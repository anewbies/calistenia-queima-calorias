package br.com.calisteniaqueimacalorias.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT exerciseId FROM favorite_exercises")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteExerciseEntity)

    @Query("DELETE FROM favorite_exercises WHERE exerciseId = :exerciseId")
    suspend fun removeFavorite(exerciseId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_exercises WHERE exerciseId = :exerciseId)")
    suspend fun isFavorite(exerciseId: String): Boolean
}

@Dao
interface WorkoutHistoryDao {
    @Query("SELECT * FROM workout_history ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<WorkoutHistoryEntity>>

    @Insert
    suspend fun insert(entity: WorkoutHistoryEntity): Long

    @Query("UPDATE workout_history SET syncedToHealthConnect = 1 WHERE id = :id")
    suspend fun markSyncedToHealthConnect(id: Long)

    @Query("DELETE FROM workout_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workout_history")
    suspend fun deleteAll()
}

@Dao
interface CustomWorkoutDao {
    @Query("SELECT * FROM custom_workouts ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CustomWorkoutEntity>>

    @Query("SELECT * FROM custom_workouts WHERE id = :id")
    suspend fun getById(id: Long): CustomWorkoutEntity?

    @Insert
    suspend fun insert(entity: CustomWorkoutEntity): Long

    @Update
    suspend fun update(entity: CustomWorkoutEntity)

    @Query("DELETE FROM custom_workouts WHERE id = :id")
    suspend fun deleteById(id: Long)
}
