package br.com.calisteniaqueimacalorias.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteExerciseEntity::class,
        WorkoutHistoryEntity::class,
        CustomWorkoutEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun workoutHistoryDao(): WorkoutHistoryDao
    abstract fun customWorkoutDao(): CustomWorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "calistenia_queima_calorias.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
