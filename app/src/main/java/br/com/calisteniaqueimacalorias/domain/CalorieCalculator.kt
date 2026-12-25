package br.com.calisteniaqueimacalorias.domain

import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.UserSettings
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit
import br.com.calisteniaqueimacalorias.domain.model.WorkoutSession
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

object CalorieCalculator {
    const val REST_MET = 1.5

    /**
     * Fórmula padrão: kcal = MET × peso(kg) × horas
     */
    fun calculateKcal(met: Double, weightKg: Double?, durationSeconds: Int): Double {
        if (durationSeconds <= 0 || met <= 0.0) return 0.0
        val effectiveWeight = (weightKg ?: UserSettings.DEFAULT_WEIGHT_KG).coerceAtLeast(25.0)
        val hours = durationSeconds / 3600.0
        return met * effectiveWeight * hours
    }

    /**
     * Queima estimada em kcal/min para o peso informado (ou 80 kg padrão).
     */
    fun kcalPerMinute(met: Double, weightKg: Double?): Double {
        return calculateKcal(met = met, weightKg = weightKg, durationSeconds = 60)
    }

    /**
     * Estima as calorias totais de um circuito considerando fases de trabalho e descanso ativo leve.
     */
    fun estimateCircuitKcal(
        circuit: WorkoutCircuit,
        exerciseLookup: Map<String, Exercise>,
        weightKg: Double?
    ): Double {
        val steps = circuit.toExpandedSteps()
        if (steps.isEmpty()) return 0.0
        var total = 0.0
        steps.forEachIndexed { index, step ->
            val met = exerciseLookup[step.exerciseId]?.met ?: 5.0
            total += calculateKcal(met = met, weightKg = weightKg, durationSeconds = step.workSeconds)
            if (index < steps.lastIndex && step.restSeconds > 0) {
                total += calculateKcal(met = REST_MET, weightKg = weightKg, durationSeconds = step.restSeconds)
            }
        }
        return total
    }

    /**
     * Calcula a sequência atual de dias seguidos de treino (streak).
     * Se o usuário treinou hoje ou ontem, conta retroativamente todos os dias consecutivos.
     */
    fun calculateStreakDays(
        sessions: List<WorkoutSession>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int {
        if (sessions.isEmpty()) return 0
        val workoutDates = sessions
            .map { Instant.ofEpochMilli(it.timestampMillis).atZone(zoneId).toLocalDate() }
            .toSet()

        var cursor = when {
            workoutDates.contains(today) -> today
            workoutDates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        while (workoutDates.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun formatKcal(kcal: Double): String = "${kcal.roundToInt()} kcal"

    fun formatKcalPerMin(kcalPerMin: Double): String = String.format("%.1f kcal/min", kcalPerMin)

    fun formatDuration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return if (mins >= 60) {
            val hours = mins / 60
            val remMins = mins % 60
            String.format("%dh %02dmin", hours, remMins)
        } else if (secs == 0) {
            "$mins min"
        } else {
            String.format("%d:%02d min", mins, secs)
        }
    }

    fun formatTimerClock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format("%02d:%02d", mins, secs)
    }
}
