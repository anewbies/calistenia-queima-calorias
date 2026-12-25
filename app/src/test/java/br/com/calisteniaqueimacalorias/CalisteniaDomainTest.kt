package br.com.calisteniaqueimacalorias

import br.com.calisteniaqueimacalorias.data.catalog.CircuitCatalog
import br.com.calisteniaqueimacalorias.data.catalog.ExerciseCatalog
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.domain.model.CircuitExerciseItem
import br.com.calisteniaqueimacalorias.domain.model.ExerciseCategory
import br.com.calisteniaqueimacalorias.domain.model.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class CalisteniaDomainTest {

    @Test
    fun catalogHasAtLeast43ExercisesCoveringAllCategoriesAnd3Steps() {
        val exercises = ExerciseCatalog.allExercises
        assertTrue("Esperado pelo menos 43 exercícios, encontrado ${exercises.size}", exercises.size >= 43)

        // IDs únicos
        assertEquals(exercises.size, exercises.map { it.id }.distinct().size)

        // Todas as 7 categorias cobertas
        val coveredCategories = exercises.map { it.category }.toSet()
        ExerciseCategory.entries.forEach { cat ->
            assertTrue("Categoria ausente: ${cat.label}", coveredCategories.contains(cat))
        }

        // Cada exercício possui 3 passos de técnica e MET válido
        exercises.forEach { ex ->
            assertEquals("Exercício ${ex.name} deve ter 3 passos", 3, ex.techniqueSteps.size)
            assertTrue("MET inválido em ${ex.name}", ex.met > 0.0)
            assertTrue("Músculos vazios em ${ex.name}", ex.musclesWorked.isNotEmpty())
        }
    }

    @Test
    fun presetCircuitsHave7ItemsAndValidExerciseReferences() {
        val circuits = CircuitCatalog.presetCircuits
        assertEquals(7, circuits.size)

        circuits.forEach { circuit ->
            assertTrue("Circuito ${circuit.name} sem exercícios", circuit.exerciseIds.isNotEmpty())
            assertTrue("Duração inválida em ${circuit.name}", circuit.totalDurationSeconds() > 0)
            circuit.exerciseIds.forEach { exId ->
                assertNotNull("Exercício inexistente $exId em ${circuit.name}", ExerciseCatalog.getById(exId))
            }
        }
    }

    @Test
    fun calorieFormulaUsesMetTimesWeightTimesHoursWith80KgDefault() {
        // MET = 8.0, peso = 70 kg, 30 minutos (0.5 h) => 8 * 70 * 0.5 = 280 kcal
        val kcal70 = CalorieCalculator.calculateKcal(met = 8.0, weightKg = 70.0, durationSeconds = 1800)
        assertEquals(280.0, kcal70, 0.01)

        // Sem peso informado => usa 80 kg: 8 * 80 * 0.5 = 320 kcal
        val kcalDefault = CalorieCalculator.calculateKcal(met = 8.0, weightKg = null, durationSeconds = 1800)
        assertEquals(320.0, kcalDefault, 0.01)

        // kcal/min para MET 6.0 e 80 kg => 6 * 80 / 60 = 8.0 kcal/min
        assertEquals(8.0, CalorieCalculator.kcalPerMinute(6.0, null), 0.01)
    }

    @Test
    fun streakCalculatesConsecutiveDaysCorrectly() {
        val zone = ZoneId.of("America/Sao_Paulo")
        val today = LocalDate.of(2026, 12, 25)

        fun sessionOn(date: LocalDate) = WorkoutSession(
            circuitName = "Teste",
            timestampMillis = date.atTime(10, 0).atZone(zone).toInstant().toEpochMilli(),
            durationSeconds = 600,
            estimatedKcal = 100.0,
            exercisesCompleted = 6,
            weightUsedKg = 80.0,
            usedDefaultWeight = true
        )

        val sessions = listOf(
            sessionOn(today),
            sessionOn(today.minusDays(1)),
            sessionOn(today.minusDays(2)),
            sessionOn(today.minusDays(4)) // quebra o streak antes do dia -3
        )

        assertEquals(3, CalorieCalculator.calculateStreakDays(sessions, today = today, zoneId = zone))
    }

    @Test
    fun customWorkoutSerializationRoundTrip() {
        val items = listOf(
            CircuitExerciseItem("hiit_burpee_classico", sets = 3, workSeconds = 45, restSeconds = 15),
            CircuitExerciseItem("core_prancha", sets = 2, workSeconds = 60, restSeconds = 20)
        )
        val raw = CalisteniaRepository.serializeItems(items)
        val restored = CalisteniaRepository.deserializeItems(raw)
        assertEquals(items, restored)
    }

    @Test
    fun healthConnectPermissionsContainExerciseCaloriesAndWeight() {
        assertEquals(2, HealthConnectManager.WRITE_PERMISSIONS.size)
        assertEquals(3, HealthConnectManager.ALL_PERMISSIONS.size)
        assertTrue(HealthConnectManager.ALL_PERMISSIONS.contains("android.permission.health.WRITE_EXERCISE"))
        assertTrue(HealthConnectManager.ALL_PERMISSIONS.contains("android.permission.health.WRITE_TOTAL_CALORIES_BURNED"))
        assertTrue(HealthConnectManager.ALL_PERMISSIONS.contains("android.permission.health.READ_WEIGHT"))
    }
}
