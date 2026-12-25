package br.com.calisteniaqueimacalorias.domain.model

data class CircuitExerciseItem(
    val exerciseId: String,
    val sets: Int,
    val workSeconds: Int,
    val restSeconds: Int
)

data class WorkoutCircuit(
    val id: String,
    val name: String,
    val subtitle: String,
    val goal: String,
    val level: DifficultyLevel,
    val isLowImpact: Boolean,
    val sets: Int,
    val workSeconds: Int,
    val restSeconds: Int,
    val exerciseIds: List<String>,
    val isCustom: Boolean = false,
    /** Para treinos livres em que cada exercício pode ter séries e tempos próprios */
    val customItems: List<CircuitExerciseItem>? = null
) {
    /**
     * Expande o circuito em uma lista linear de itens (exercício, série atual, total de séries, trabalho, descanso).
     */
    fun toExpandedSteps(): List<PlannedStep> {
        val result = mutableListOf<PlannedStep>()
        if (customItems != null) {
            customItems.forEach { item ->
                for (setNum in 1..item.sets) {
                    result.add(
                        PlannedStep(
                            exerciseId = item.exerciseId,
                            setNumber = setNum,
                            totalSets = item.sets,
                            workSeconds = item.workSeconds,
                            restSeconds = item.restSeconds
                        )
                    )
                }
            }
        } else {
            // Formato circuito clássico: passa por todos os exercícios em cada série
            for (setNum in 1..sets) {
                exerciseIds.forEach { exId ->
                    result.add(
                        PlannedStep(
                            exerciseId = exId,
                            setNumber = setNum,
                            totalSets = sets,
                            workSeconds = workSeconds,
                            restSeconds = restSeconds
                        )
                    )
                }
            }
        }
        return result
    }

    fun totalDurationSeconds(): Int {
        val steps = toExpandedSteps()
        if (steps.isEmpty()) return 0
        var total = 0
        steps.forEachIndexed { index, step ->
            total += step.workSeconds
            if (index < steps.lastIndex) {
                total += step.restSeconds
            }
        }
        return total
    }

    fun uniqueExerciseCount(): Int {
        return customItems?.map { it.exerciseId }?.distinct()?.size ?: exerciseIds.distinct().size
    }
}

data class PlannedStep(
    val exerciseId: String,
    val setNumber: Int,
    val totalSets: Int,
    val workSeconds: Int,
    val restSeconds: Int
)
