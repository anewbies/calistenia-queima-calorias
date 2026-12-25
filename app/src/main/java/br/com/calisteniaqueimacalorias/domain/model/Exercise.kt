package br.com.calisteniaqueimacalorias.domain.model

enum class ExerciseCategory(val label: String) {
    AQUECIMENTO("Aquecimento"),
    CARDIO_HIIT("Cardio HIIT"),
    PERNAS_GLUTEOS("Pernas e glúteos"),
    EMPURRAR("Empurrar"),
    PUXAR("Puxar"),
    CORE("Core"),
    MOBILIDADE("Mobilidade e alongamento")
}

enum class DifficultyLevel(val label: String) {
    INICIANTE("Iniciante"),
    INTERMEDIARIO("Intermediário"),
    AVANCADO("Avançado")
}

enum class ImpactType(val label: String) {
    SEM_IMPACTO("Sem impacto"),
    COM_IMPACTO("Com impacto")
}

/**
 * Define o padrão biomecânico da animação ilustrativa em loop de 3 segundos.
 */
enum class ExerciseAnimationType {
    JUMPING_JACK_LIGHT,
    RUN_IN_PLACE,
    ARM_CIRCLES,
    AIR_SQUAT,
    HIGH_MARCH,
    TRUNK_ROTATION_STAND,
    BURPEE,
    BURPEE_NO_JUMP,
    MOUNTAIN_CLIMBER,
    JUMPING_JACK,
    HIGH_KNEES,
    SKATER,
    JUMP_SQUAT,
    SPRAWL,
    LUNGE,
    GLUTE_BRIDGE,
    CALF_RAISE,
    SUMO_SQUAT,
    BULGARIAN_SPLIT_SQUAT,
    REVERSE_LUNGE,
    PUSH_UP,
    INCLINE_PUSH_UP,
    KNEE_PUSH_UP,
    DIAMOND_PUSH_UP,
    CHAIR_DIP,
    PIKE_PUSH_UP,
    ARCHER_PUSH_UP,
    PULL_UP,
    CHIN_UP,
    AUSTRALIAN_ROW,
    SUPERMAN,
    TOWEL_DOOR_ROW,
    PLANK,
    SIDE_PLANK,
    CRUNCH,
    LEG_RAISE,
    RUSSIAN_TWIST,
    DEAD_BUG,
    BICYCLE_CRUNCH,
    CAT_COW,
    HAMSTRING_STRETCH,
    HIP_OPENER,
    LYING_TORSO_TWIST,
    CHILDS_POSE
}

data class Exercise(
    val id: String,
    val name: String,
    val category: ExerciseCategory,
    val level: DifficultyLevel,
    val impact: ImpactType,
    val musclesWorked: List<String>,
    /** Equivalente metabólico usado na fórmula kcal = MET × peso(kg) × horas */
    val met: Double,
    /** Técnica em exatamente 3 passos curtos */
    val techniqueSteps: List<String>,
    val animationType: ExerciseAnimationType,
    val startPoseLabel: String,
    val endPoseLabel: String
)
