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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.domain.CalorieCalculator
import br.com.calisteniaqueimacalorias.domain.model.CircuitExerciseItem
import br.com.calisteniaqueimacalorias.domain.model.DifficultyLevel
import br.com.calisteniaqueimacalorias.domain.model.Exercise
import br.com.calisteniaqueimacalorias.domain.model.ExerciseCategory
import br.com.calisteniaqueimacalorias.domain.model.WorkoutCircuit
import br.com.calisteniaqueimacalorias.ui.viewmodel.MainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomWorkoutScreen(
    viewModel: MainViewModel,
    onStartWorkout: (String) -> Unit,
    onCircuitDetail: (String) -> Unit
) {
    val customWorkouts by viewModel.customWorkouts.collectAsState()
    val settings by viewModel.settings.collectAsState()

    var showBuilder by remember { mutableStateOf(false) }
    var editingCircuit by remember { mutableStateOf<WorkoutCircuit?>(null) }
    var pendingDelete by remember { mutableStateOf<WorkoutCircuit?>(null) }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Excluir treino livre?") },
            text = { Text("Deseja excluir \"${pendingDelete?.name}\"? Esta ação não pode ser desfeita.") },
            confirmButton = {
                Button(onClick = {
                    pendingDelete?.let { viewModel.deleteCustomWorkout(it.id) }
                    pendingDelete = null
                }) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showBuilder) {
        CustomWorkoutBuilderDialog(
            allExercises = viewModel.allExercises,
            exercisesById = viewModel.exercisesById,
            weightKg = settings.weightKg,
            initialCircuit = editingCircuit,
            onDismiss = {
                showBuilder = false
                editingCircuit = null
            },
            onSave = { existingDbId, name, items ->
                viewModel.saveCustomWorkout(
                    existingId = existingDbId,
                    name = name,
                    items = items
                )
                showBuilder = false
                editingCircuit = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Treino Livre")
                        Text(
                            text = "Monte seus treinos e execute no player guiado",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingCircuit = null
                    showBuilder = true
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Criar novo treino livre")
            }
        }
    ) { padding ->
        if (customWorkouts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nenhum treino livre salvo ainda",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Escolha exercícios da biblioteca, defina séries e tempos de trabalho/descanso e execute no player guiado com som e vibração.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        editingCircuit = null
                        showBuilder = true
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Montar meu primeiro treino")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(customWorkouts, key = { it.id }) { workout ->
                    val kcal = CalorieCalculator.estimateCircuitKcal(
                        circuit = workout,
                        exerciseLookup = viewModel.exercisesById,
                        weightKg = settings.weightKg
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCircuitDetail(workout.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = workout.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${workout.uniqueExerciseCount()} exercícios • ${
                                            CalorieCalculator.formatDuration(workout.totalDurationSeconds())
                                        } • ~${kcal.roundToInt()} kcal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingCircuit = workout
                                        showBuilder = true
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar treino")
                                    }
                                    IconButton(onClick = { pendingDelete = workout }) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Excluir treino",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { onStartWorkout(workout.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Executar no Player Guiado")
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomWorkoutBuilderDialog(
    allExercises: List<Exercise>,
    exercisesById: Map<String, Exercise>,
    weightKg: Double?,
    initialCircuit: WorkoutCircuit?,
    onDismiss: () -> Unit,
    onSave: (existingDbId: Long?, name: String, items: List<CircuitExerciseItem>) -> Unit
) {
    val existingDbId = initialCircuit?.id
        ?.removePrefix(CalisteniaRepository.CUSTOM_PREFIX)
        ?.toLongOrNull()

    var workoutName by remember { mutableStateOf(initialCircuit?.name ?: "") }
    val selectedItems = remember {
        mutableStateListOf<CircuitExerciseItem>().apply {
            initialCircuit?.customItems?.let { addAll(it) }
        }
    }
    var showExercisePicker by remember { mutableStateOf(false) }

    val previewCircuit = remember(selectedItems.toList(), workoutName) {
        WorkoutCircuit(
            id = "preview",
            name = workoutName.ifBlank { "Treino Livre" },
            subtitle = "",
            goal = "",
            level = DifficultyLevel.INICIANTE,
            isLowImpact = false,
            sets = 1,
            workSeconds = 30,
            restSeconds = 15,
            exerciseIds = selectedItems.map { it.exerciseId },
            isCustom = true,
            customItems = selectedItems.toList()
        )
    }

    val estimatedKcal = CalorieCalculator.estimateCircuitKcal(previewCircuit, exercisesById, weightKg)
    val totalDuration = previewCircuit.totalDurationSeconds()

    if (showExercisePicker) {
        ExercisePickerDialog(
            allExercises = allExercises,
            onDismiss = { showExercisePicker = false },
            onSelectExercise = { ex ->
                selectedItems.add(
                    CircuitExerciseItem(
                        exerciseId = ex.id,
                        sets = 2,
                        workSeconds = 40,
                        restSeconds = 15
                    )
                )
                showExercisePicker = false
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (existingDbId != null) "Editar Treino Livre" else "Novo Treino Livre") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar")
                        }
                    },
                    actions = {
                        Button(
                            onClick = {
                                onSave(
                                    existingDbId,
                                    workoutName.ifBlank { "Meu Treino Livre" },
                                    selectedItems.toList()
                                )
                            },
                            enabled = selectedItems.isNotEmpty(),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Salvar")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = workoutName,
                        onValueChange = { workoutName = it },
                        label = { Text("Nome do treino") },
                        placeholder = { Text("Ex.: Queima Rápida de Manhã") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Duração: ${CalorieCalculator.formatDuration(totalDuration)}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Estimativa: ~${estimatedKcal.roundToInt()} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showExercisePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Adicionar exercício da biblioteca")
                    }
                }

                if (selectedItems.isEmpty()) {
                    item {
                        Text(
                            text = "Adicione pelo menos 1 exercício para montar e salvar seu treino.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    itemsIndexed(selectedItems) { index, item ->
                        val ex = exercisesById[item.exerciseId]
                        if (ex != null) {
                            CustomItemEditorCard(
                                index = index + 1,
                                exercise = ex,
                                item = item,
                                onUpdate = { updated -> selectedItems[index] = updated },
                                onRemove = { selectedItems.removeAt(index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomItemEditorCard(
    index: Int,
    exercise: Exercise,
    item: CircuitExerciseItem,
    onUpdate: (CircuitExerciseItem) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$index. ${exercise.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Remover exercício",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepperControl(
                    label = "Séries",
                    valueText = "${item.sets}x",
                    onDecrement = { onUpdate(item.copy(sets = (item.sets - 1).coerceAtLeast(1))) },
                    onIncrement = { onUpdate(item.copy(sets = (item.sets + 1).coerceAtMost(10))) }
                )
                StepperControl(
                    label = "Trabalho",
                    valueText = "${item.workSeconds}s",
                    onDecrement = { onUpdate(item.copy(workSeconds = (item.workSeconds - 5).coerceAtLeast(10))) },
                    onIncrement = { onUpdate(item.copy(workSeconds = (item.workSeconds + 5).coerceAtMost(180))) }
                )
                StepperControl(
                    label = "Descanso",
                    valueText = "${item.restSeconds}s",
                    onDecrement = { onUpdate(item.copy(restSeconds = (item.restSeconds - 5).coerceAtLeast(0))) },
                    onIncrement = { onUpdate(item.copy(restSeconds = (item.restSeconds + 5).coerceAtMost(120))) }
                )
            }
        }
    }
}

@Composable
private fun StepperControl(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Filled.Remove, contentDescription = "Diminuir $label", modifier = Modifier.size(18.dp))
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onIncrement, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Aumentar $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExercisePickerDialog(
    allExercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSelectExercise: (Exercise) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ExerciseCategory?>(null) }

    val filtered = remember(query, selectedCategory, allExercises) {
        val q = query.trim().lowercase()
        allExercises.filter { ex ->
            (q.isEmpty() || ex.name.lowercase().contains(q)) &&
                (selectedCategory == null || ex.category == selectedCategory)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Escolher Exercício") },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar exercício...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ExerciseCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectExercise(ex) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${ex.category.label} • ${ex.level.label} • ${ex.impact.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Selecionar",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
