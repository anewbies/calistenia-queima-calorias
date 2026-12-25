package br.com.calisteniaqueimacalorias.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import br.com.calisteniaqueimacalorias.data.health.HealthConnectAvailability
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.domain.model.ThemeMode
import br.com.calisteniaqueimacalorias.ui.components.HealthDisclaimerCard
import br.com.calisteniaqueimacalorias.ui.theme.RestGreen
import br.com.calisteniaqueimacalorias.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val hcStatus by viewModel.healthConnectStatus.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var weightInput by remember { mutableStateOf(settings.weightKg?.toString() ?: "") }
    var pendingWeightImport by remember { mutableStateOf(false) }

    // Atualiza o status do Health Connect sempre que a tela voltar ao foco
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshHealthConnectStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = viewModel.healthConnectManager.createPermissionsContract()
    ) { granted ->
        viewModel.onHealthConnectPermissionsResult(granted)
        if (pendingWeightImport) {
            pendingWeightImport = false
            if (granted.contains(HealthConnectManager.WEIGHT_READ_PERMISSION)) {
                viewModel.importWeightFromHealthConnect { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar("Permissão de leitura de peso não concedida.")
                }
            }
        } else if (granted.containsAll(HealthConnectManager.WRITE_PERMISSIONS)) {
            scope.launch {
                snackbarHostState.showSnackbar("Health Connect conectado! Treinos serão sincronizados.")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Permissões do Health Connect não foram concedidas.")
            }
        }
    }

    LaunchedEffect(settings.weightKg) {
        val currentFormatted = settings.weightKg?.let {
            if (it % 1.0 == 0.0) it.toInt().toString() else String.format("%.1f", it)
        } ?: ""
        weightInput = currentFormatted
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações e Perfil") },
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Integração com Health Connect / Google Fit
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Health Connect / Google Fit",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Sincronização local de treinos e calorias",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        when (hcStatus.availability) {
                            HealthConnectAvailability.AVAILABLE -> {
                                // Status de conexão
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (hcStatus.hasWritePermissions) {
                                        RestGreen.copy(alpha = 0.14f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = if (hcStatus.hasWritePermissions) {
                                                RestGreen
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (hcStatus.hasWritePermissions) {
                                                "Conectado ao Health Connect"
                                            } else {
                                                "Disponível no aparelho • Permissões pendentes"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (hcStatus.hasWritePermissions) {
                                                RestGreen
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Sincronizar treinos automaticamente",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Grava sessão de calistenia e kcal ao concluir no player",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.healthConnectSyncEnabled && hcStatus.hasWritePermissions,
                                        onCheckedChange = { wantEnable ->
                                            if (wantEnable) {
                                                if (hcStatus.hasWritePermissions) {
                                                    viewModel.updateHealthConnectSyncEnabled(true)
                                                } else {
                                                    pendingWeightImport = false
                                                    permissionsLauncher.launch(HealthConnectManager.ALL_PERMISSIONS)
                                                }
                                            } else {
                                                viewModel.updateHealthConnectSyncEnabled(false)
                                            }
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                if (!hcStatus.hasWritePermissions) {
                                    Button(
                                        onClick = {
                                            pendingWeightImport = false
                                            permissionsLauncher.launch(HealthConnectManager.ALL_PERMISSIONS)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Conectar ao Health Connect")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            if (hcStatus.hasWeightReadPermission) {
                                                viewModel.importWeightFromHealthConnect { msg ->
                                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                                }
                                            } else {
                                                pendingWeightImport = true
                                                permissionsLauncher.launch(
                                                    setOf(HealthConnectManager.WEIGHT_READ_PERMISSION)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Importar peso")
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    viewModel.healthConnectManager.buildOpenHealthConnectIntent()
                                                )
                                            }.onFailure {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Abra Configurações > Saúde > Health Connect no aparelho."
                                                    )
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Abrir")
                                    }
                                }
                            }

                            HealthConnectAvailability.NOT_INSTALLED -> {
                                Text(
                                    text = "O app Health Connect ainda não está instalado ou atualizado neste Android. Instale o Health Connect para sincronizar treinos com o Google Fit.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                viewModel.healthConnectManager.buildOpenHealthConnectIntent()
                                            )
                                        }.onFailure {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Procure por \"Conexão Saúde (Health Connect)\" na Play Store."
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Instalar / Atualizar Health Connect")
                                }
                            }

                            HealthConnectAvailability.NOT_SUPPORTED -> {
                                Text(
                                    text = "O Health Connect não é suportado nesta versão do Android (requer Android 9 ou superior). O app continua funcionando normalmente 100% offline.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Dica para Google Fit: ative \"Sincronizar o Fit com o Health Connect\" nas configurações do Google Fit para ver seus treinos de calistenia por lá automaticamente.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Peso corporal
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Scale,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Peso Corporal",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Usado no cálculo estimado: kcal = MET × peso (kg) × horas. Se não informado, o app usa a referência padrão de 80 kg.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { raw ->
                                weightInput = raw.filter { it.isDigit() || it == '.' || it == ',' }
                            },
                            label = { Text("Seu peso em kg (opcional)") },
                            placeholder = { Text("Ex.: 72.5 (padrão: 80 kg)") },
                            suffix = { Text("kg") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val parsed = weightInput.replace(',', '.').toDoubleOrNull()
                                    if (parsed != null && parsed in 25.0..300.0) {
                                        viewModel.updateWeightKg(parsed)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Peso salvo: ${String.format("%.1f", parsed)} kg")
                                        }
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Informe um peso válido entre 25 e 300 kg.")
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Salvar peso")
                            }
                            OutlinedButton(
                                onClick = {
                                    weightInput = ""
                                    viewModel.updateWeightKg(null)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Usando referência padrão de 80 kg")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Usar 80 kg")
                            }
                        }
                    }
                }
            }

            // Tema Claro / Escuro
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Aparência (Tema)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { viewModel.updateThemeMode(mode) },
                                    label = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.SYSTEM -> "Sistema"
                                                ThemeMode.LIGHT -> "Claro"
                                                ThemeMode.DARK -> "Escuro"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Feedback do Player (Som e Vibração)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Player Guiado",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Apito sonoro", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Avisa na contagem 3-2-1 e na troca de fase",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.soundEnabled,
                                onCheckedChange = { viewModel.updateSoundEnabled(it) }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Vibração", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Vibra ao iniciar exercício, descanso e conclusão",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.vibrationEnabled,
                                onCheckedChange = { viewModel.updateVibrationEnabled(it) }
                            )
                        }
                    }
                }
            }

            // Privacidade 100% offline
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "100% Offline e Privado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sem anúncios, sem login e sem acesso à internet. A sincronização com o Health Connect ocorre apenas localmente no aparelho e só quando você autorizar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                HealthDisclaimerCard()
            }
        }
    }
}
