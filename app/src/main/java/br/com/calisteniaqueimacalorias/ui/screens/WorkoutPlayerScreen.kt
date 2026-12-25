package br.com.calisteniaqueimacalorias.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.ui.components.ExerciseAnimationCard
import br.com.calisteniaqueimacalorias.ui.components.HealthDisclaimerCard
import br.com.calisteniaqueimacalorias.ui.theme.PrepareAmber
import br.com.calisteniaqueimacalorias.ui.theme.RestGreen
import br.com.calisteniaqueimacalorias.ui.theme.WorkRedOrange
import br.com.calisteniaqueimacalorias.ui.viewmodel.HealthSyncState
import br.com.calisteniaqueimacalorias.ui.viewmodel.PlayerPhase
import br.com.calisteniaqueimacalorias.ui.viewmodel.WorkoutPlayerUiState
import br.com.calisteniaqueimacalorias.ui.viewmodel.WorkoutPlayerViewModel
import kotlin.math.roundToInt

@Composable
fun WorkoutPlayerScreen(
    viewModel: WorkoutPlayerViewModel,
    onExit: () -> Unit,
    onGoToHistory: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showExitConfirm by remember { mutableStateOf(false) }

    // Mantém a tela acesa durante o treino guiado
    val view = LocalView.current
    DisposableEffect(view) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = prev
        }
    }

    val isActiveWorkout = state.phase == PlayerPhase.COUNTDOWN ||
        state.phase == PlayerPhase.WORK ||
        state.phase == PlayerPhase.REST

    BackHandler(enabled = isActiveWorkout) {
        showExitConfirm = true
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Encerrar treino?") },
            text = { Text("O treino atual ainda não terminou. Deseja sair do player guiado?") },
            confirmButton = {
                Button(onClick = {
                    showExitConfirm = false
                    onExit()
                }) {
                    Text("Sair do treino")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Continuar treinando")
                }
            }
        )
    }

    when (state.phase) {
        PlayerPhase.LOADING -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        PlayerPhase.ERROR -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Não foi possível carregar este treino.", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onExit) {
                    Text("Voltar")
                }
            }
        }
        PlayerPhase.COMPLETED -> {
            WorkoutSummaryScreen(
                state = state,
                onFinish = onExit,
                onViewHistory = onGoToHistory
            )
        }
        else -> {
            ActivePlayerContent(
                state = state,
                onRequestExit = { showExitConfirm = true },
                onTogglePause = { viewModel.togglePause() },
                onSkip = { viewModel.skipStep() },
                onPrevious = { viewModel.previousStep() }
            )
        }
    }
}

@Composable
private fun ActivePlayerContent(
    state: WorkoutPlayerUiState,
    onRequestExit: () -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    onPrevious: () -> Unit
) {
    val phaseColor = when (state.phase) {
        PlayerPhase.COUNTDOWN -> PrepareAmber
        PlayerPhase.WORK -> WorkRedOrange
        PlayerPhase.REST -> RestGreen
        else -> MaterialTheme.colorScheme.primary
    }

    val phaseTitle = when (state.phase) {
        PlayerPhase.COUNTDOWN -> "PREPARE-SE"
        PlayerPhase.WORK -> "EXERCÍCIO"
        PlayerPhase.REST -> "DESCANSO"
        else -> ""
    }

    val currentStep = state.steps.getOrNull(state.currentStepIndex)
    val overallProgress = if (state.steps.isNotEmpty()) {
        (state.currentStepIndex + if (state.phase == PlayerPhase.REST) 0.5f else 0f) / state.steps.size.toFloat()
    } else 0f

    val phaseProgress = if (state.phaseTotalSeconds > 0) {
        state.secondsRemaining.toFloat() / state.phaseTotalSeconds.toFloat()
    } else 0f

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(phaseColor)
                    .padding(top = 36.dp, bottom = 10.dp, start = 12.dp, end = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onRequestExit) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Encerrar treino",
                            tint = Color.White
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.circuitName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Etapa ${state.currentStepIndex + 1} de ${state.steps.size}" +
                                (currentStep?.let { " • Série ${it.setNumber}/${it.totalSets}" } ?: ""),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    // Kcal em tempo real
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "~${state.accumulatedKcal.roundToInt()} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { overallProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Faixa de Fase + Cronômetro GIGANTE (legível à distância)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = phaseColor.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = phaseColor
                    ) {
                        Text(
                            text = if (state.isPaused) "$phaseTitle • PAUSADO" else phaseTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (state.phase == PlayerPhase.COUNTDOWN) {
                            "${state.secondsRemaining}"
                        } else {
                            CalorieCalculator.formatTimerClock(state.secondsRemaining)
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 78.sp,
                            lineHeight = 82.sp
                        ),
                        fontWeight = FontWeight.Black,
                        color = phaseColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { phaseProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp),
                        color = phaseColor,
                        trackColor = phaseColor.copy(alpha = 0.22f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nome do exercício atual (ou próximo durante o descanso)
            val displayExercise = state.currentExercise
            if (displayExercise != null) {
                Text(
                    text = when (state.phase) {
                        PlayerPhase.REST -> "A seguir: ${displayExercise.name}"
                        PlayerPhase.COUNTDOWN -> "Primeiro: ${displayExercise.name}"
                        else -> displayExercise.name
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Demonstração animada em loop de 3s com botão de pausar
                ExerciseAnimationCard(
                    exercise = displayExercise,
                    height = 195.dp,
                    externalPaused = state.isPaused
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Dica rápida de execução (passo 1 + 2 resumidos)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Foco da técnica:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        displayExercise.techniqueSteps.forEachIndexed { i, stepText ->
                            Text(
                                text = "${i + 1}. $stepText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Próximo exercício sempre visível
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRÓXIMO EXERCÍCIO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = state.nextExercise?.name ?: "Última etapa! Reta final!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    state.nextSetInfo?.let { info ->
                        Text(
                            text = info,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Controles grandes do player: Voltar, Pausar/Retomar, Pular
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = onPrevious,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Voltar etapa",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Voltar", style = MaterialTheme.typography.labelMedium)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = onTogglePause,
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = phaseColor,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.size(76.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (state.isPaused) "Retomar treino" else "Pausar treino",
                            modifier = Modifier.size(42.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.isPaused) "Retomar" else "Pausar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledTonalIconButton(
                        onClick = onSkip,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Pular etapa",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Pular", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WorkoutSummaryScreen(
    state: WorkoutPlayerUiState,
    onFinish: () -> Unit,
    onViewHistory: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Treino concluído",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Treino Concluído!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.circuitName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Métricas finais: Tempo total, Kcal estimadas, Etapas concluídas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard(
                    icon = Icons.Filled.Schedule,
                    value = CalorieCalculator.formatDuration(state.elapsedActiveSeconds),
                    label = "Tempo total",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "~${state.accumulatedKcal.roundToInt()} kcal",
                    label = "Estimadas",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    icon = Icons.Filled.CheckCircle,
                    value = "${state.completedExerciseCount}",
                    label = "Etapas feitas",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (state.usedDefaultWeight) {
                    "Estimativa baseada na referência padrão de 80 kg (você pode informar seu peso em Configurações)."
                } else {
                    "Estimativa calculada para o seu peso informado (${String.format("%.1f", state.weightUsedKg)} kg)."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (state.healthSyncState != HealthSyncState.IDLE) {
                Spacer(modifier = Modifier.height(10.dp))
                val isSynced = state.healthSyncState == HealthSyncState.SYNCED
                val pillBg = if (isSynced) {
                    RestGreen.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
                val pillText = when (state.healthSyncState) {
                    HealthSyncState.SYNCING -> "Sincronizando com Health Connect..."
                    HealthSyncState.SYNCED -> "Sincronizado com Health Connect (Google Fit)"
                    HealthSyncState.FAILED -> "Salvo localmente • Verifique permissões no Health Connect"
                    HealthSyncState.IDLE -> ""
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isSynced) RestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = pillText,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSynced) RestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (state.completedExerciseNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Exercícios concluídos (${state.completedExerciseNames.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        state.completedExerciseNames.forEach { name ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = RestGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = name, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HealthDisclaimerCard(compact = true)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onViewHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Ver no Histórico", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Voltar para Início", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
