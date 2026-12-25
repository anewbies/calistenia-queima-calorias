package br.com.calisteniaqueimacalorias.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.domain.model.ImpactType
import br.com.calisteniaqueimacalorias.ui.components.DefaultWeightNoticeBanner
import br.com.calisteniaqueimacalorias.ui.components.HealthDisclaimerCard
import br.com.calisteniaqueimacalorias.ui.components.ImpactBadge
import br.com.calisteniaqueimacalorias.ui.components.LevelBadge
import br.com.calisteniaqueimacalorias.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CircuitDetailScreen(
    circuitId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onStartWorkout: (String) -> Unit,
    onExerciseClick: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val customWorkouts by viewModel.customWorkouts.collectAsState()
    val circuit = viewModel.presetCircuits.find { it.id == circuitId }
        ?: customWorkouts.find { it.id == circuitId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(circuit?.name ?: "Detalhes do Circuito") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (circuit != null) {
                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp
                ) {
                    Button(
                        onClick = { onStartWorkout(circuit.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "INICIAR TREINO GUIADO",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (circuit == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Circuito não encontrado.", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        val estimatedKcal = CalorieCalculator.estimateCircuitKcal(
            circuit = circuit,
            exerciseLookup = viewModel.exercisesById,
            weightKg = settings.weightKg
        )

        val exerciseEntries = if (circuit.customItems != null) {
            circuit.customItems.mapNotNull { item ->
                val ex = viewModel.exercisesById[item.exerciseId] ?: return@mapNotNull null
                Triple(ex, "${item.sets}x • ${item.workSeconds}s trabalho / ${item.restSeconds}s descanso", item.workSeconds)
            }
        } else {
            circuit.exerciseIds.mapNotNull { id ->
                val ex = viewModel.exercisesById[id] ?: return@mapNotNull null
                Triple(ex, "${circuit.sets} séries • ${circuit.workSeconds}s trabalho / ${circuit.restSeconds}s descanso", circuit.workSeconds)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = circuit.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LevelBadge(level = circuit.level)
                    ImpactBadge(
                        impact = if (circuit.isLowImpact) ImpactType.SEM_IMPACTO else ImpactType.COM_IMPACTO
                    )
                }
            }

            // Métricas principais
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        icon = Icons.Filled.Schedule,
                        label = "Duração",
                        value = CalorieCalculator.formatDuration(circuit.totalDurationSeconds()),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        icon = Icons.Filled.LocalFireDepartment,
                        label = "Estimativa",
                        value = "~${estimatedKcal.roundToInt()} kcal",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        icon = Icons.Filled.Repeat,
                        label = "Séries",
                        value = if (circuit.customItems != null) "${circuit.toExpandedSteps().size} etapas" else "${circuit.sets}x",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (settings.isUsingDefaultWeight) {
                item {
                    DefaultWeightNoticeBanner(
                        settings = settings,
                        onSetWeightClick = onOpenSettings
                    )
                }
            }

            item {
                Text(
                    text = "Exercícios do circuito (${exerciseEntries.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Toque em qualquer exercício para ver a demonstração animada e os 3 passos da técnica.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            itemsIndexed(exerciseEntries) { index, (exercise, timingLabel, _) ->
                val kcalMin = CalorieCalculator.kcalPerMinute(exercise.met, settings.weightKg)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onExerciseClick(exercise.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = timingLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${exercise.category.label} • ~${CalorieCalculator.formatKcalPerMin(kcalMin)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Ver detalhes",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                HealthDisclaimerCard(compact = true)
            }
        }
    }
}

@Composable
private fun MetricBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
