package br.com.calisteniaqueimacalorias.domain.model

data class WorkoutSession(
    val id: Long = 0,
    val circuitName: String,
    val timestampMillis: Long,
    val durationSeconds: Int,
    val estimatedKcal: Double,
    val exercisesCompleted: Int,
    val weightUsedKg: Double,
    val usedDefaultWeight: Boolean,
    val syncedToHealthConnect: Boolean = false
)

data class HistoryStats(
    val kcalToday: Double,
    val kcalThisWeek: Double,
    val totalWorkouts: Int,
    val currentStreakDays: Int
)

enum class ThemeMode(val label: String) {
    SYSTEM("Automático (sistema)"),
    LIGHT("Claro"),
    DARK("Escuro")
}

data class UserSettings(
    val weightKg: Double? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val healthConnectSyncEnabled: Boolean = false
) {
    val effectiveWeightKg: Double
        get() = weightKg ?: DEFAULT_WEIGHT_KG

    val isUsingDefaultWeight: Boolean
        get() = weightKg == null

    companion object {
        const val DEFAULT_WEIGHT_KG = 80.0
    }
}
