package br.com.calisteniaqueimacalorias.data.catalog

import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit

/**
 * 7 circuitos prontos por nível e objetivo, 100% offline.
 */
object CircuitCatalog {

    val presetCircuits: List<WorkoutCircuit> = listOf(
        WorkoutCircuit(
            id = "circ_queima_express_sem_impacto",
            name = "Queima Express Sem Impacto",
            subtitle = "Cardio e força leve protegendo as articulações",
            goal = "Emagrecimento leve • Sem saltos",
            level = DifficultyLevel.INICIANTE,
            isLowImpact = true,
            sets = 2,
            workSeconds = 35,
            restSeconds = 15,
            exerciseIds = listOf(
                "aq_polichinelo_leve",
                "aq_marcha_joelho_alto",
                "pernas_agachamento",
                "emp_flexao_inclinada",
                "pux_superman",
                "core_dead_bug"
            )
        ),
        WorkoutCircuit(
            id = "circ_corpo_todo",
            name = "Circuito Corpo Todo",
            subtitle = "Treino equilibrado de aquecimento ao core",
            goal = "Condicionamento geral e queima calórica",
            level = DifficultyLevel.INICIANTE,
            isLowImpact = false,
            sets = 2,
            workSeconds = 40,
            restSeconds = 20,
            exerciseIds = listOf(
                "aq_corrida_lugar",
                "hiit_jumping_jack",
                "pernas_agachamento",
                "emp_flexao_joelhos",
                "pernas_afundo",
                "pux_remada_toalha",
                "core_prancha",
                "mob_gato_vaca"
            )
        ),
        WorkoutCircuit(
            id = "circ_hiit_queima_gordura",
            name = "HIIT Queima Gordura",
            subtitle = "Alta intensidade em intervalos para máximo gasto calórico",
            goal = "Queima máxima de calorias",
            level = DifficultyLevel.INTERMEDIARIO,
            isLowImpact = false,
            sets = 3,
            workSeconds = 40,
            restSeconds = 20,
            exerciseIds = listOf(
                "hiit_jumping_jack",
                "hiit_mountain_climber",
                "hiit_high_knees",
                "hiit_skater",
                "hiit_sprawl",
                "core_bicicleta"
            )
        ),
        WorkoutCircuit(
            id = "circ_pernas_gluteos",
            name = "Pernas e Glúteos",
            subtitle = "Fortalecimento intenso de membros inferiores",
            goal = "Tonificação de pernas e glúteos",
            level = DifficultyLevel.INTERMEDIARIO,
            isLowImpact = true,
            sets = 3,
            workSeconds = 40,
            restSeconds = 15,
            exerciseIds = listOf(
                "aq_agachamento_sem_peso",
                "pernas_agachamento_sumo",
                "pernas_afundo",
                "pernas_avanco_reverso",
                "pernas_ponte_gluteo",
                "pernas_panturrilha"
            )
        ),
        WorkoutCircuit(
            id = "circ_core_aco",
            name = "Core de Aço",
            subtitle = "Estabilidade, abdômen definido e postura firme",
            goal = "Fortalecimento abdominal e lombar",
            level = DifficultyLevel.INTERMEDIARIO,
            isLowImpact = true,
            sets = 2,
            workSeconds = 40,
            restSeconds = 15,
            exerciseIds = listOf(
                "core_prancha",
                "core_crunch",
                "core_russian_twist",
                "core_elevacao_pernas",
                "core_prancha_lateral",
                "core_bicicleta",
                "mob_postura_crianca"
            )
        ),
        WorkoutCircuit(
            id = "circ_empurrar_puxar",
            name = "Empurrar e Puxar",
            subtitle = "Peito, costas, ombros e braços usando o peso do corpo",
            goal = "Força de membros superiores",
            level = DifficultyLevel.INTERMEDIARIO,
            isLowImpact = true,
            sets = 3,
            workSeconds = 40,
            restSeconds = 20,
            exerciseIds = listOf(
                "aq_circulos_braco",
                "emp_flexao_braco",
                "pux_remada_australiana",
                "emp_mergulho_cadeira",
                "pux_remada_toalha",
                "pux_superman"
            )
        ),
        WorkoutCircuit(
            id = "circ_desafio_avancado",
            name = "Desafio Avançado",
            subtitle = "Burpees, barra fixa e movimentos avançados em alta intensidade",
            goal = "Performance avançada e alta queima",
            level = DifficultyLevel.AVANCADO,
            isLowImpact = false,
            sets = 3,
            workSeconds = 45,
            restSeconds = 15,
            exerciseIds = listOf(
                "hiit_burpee_classico",
                "pux_barra_fixa",
                "hiit_agachamento_salto",
                "emp_flexao_diamante",
                "pernas_bulgaro",
                "emp_pike_pushup",
                "hiit_mountain_climber"
            )
        )
    )

    val byId: Map<String, WorkoutCircuit> = presetCircuits.associateBy { it.id }

    fun getById(id: String): WorkoutCircuit? = byId[id]
}
