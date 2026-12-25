package br.com.calisteniaqueimacalorias.data.catalog

import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.ExerciseAnimationType
import br.com.calisteniaqueimacalorias.domain.model.ExerciseCategory
import br.com.calisteniaqueimacalorias.domain.model.ImpactType

/**
 * Biblioteca offline completa com 45 exercícios de calistenia cobrindo todas as 7 categorias.
 */
object ExerciseCatalog {

    val allExercises: List<Exercise> = listOf(
        // ==================== AQUECIMENTO (6) ====================
        Exercise(
            id = "aq_polichinelo_leve",
            name = "Polichinelo Leve (Sem Salto)",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Ombros", "Panturrilhas", "Core", "Cardiovascular"),
            met = 4.5,
            techniqueSteps = listOf(
                "Fique em pé com os pés juntos e os braços relaxados ao lado do corpo.",
                "Dê um passo lateral com a perna direita enquanto eleva os braços acima da cabeça.",
                "Volte ao centro e repita o movimento alternando para o lado esquerdo em ritmo contínuo."
            ),
            animationType = ExerciseAnimationType.JUMPING_JACK_LIGHT,
            startPoseLabel = "Pés unidos, braços abaixados",
            endPoseLabel = "Passo lateral, braços elevados"
        ),
        Exercise(
            id = "aq_corrida_lugar",
            name = "Corrida no Lugar",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Panturrilhas", "Quadríceps", "Cardiovascular"),
            met = 6.0,
            techniqueSteps = listOf(
                "Mantenha o tronco ereto, olhar à frente e cotovelos flexionados a 90 graus.",
                "Troque as passadas no mesmo lugar, aterrissando suavemente na ponta dos pés.",
                "Movimente os braços em ritmo coordenado com as pernas, respirando de forma constante."
            ),
            animationType = ExerciseAnimationType.RUN_IN_PLACE,
            startPoseLabel = "Apoio alternado suave",
            endPoseLabel = "Elevação ritmada dos joelhos"
        ),
        Exercise(
            id = "aq_circulos_braco",
            name = "Círculos de Braço",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Deltoides", "Manguito rotador", "Trapézio"),
            met = 3.0,
            techniqueSteps = listOf(
                "Em pé, afaste os pés na largura dos ombros e estenda os braços lateralmente na altura dos ombros.",
                "Faça círculos amplos e controlados para frente mantendo o abdômen contraído.",
                "Na metade do tempo, inverta o sentido dos círculos para trás sem encolher os ombros."
            ),
            animationType = ExerciseAnimationType.ARM_CIRCLES,
            startPoseLabel = "Braços estendidos na lateral",
            endPoseLabel = "Rotação ampla dos ombros"
        ),
        Exercise(
            id = "aq_agachamento_sem_peso",
            name = "Agachamento Sem Peso",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Glúteos", "Mobilidade de quadril"),
            met = 4.5,
            techniqueSteps = listOf(
                "Posicione os pés na largura dos ombros com as pontas levemente voltadas para fora.",
                "Empurre o quadril para trás e flexione os joelhos descendo de forma controlada.",
                "Suba empurrando o chão com os calcanhares e mantendo o peito aberto."
            ),
            animationType = ExerciseAnimationType.AIR_SQUAT,
            startPoseLabel = "Em pé, postura neutra",
            endPoseLabel = "Quadril para trás, joelhos alinhados"
        ),
        Exercise(
            id = "aq_marcha_joelho_alto",
            name = "Marcha com Joelho Alto",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Flexores de quadril", "Abdômen", "Quadríceps"),
            met = 4.2,
            techniqueSteps = listOf(
                "Fique ereto com o core ativado e braços dobrados ao lado do tronco.",
                "Eleve um joelho até a linha do quadril enquanto o braço oposto sobe à frente.",
                "Abaixe com controle sem saltar e alterne o lado mantendo boa postura."
            ),
            animationType = ExerciseAnimationType.HIGH_MARCH,
            startPoseLabel = "Tronco ereto, pés no chão",
            endPoseLabel = "Joelho elevado na altura do quadril"
        ),
        Exercise(
            id = "aq_rotacao_ombros_tronco",
            name = "Rotação de Tronco em Pé",
            category = ExerciseCategory.AQUECIMENTO,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Oblíquos", "Coluna torácica", "Ombros"),
            met = 3.2,
            techniqueSteps = listOf(
                "Afaste os pés além da largura dos ombros com joelhos levemente destravados.",
                "Gire o tronco suavemente para um lado, acompanhando com os braços soltos.",
                "Retorne pelo centro e gire para o outro lado sem forçar a lombar."
            ),
            animationType = ExerciseAnimationType.TRUNK_ROTATION_STAND,
            startPoseLabel = "Tronco voltado para frente",
            endPoseLabel = "Rotação controlada para os lados"
        ),

        // ==================== CARDIO HIIT (8) ====================
        Exercise(
            id = "hiit_burpee_classico",
            name = "Burpee Clássico",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Corpo todo", "Peitoral", "Quadríceps", "Core"),
            met = 10.0,
            techniqueSteps = listOf(
                "Agache, apoie as mãos no chão e leve os pés para trás entrando em prancha alta.",
                "Desça o peito próximo ao solo em flexão e retorne trazendo os pés perto das mãos.",
                "Salte verticalmente com os braços acima da cabeça e amorteça a queda já agachando."
            ),
            animationType = ExerciseAnimationType.BURPEE,
            startPoseLabel = "Prancha/Flexão no solo",
            endPoseLabel = "Salto explosivo com braços ao alto"
        ),
        Exercise(
            id = "hiit_burpee_sem_salto",
            name = "Burpee Sem Salto",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Corpo todo", "Glúteos", "Ombros", "Core"),
            met = 7.5,
            techniqueSteps = listOf(
                "Agache e apoie as mãos no chão, levando um pé de cada vez para trás até a prancha.",
                "Traga um pé de cada vez de volta para perto das mãos mantendo o abdômen firme.",
                "Levante-se estendendo o corpo e elevando os braços acima da cabeça sem saltar."
            ),
            animationType = ExerciseAnimationType.BURPEE_NO_JUMP,
            startPoseLabel = "Prancha alta controlada",
            endPoseLabel = "Em pé com braços estendidos"
        ),
        Exercise(
            id = "hiit_mountain_climber",
            name = "Mountain Climber (Alpinista)",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Core", "Ombros", "Flexores de quadril", "Cardiovascular"),
            met = 8.5,
            techniqueSteps = listOf(
                "Entre em prancha alta com as mãos alinhadas abaixo dos ombros e corpo reto.",
                "Puxe um joelho em direção ao peito mantendo o quadril baixo e estável.",
                "Alterne as pernas rapidamente em ritmo de corrida no solo sem levantar o quadril."
            ),
            animationType = ExerciseAnimationType.MOUNTAIN_CLIMBER,
            startPoseLabel = "Prancha alta com pernas estendidas",
            endPoseLabel = "Joelho alternado em direção ao peito"
        ),
        Exercise(
            id = "hiit_jumping_jack",
            name = "Jumping Jack (Polichinelo)",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Panturrilhas", "Ombros", "Abdutores", "Cardiovascular"),
            met = 8.0,
            techniqueSteps = listOf(
                "Comece em pé com os pés juntos e os braços estendidos junto às coxas.",
                "Salte afastando as pernas lateralmente enquanto bate as mãos acima da cabeça.",
                "Salte retornando à posição inicial e mantenha o ritmo constante e leve nos pés."
            ),
            animationType = ExerciseAnimationType.JUMPING_JACK,
            startPoseLabel = "Pés unidos, braços ao lado",
            endPoseLabel = "Salto aberto, mãos acima da cabeça"
        ),
        Exercise(
            id = "hiit_high_knees",
            name = "High Knees (Joelho Alto)",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Panturrilhas", "Core", "Cardiovascular"),
            met = 9.0,
            techniqueSteps = listOf(
                "Fique em pé com o tronco firme e levemente inclinado para a frente.",
                "Corra no lugar elevando os joelhos o mais alto possível até a linha da cintura.",
                "Use os braços vigorosamente e aterrisse sempre na parte anterior dos pés."
            ),
            animationType = ExerciseAnimationType.HIGH_KNEES,
            startPoseLabel = "Apoio rápido na ponta do pé",
            endPoseLabel = "Joelho elevado na altura da cintura"
        ),
        Exercise(
            id = "hiit_skater",
            name = "Skater (Salto Lateral)",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Glúteo médio", "Quadríceps", "Panturrilhas", "Core"),
            met = 8.2,
            techniqueSteps = listOf(
                "Inicie com joelhos semiflexionados e peso apoiado sobre a perna direita.",
                "Impulsione-se lateralmente para a esquerda, aterrissando com equilíbrio em um pé só.",
                "Cruze a perna de trás levemente sem tocar o chão e salte de volta para o outro lado."
            ),
            animationType = ExerciseAnimationType.SKATER,
            startPoseLabel = "Apoio lateral à esquerda",
            endPoseLabel = "Salto e equilíbrio lateral à direita"
        ),
        Exercise(
            id = "hiit_agachamento_salto",
            name = "Agachamento com Salto",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Glúteos", "Panturrilhas", "Cardiovascular"),
            met = 9.5,
            techniqueSteps = listOf(
                "Agache empurrando o quadril para trás até as coxas ficarem próximas à paralela.",
                "Exploda para cima em um salto vertical estendendo tornozelos, joelhos e quadris.",
                "Aterrisse suavemente na ponta dos pés já absorvendo o impacto no próximo agachamento."
            ),
            animationType = ExerciseAnimationType.JUMP_SQUAT,
            startPoseLabel = "Agachamento profundo",
            endPoseLabel = "Salto vertical explosivo"
        ),
        Exercise(
            id = "hiit_sprawl",
            name = "Sprawl (Meio Burpee)",
            category = ExerciseCategory.CARDIO_HIIT,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.COM_IMPACTO,
            musclesWorked = listOf("Core", "Quadríceps", "Ombros", "Glúteos"),
            met = 8.5,
            techniqueSteps = listOf(
                "Agache rapidamente e coloque as mãos firmes no chão à frente dos pés.",
                "Jogue as duas pernas para trás entrando em prancha alta com o abdômen travado.",
                "Puxe os pés de volta para fora das mãos e fique em pé em posição atlética."
            ),
            animationType = ExerciseAnimationType.SPRAWL,
            startPoseLabel = "Posição atlética em pé",
            endPoseLabel = "Extensão rápida em prancha alta"
        ),

        // ==================== PERNAS E GLÚTEOS (7) ====================
        Exercise(
            id = "pernas_agachamento",
            name = "Agachamento Livre",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Glúteos", "Posterior de coxa", "Core"),
            met = 5.5,
            techniqueSteps = listOf(
                "Pés afastados na largura dos ombros, coluna neutra e braços estendidos à frente.",
                "Desça dobrando quadris e joelhos até as coxas chegarem paralelas ao chão.",
                "Suba pressionando todo o pé no solo e contraindo os glúteos no topo."
            ),
            animationType = ExerciseAnimationType.AIR_SQUAT,
            startPoseLabel = "Em pé, coluna alinhada",
            endPoseLabel = "Coxas paralelas ao chão"
        ),
        Exercise(
            id = "pernas_afundo",
            name = "Afundo Alternado",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Glúteos", "Posterior de coxa"),
            met = 5.5,
            techniqueSteps = listOf(
                "Dê um passo largo à frente mantendo o tronco ereto e o abdômen contraído.",
                "Flexione ambos os joelhos até perto de 90 graus, sem encostar o joelho de trás no chão.",
                "Empurre com o calcanhar da frente para retornar e alterne a perna."
            ),
            animationType = ExerciseAnimationType.LUNGE,
            startPoseLabel = "Em pé com tronco reto",
            endPoseLabel = "Passo à frente com joelhos a 90°"
        ),
        Exercise(
            id = "pernas_ponte_gluteo",
            name = "Ponte de Glúteo",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Glúteo máximo", "Posterior de coxa", "Lombar"),
            met = 4.0,
            techniqueSteps = listOf(
                "Deite de costas com os joelhos dobrados, pés apoiados no chão perto dos glúteos.",
                "Empurre o chão pelos calcanhares e eleve o quadril até alinhar ombros, quadril e joelhos.",
                "Contraia os glúteos por 1 segundo no topo e desça devagar sem perder o controle."
            ),
            animationType = ExerciseAnimationType.GLUTE_BRIDGE,
            startPoseLabel = "Costas e quadril apoiados no chão",
            endPoseLabel = "Quadril elevado formando linha reta"
        ),
        Exercise(
            id = "pernas_panturrilha",
            name = "Elevação de Panturrilha",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Panturrilhas (gastrocnêmio e sóleo)"),
            met = 3.8,
            techniqueSteps = listOf(
                "Fique em pé com os pés na largura do quadril (pode apoiar levemente a mão numa parede).",
                "Suba na ponta dos pés o mais alto possível contraindo bem as panturrilhas.",
                "Desça lentamente até os calcanhares quase tocarem o chão e repita."
            ),
            animationType = ExerciseAnimationType.CALF_RAISE,
            startPoseLabel = "Pés totalmente apoiados",
            endPoseLabel = "Calcanhares elevados ao máximo"
        ),
        Exercise(
            id = "pernas_agachamento_sumo",
            name = "Agachamento Sumô",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Adutores (interno de coxa)", "Glúteos", "Quadríceps"),
            met = 5.8,
            techniqueSteps = listOf(
                "Afaste bem os pés além da largura dos ombros com as pontas viradas para fora a 45°.",
                "Desça o quadril na vertical mantendo os joelhos alinhados na direção dos pés.",
                "Retorne subindo com força pelos calcanhares e mantendo o peito aberto."
            ),
            animationType = ExerciseAnimationType.SUMO_SQUAT,
            startPoseLabel = "Base aberta com pés a 45°",
            endPoseLabel = "Agachamento profundo de base larga"
        ),
        Exercise(
            id = "pernas_bulgaro",
            name = "Agachamento Búlgaro",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Quadríceps", "Glúteos", "Estabilizadores do quadril"),
            met = 6.8,
            techniqueSteps = listOf(
                "Apoie o peito de um pé atrás em uma cadeira ou sofá e mantenha a outra perna à frente.",
                "Desça o quadril verticalmente dobrando o joelho da frente até cerca de 90 graus.",
                "Suba empurrando o chão pelo pé da frente e troque a perna na metade do tempo."
            ),
            animationType = ExerciseAnimationType.BULGARIAN_SPLIT_SQUAT,
            startPoseLabel = "Pé traseiro elevado no apoio",
            endPoseLabel = "Descida unilateral controlada"
        ),
        Exercise(
            id = "pernas_avanco_reverso",
            name = "Avanço Reverso",
            category = ExerciseCategory.PERNAS_GLUTEOS,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Glúteos", "Quadríceps", "Posterior de coxa"),
            met = 5.6,
            techniqueSteps = listOf(
                "Fique em pé com postura firme e dê um passo controlado para trás com uma perna.",
                "Flexione os joelhos descendo o joelho de trás próximo ao solo mantendo o tronco reto.",
                "Empurre com a perna da frente para voltar à posição inicial e alterne os lados."
            ),
            animationType = ExerciseAnimationType.REVERSE_LUNGE,
            startPoseLabel = "Em pé com pés paralelos",
            endPoseLabel = "Passo para trás em afundo"
        ),

        // ==================== EMPURRAR (7) ====================
        Exercise(
            id = "emp_flexao_braco",
            name = "Flexão de Braço Tradicional",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Peitoral", "Tríceps", "Deltoide anterior", "Core"),
            met = 6.5,
            techniqueSteps = listOf(
                "Apoie as mãos um pouco além da largura dos ombros e mantenha o corpo em linha reta.",
                "Desça o peito em direção ao chão com os cotovelos a cerca de 45 graus do tronco.",
                "Empurre o chão com força até estender os braços sem deixar o quadril cair."
            ),
            animationType = ExerciseAnimationType.PUSH_UP,
            startPoseLabel = "Prancha alta, braços estendidos",
            endPoseLabel = "Peito próximo ao solo, cotovelos a 45°"
        ),
        Exercise(
            id = "emp_flexao_inclinada",
            name = "Flexão Inclinada",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Peitoral inferior", "Tríceps", "Ombros", "Core"),
            met = 4.8,
            techniqueSteps = listOf(
                "Apoie as mãos em uma superfície firme e elevada (cadeira, banco ou sofá) e alinhe o corpo.",
                "Dobre os cotovelos aproximando o peito da borda do apoio com o abdômen contraído.",
                "Empurre para voltar à extensão total dos braços mantendo o quadril alinhado."
            ),
            animationType = ExerciseAnimationType.INCLINE_PUSH_UP,
            startPoseLabel = "Mãos no apoio elevado, braços retos",
            endPoseLabel = "Peito próximo ao apoio elevado"
        ),
        Exercise(
            id = "emp_flexao_joelhos",
            name = "Flexão com Joelhos Apoiados",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Peitoral", "Tríceps", "Ombros"),
            met = 4.5,
            techniqueSteps = listOf(
                "Apoie os joelhos no chão e as mãos pouco além da linha dos ombros, formando linha reta dos joelhos à cabeça.",
                "Desça o tórax controladamente em direção ao chão mantendo os cotovelos semi-fechados.",
                "Empurre o solo até estender os braços sem curvar a lombar."
            ),
            animationType = ExerciseAnimationType.KNEE_PUSH_UP,
            startPoseLabel = "Joelhos apoiados, braços estendidos",
            endPoseLabel = "Peito próximo ao chão com tronco alinhado"
        ),
        Exercise(
            id = "emp_flexao_diamante",
            name = "Flexão Diamante",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Tríceps", "Peitoral interno", "Ombros", "Core"),
            met = 7.2,
            techniqueSteps = listOf(
                "Em posição de flexão, aproxime polegares e indicadores sob o peito formando um losango.",
                "Desça o peito em direção às mãos mantendo os cotovelos próximos ao tronco.",
                "Empurre o solo estendendo os tríceps com o abdômen bem firme."
            ),
            animationType = ExerciseAnimationType.DIAMOND_PUSH_UP,
            startPoseLabel = "Mãos juntas em diamante, braços retos",
            endPoseLabel = "Peito próximo às mãos"
        ),
        Exercise(
            id = "emp_mergulho_cadeira",
            name = "Mergulho na Cadeira (Tríceps)",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Tríceps", "Deltoide anterior", "Peitoral"),
            met = 5.5,
            techniqueSteps = listOf(
                "Apoie as mãos na borda de uma cadeira firme com os dedos para frente e quadris fora do assento.",
                "Flexione os cotovelos para trás descendo o quadril rente à cadeira até cerca de 90°.",
                "Empurre a borda para cima estendendo os cotovelos sem encolher os ombros."
            ),
            animationType = ExerciseAnimationType.CHAIR_DIP,
            startPoseLabel = "Braços estendidos apoiados no banco",
            endPoseLabel = "Cotovelos flexionados a 90°"
        ),
        Exercise(
            id = "emp_pike_pushup",
            name = "Pike Push-Up (Flexão em V)",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Ombros (deltoides)", "Tríceps", "Trapézio superior"),
            met = 7.0,
            techniqueSteps = listOf(
                "Apoie mãos e pés no chão elevando bem o quadril até formar um V invertido.",
                "Flexione os cotovelos levando o topo da cabeça na direção do chão à frente das mãos.",
                "Empurre o solo voltando à posição em V mantendo o quadril alto."
            ),
            animationType = ExerciseAnimationType.PIKE_PUSH_UP,
            startPoseLabel = "Corpo em V invertido",
            endPoseLabel = "Cabeça próxima ao chão à frente das mãos"
        ),
        Exercise(
            id = "emp_flexao_arqueiro",
            name = "Flexão Arqueiro",
            category = ExerciseCategory.EMPURRAR,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Peitoral unilateral", "Tríceps", "Ombros", "Core"),
            met = 7.5,
            techniqueSteps = listOf(
                "Posicione as mãos bem afastadas lateralmente em prancha alta.",
                "Desça o peito em direção a uma mão enquanto o braço oposto permanece estendido.",
                "Empurre de volta ao centro e alterne o lado mantendo o quadril nivelado."
            ),
            animationType = ExerciseAnimationType.ARCHER_PUSH_UP,
            startPoseLabel = "Base ampla em prancha alta",
            endPoseLabel = "Descida lateral com um braço estendido"
        ),

        // ==================== PUXAR (5) ====================
        Exercise(
            id = "pux_barra_fixa",
            name = "Barra Fixa Pronada",
            category = ExerciseCategory.PUXAR,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Grande dorsal", "Bíceps", "Antebraços", "Core"),
            met = 8.0,
            techniqueSteps = listOf(
                "Segure a barra com as palmas voltadas para frente, mãos um pouco além dos ombros.",
                "Puxe o peito em direção à barra levando os cotovelos para baixo até o queixo passar.",
                "Desça controladamente até estender quase totalmente os braços sem balançar o corpo."
            ),
            animationType = ExerciseAnimationType.PULL_UP,
            startPoseLabel = "Suspenso com braços estendidos",
            endPoseLabel = "Queixo acima da barra"
        ),
        Exercise(
            id = "pux_barra_supinada",
            name = "Barra Fixa Supinada (Chin-Up)",
            category = ExerciseCategory.PUXAR,
            level = DifficultyLevel.AVANCADO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Bíceps", "Grande dorsal", "Antebraços", "Core"),
            met = 7.8,
            techniqueSteps = listOf(
                "Segure a barra com as palmas voltadas para você na largura dos ombros.",
                "Ative as escápulas e puxe o corpo para cima até o queixo ultrapassar a barra.",
                "Retorne devagar à posição inicial mantendo o tronco firme."
            ),
            animationType = ExerciseAnimationType.CHIN_UP,
            startPoseLabel = "Pegada supinada, braços estendidos",
            endPoseLabel = "Peito próximo à barra"
        ),
        Exercise(
            id = "pux_remada_australiana",
            name = "Remada Australiana",
            category = ExerciseCategory.PUXAR,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Costas médias", "Romboides", "Bíceps", "Core"),
            met = 6.2,
            techniqueSteps = listOf(
                "Segure uma barra baixa ou mesa firme por baixo, corpo reto e calcanhares no chão.",
                "Puxe o peito até a barra aproximando as escápulas e mantendo o corpo alinhado.",
                "Desça devagar estendendo os braços sem deixar o quadril cair."
            ),
            animationType = ExerciseAnimationType.AUSTRALIAN_ROW,
            startPoseLabel = "Corpo inclinado, braços estendidos",
            endPoseLabel = "Peito puxado até a barra baixa"
        ),
        Exercise(
            id = "pux_superman",
            name = "Superman (Extensão Dorsal)",
            category = ExerciseCategory.PUXAR,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Paravertebrais", "Lombar", "Glúteos", "Costas superiores"),
            met = 4.0,
            techniqueSteps = listOf(
                "Deite de barriga para baixo com os braços estendidos à frente e pernas retas.",
                "Eleve simultaneamente braços, peito e pernas do chão contraindo costas e glúteos.",
                "Segure 1 segundo no alto com pescoço neutro e desça devagar."
            ),
            animationType = ExerciseAnimationType.SUPERMAN,
            startPoseLabel = "Deitado de bruços no chão",
            endPoseLabel = "Braços e pernas elevados simultaneamente"
        ),
        Exercise(
            id = "pux_remada_toalha",
            name = "Remada com Toalha na Porta",
            category = ExerciseCategory.PUXAR,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Grande dorsal", "Bíceps", "Trapézio médio", "Pegada"),
            met = 5.2,
            techniqueSteps = listOf(
                "Envolva uma toalha resistente na maçaneta firme de uma porta fechada (ou pilar) e segure as pontas.",
                "Incline o corpo para trás com pés próximos à base e braços estendidos.",
                "Puxe o tronco à frente levando os cotovelos junto ao corpo e retorne devagar."
            ),
            animationType = ExerciseAnimationType.TOWEL_DOOR_ROW,
            startPoseLabel = "Tronco inclinado para trás, braços retos",
            endPoseLabel = "Tronco puxado à frente, cotovelos recuados"
        ),

        // ==================== CORE (7) ====================
        Exercise(
            id = "core_prancha",
            name = "Prancha Isométrica",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Reto abdominal", "Transverso", "Lombar", "Ombros"),
            met = 4.5,
            techniqueSteps = listOf(
                "Apoie os antebraços no solo com cotovelos abaixo dos ombros e pontas dos pés no chão.",
                "Contraia abdômen e glúteos formando uma linha reta da cabeça aos calcanhares.",
                "Respire continuamente sem deixar a lombar afundar nem o quadril subir demais."
            ),
            animationType = ExerciseAnimationType.PLANK,
            startPoseLabel = "Prancha nos antebraços alinhada",
            endPoseLabel = "Sustentação ativa com respiração firme"
        ),
        Exercise(
            id = "core_prancha_lateral",
            name = "Prancha Lateral",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Oblíquos", "Transverso abdominal", "Glúteo médio"),
            met = 4.8,
            techniqueSteps = listOf(
                "Deite de lado apoiando o antebraço diretamente abaixo do ombro e empilhe os pés.",
                "Eleve o quadril do chão formando uma linha diagonal reta da cabeça aos pés.",
                "Mantenha o core firme e troque de lado na metade do tempo."
            ),
            animationType = ExerciseAnimationType.SIDE_PLANK,
            startPoseLabel = "Apoio lateral com quadril próximo ao solo",
            endPoseLabel = "Quadril elevado em linha reta lateral"
        ),
        Exercise(
            id = "core_crunch",
            name = "Abdominal Crunch",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Reto abdominal"),
            met = 4.5,
            techniqueSteps = listOf(
                "Deite de costas, joelhos flexionados, pés no chão e mãos leves atrás das orelhas.",
                "Expire e enrole o tronco tirando apenas os ombros e escápulas do chão.",
                "Desça lentamente sem puxar o pescoço com as mãos."
            ),
            animationType = ExerciseAnimationType.CRUNCH,
            startPoseLabel = "Costas apoiadas, joelhos dobrados",
            endPoseLabel = "Escápulas elevadas contraindo o abdômen"
        ),
        Exercise(
            id = "core_elevacao_pernas",
            name = "Elevação de Pernas",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Abdômen inferior", "Flexores de quadril"),
            met = 5.5,
            techniqueSteps = listOf(
                "Deite de costas com pernas estendidas e mãos ao lado ou sob o quadril para apoio.",
                "Eleve as duas pernas juntas até 90 graus mantendo a lombar pressionada no solo.",
                "Desça lentamente até perto do chão sem encostar os calcanhares e repita."
            ),
            animationType = ExerciseAnimationType.LEG_RAISE,
            startPoseLabel = "Pernas estendidas próximas ao solo",
            endPoseLabel = "Pernas elevadas a 90°"
        ),
        Exercise(
            id = "core_russian_twist",
            name = "Russian Twist (Rotação Russa)",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Oblíquos", "Reto abdominal", "Flexores de quadril"),
            met = 5.8,
            techniqueSteps = listOf(
                "Sente-se no chão, incline o tronco levemente para trás com coluna reta e pés apoiados ou elevados.",
                "Una as mãos à frente do peito e gire o tronco levando-as para o lado direito.",
                "Passe pelo centro com controle e gire para o lado esquerdo mantendo o abdômen contraído."
            ),
            animationType = ExerciseAnimationType.RUSSIAN_TWIST,
            startPoseLabel = "Rotação controlada para a esquerda",
            endPoseLabel = "Rotação controlada para a direita"
        ),
        Exercise(
            id = "core_dead_bug",
            name = "Dead Bug (Inseto Morto)",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Core profundo", "Transverso abdominal", "Estabilidade lombar"),
            met = 4.2,
            techniqueSteps = listOf(
                "Deite de costas com braços apontados ao teto e joelhos dobrados a 90 graus no ar.",
                "Estenda simultaneamente o braço direito para trás e a perna esquerda à frente sem arquear a lombar.",
                "Volte à posição inicial e repita alternando braço esquerdo e perna direita."
            ),
            animationType = ExerciseAnimationType.DEAD_BUG,
            startPoseLabel = "Braços ao alto, joelhos a 90°",
            endPoseLabel = "Braço e perna opostos estendidos"
        ),
        Exercise(
            id = "core_bicicleta",
            name = "Abdominal Bicicleta",
            category = ExerciseCategory.CORE,
            level = DifficultyLevel.INTERMEDIARIO,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Oblíquos", "Reto abdominal", "Flexores de quadril"),
            met = 6.2,
            techniqueSteps = listOf(
                "Deite de costas com mãos leves atrás da cabeça e pernas elevadas do chão.",
                "Aproxime o cotovelo direito do joelho esquerdo enquanto estende a perna direita.",
                "Alterne os lados em movimento contínuo e controlado sem puxar o pescoço."
            ),
            animationType = ExerciseAnimationType.BICYCLE_CRUNCH,
            startPoseLabel = "Cotovelo direito ao joelho esquerdo",
            endPoseLabel = "Cotovelo esquerdo ao joelho direito"
        ),

        // ==================== MOBILIDADE E ALONGAMENTO (5) ====================
        Exercise(
            id = "mob_gato_vaca",
            name = "Gato-Vaca (Cat-Cow)",
            category = ExerciseCategory.MOBILIDADE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Coluna vertebral", "Lombar", "Pescoço", "Core"),
            met = 2.8,
            techniqueSteps = listOf(
                "Fique em quatro apoios com mãos abaixo dos ombros e joelhos abaixo do quadril.",
                "Expire arredondando as costas para o teto e levando o queixo ao peito (Gato).",
                "Inspire abrindo o peito, baixando o abdômen e olhando suavemente à frente (Vaca)."
            ),
            animationType = ExerciseAnimationType.CAT_COW,
            startPoseLabel = "Coluna arqueada para cima (Gato)",
            endPoseLabel = "Peito aberto, coluna estendida (Vaca)"
        ),
        Exercise(
            id = "mob_posterior_coxa",
            name = "Alongamento de Posterior de Coxa",
            category = ExerciseCategory.MOBILIDADE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Isquiotibiais", "Panturrilhas", "Lombar"),
            met = 2.5,
            techniqueSteps = listOf(
                "Sente-se no chão com uma perna estendida à frente e a outra flexionada com o pé na coxa.",
                "Mantenha a coluna alongada e incline o tronco à frente na direção do pé estendido.",
                "Respire fundo sem dar trancos e troque de perna na metade do tempo."
            ),
            animationType = ExerciseAnimationType.HAMSTRING_STRETCH,
            startPoseLabel = "Sentado com coluna ereta",
            endPoseLabel = "Inclinação suave em direção ao pé"
        ),
        Exercise(
            id = "mob_abertura_quadril",
            name = "Abertura de Quadril (Afundo Baixo)",
            category = ExerciseCategory.MOBILIDADE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Flexores de quadril", "Virilha", "Glúteos"),
            met = 2.8,
            techniqueSteps = listOf(
                "Ajoelhe-se com um pé à frente em 90 graus e o joelho de trás apoiado no solo.",
                "Avance suavemente o quadril para a frente mantendo o tronco ereto e relaxado.",
                "Sinta o alongamento na frente do quadril de trás e troque o lado na metade do tempo."
            ),
            animationType = ExerciseAnimationType.HIP_OPENER,
            startPoseLabel = "Ajoelhado em 90°",
            endPoseLabel = "Quadril projetado suavemente à frente"
        ),
        Exercise(
            id = "mob_rotacao_tronco",
            name = "Rotação de Tronco Deitado",
            category = ExerciseCategory.MOBILIDADE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Coluna torácica", "Lombar", "Glúteos", "Peitoral"),
            met = 2.5,
            techniqueSteps = listOf(
                "Deite de costas com os braços abertos em cruz e os joelhos flexionados.",
                "Deixe os joelhos caírem suavemente para um lado enquanto mantém os ombros no chão.",
                "Respire profundamente por alguns segundos e leve os joelhos para o outro lado."
            ),
            animationType = ExerciseAnimationType.LYING_TORSO_TWIST,
            startPoseLabel = "Joelhos ao centro, ombros no chão",
            endPoseLabel = "Joelhos girados suavemente para o lado"
        ),
        Exercise(
            id = "mob_postura_crianca",
            name = "Postura da Criança (Relaxamento)",
            category = ExerciseCategory.MOBILIDADE,
            level = DifficultyLevel.INICIANTE,
            impact = ImpactType.SEM_IMPACTO,
            musclesWorked = listOf("Lombar", "Ombros", "Quadris", "Costas"),
            met = 2.3,
            techniqueSteps = listOf(
                "Ajoelhe-se no chão e sente o quadril para trás sobre os calcanhares.",
                "Estenda os braços à frente no chão e relaxe a testa em direção ao solo.",
                "Respire lentamente pelo nariz expandindo as costas a cada inspiração."
            ),
            animationType = ExerciseAnimationType.CHILDS_POSE,
            startPoseLabel = "Ajoelhado iniciando descida",
            endPoseLabel = "Tronco alongado e relaxado à frente"
        )
    )

    val byId: Map<String, Exercise> = allExercises.associateBy { it.id }

    fun getById(id: String): Exercise? = byId[id]
}
