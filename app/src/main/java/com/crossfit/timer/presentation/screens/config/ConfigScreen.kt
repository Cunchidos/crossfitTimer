package com.crossfit.timer.presentation.screens.config

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crossfit.timer.data.local.CustomPreset
import com.crossfit.timer.data.model.CustomInterval
import com.crossfit.timer.data.model.IntervalType
import com.crossfit.timer.data.model.TimerConfig
import com.crossfit.timer.data.model.TimerMode
import com.crossfit.timer.presentation.SharedConfigViewModel
import com.crossfit.timer.presentation.screens.settings.SettingsViewModel
import com.crossfit.timer.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    mode: String,
    onBack: () -> Unit,
    onStartTimer: () -> Unit,
    sharedViewModel: SharedConfigViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val timerMode = try {
        TimerMode.valueOf(mode)
    } catch (e: Exception) {
        TimerMode.FOR_TIME
    }

    val soundEnabled by settingsViewModel.soundEnabled.collectAsState()
    val vibrationEnabled by settingsViewModel.vibrationEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurar ${getModeDisplayName(timerMode)}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (timerMode) {
                TimerMode.AMRAP -> AmrapConfig(
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    onStartTimer = { config ->
                        sharedViewModel.setConfig(config)
                        onStartTimer()
                    }
                )
                TimerMode.EMOM -> EmomConfig(
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    onStartTimer = { config ->
                        sharedViewModel.setConfig(config)
                        onStartTimer()
                    }
                )
                TimerMode.FOR_TIME -> ForTimeConfig(
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    onStartTimer = { config ->
                        sharedViewModel.setConfig(config)
                        onStartTimer()
                    }
                )
                TimerMode.CUSTOM -> CustomConfig(
                    soundEnabled = soundEnabled,
                    vibrationEnabled = vibrationEnabled,
                    settingsViewModel = settingsViewModel,
                    onStartTimer = { config ->
                        sharedViewModel.setConfig(config)
                        onStartTimer()
                    }
                )
                TimerMode.COUNTER -> {}
                else -> {}
            }
        }
    }
}

@Composable
fun AmrapConfig(soundEnabled: Boolean, vibrationEnabled: Boolean, onStartTimer: (TimerConfig) -> Unit) {
    var durationMinutes by remember { mutableStateOf(Constants.DEFAULT_AMRAP_MINUTES.toString()) }
    var countdownMode by remember { mutableStateOf(true) }

    ConfigSection(title = "Duración") {
        OutlinedTextField(
            value = durationMinutes,
            onValueChange = { durationMinutes = it.filter { char -> char.isDigit() } },
            label = { Text("Minutos") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

    ConfigSection(title = "Visualización") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cuenta regresiva")
            Switch(
                checked = countdownMode,
                onCheckedChange = { countdownMode = it }
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = {
            val minutes = durationMinutes.toIntOrNull() ?: Constants.DEFAULT_AMRAP_MINUTES
            val config = TimerConfig(
                mode = TimerMode.AMRAP,
                amrapDurationSeconds = minutes * 60,
                countdownMode = countdownMode,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )
            onStartTimer(config)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("INICIAR AMRAP")
    }
}

@Composable
fun EmomConfig(soundEnabled: Boolean, vibrationEnabled: Boolean, onStartTimer: (TimerConfig) -> Unit) {
    var totalRounds by remember { mutableStateOf(Constants.DEFAULT_EMOM_ROUNDS.toString()) }
    var countdownMode by remember { mutableStateOf(true) }

    ConfigSection(title = "Configuración") {
        OutlinedTextField(
            value = totalRounds,
            onValueChange = { totalRounds = it.filter { char -> char.isDigit() } },
            label = { Text("Número de rondas (minutos)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

    ConfigSection(title = "Visualización") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cuenta regresiva")
            Switch(
                checked = countdownMode,
                onCheckedChange = { countdownMode = it }
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = {
            val rounds = totalRounds.toIntOrNull() ?: Constants.DEFAULT_EMOM_ROUNDS
            val config = TimerConfig(
                mode = TimerMode.EMOM,
                emomRounds = rounds,
                countdownMode = countdownMode,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )
            onStartTimer(config)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("INICIAR EMOM")
    }
}

@Composable
fun ForTimeConfig(soundEnabled: Boolean, vibrationEnabled: Boolean, onStartTimer: (TimerConfig) -> Unit) {
    var useTimeCap by remember { mutableStateOf(false) }
    var timeCapMinutes by remember { mutableStateOf("20") }

    ConfigSection(title = "Time Cap (opcional)") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Usar Time Cap")
            Switch(
                checked = useTimeCap,
                onCheckedChange = { useTimeCap = it }
            )
        }

        if (useTimeCap) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = timeCapMinutes,
                onValueChange = { timeCapMinutes = it.filter { char -> char.isDigit() } },
                label = { Text("Minutos") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = {
            val capMinutes = timeCapMinutes.toIntOrNull() ?: 20
            val config = TimerConfig(
                mode = TimerMode.FOR_TIME,
                forTimeWithCap = useTimeCap,
                forTimeCapSeconds = if (useTimeCap) capMinutes * 60 else 0,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )
            onStartTimer(config)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("INICIAR FOR TIME")
    }
}

@Composable
fun CustomConfig(
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    settingsViewModel: SettingsViewModel,
    onStartTimer: (TimerConfig) -> Unit
) {
    var totalRounds by remember { mutableStateOf("3") }
    var intervals by remember { mutableStateOf(listOf<CustomInterval>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var countdownMode by remember { mutableStateOf(true) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf(-1) }

    val presets by settingsViewModel.customPresets.collectAsState()

    // Built-in presets
    ConfigSection(title = "Plantillas") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    totalRounds = "8"
                    intervals = listOf(
                        CustomInterval(id = 0, name = "Trabajo", durationSeconds = 20, type = IntervalType.WORK, order = 0),
                        CustomInterval(id = 1, name = "Descanso", durationSeconds = 10, type = IntervalType.REST, order = 1)
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Tabata 20/10")
            }
            OutlinedButton(
                onClick = {
                    totalRounds = "6"
                    intervals = listOf(
                        CustomInterval(id = 0, name = "Trabajo", durationSeconds = 30, type = IntervalType.WORK, order = 0),
                        CustomInterval(id = 1, name = "Descanso", durationSeconds = 30, type = IntervalType.REST, order = 1)
                    )
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("HIIT 30/30")
            }
        }
    }

    // User presets section
    if (presets.isNotEmpty()) {
        ConfigSection(title = "Favoritos") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    Card(
                        onClick = {
                            totalRounds = preset.rounds.toString()
                            intervals = preset.intervals
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${preset.rounds} rondas, ${preset.intervals.size} intervalos",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { settingsViewModel.deleteCustomPreset(preset.name) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    ConfigSection(title = "Configuración") {
        OutlinedTextField(
            value = totalRounds,
            onValueChange = { totalRounds = it.filter { char -> char.isDigit() } },
            label = { Text("Número de rondas") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }

    ConfigSection(title = "Intervalos") {
        if (intervals.isEmpty()) {
            Text(
                text = "No hay intervalos configurados.\nAgrega al menos uno para comenzar.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                intervals.forEachIndexed { index, interval ->
                    IntervalItem(
                        interval = interval,
                        index = index,
                        onEdit = { editingIndex = index },
                        onDelete = {
                            intervals = intervals.toMutableList().apply { removeAt(index) }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Intervalo")
            }

            OutlinedButton(
                onClick = { showSaveDialog = true },
                enabled = intervals.isNotEmpty()
            ) {
                Icon(Icons.Default.FavoriteBorder, contentDescription = "Guardar favorito")
            }
        }
    }

    ConfigSection(title = "Visualización") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cuenta regresiva")
            Switch(
                checked = countdownMode,
                onCheckedChange = { countdownMode = it }
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = {
            val rounds = totalRounds.toIntOrNull() ?: 3
            val config = TimerConfig(
                mode = TimerMode.CUSTOM,
                customTotalRounds = rounds,
                customIntervals = intervals,
                countdownMode = countdownMode,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled
            )
            onStartTimer(config)
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = intervals.isNotEmpty()
    ) {
        Text("INICIAR CUSTOM")
    }

    if (showAddDialog) {
        AddIntervalDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { interval ->
                intervals = intervals + interval.copy(
                    id = intervals.size,
                    order = intervals.size
                )
                showAddDialog = false
            }
        )
    }

    if (showSaveDialog) {
        SavePresetDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                val rounds = totalRounds.toIntOrNull() ?: 3
                settingsViewModel.saveCustomPreset(
                    CustomPreset(name = name, rounds = rounds, intervals = intervals)
                )
                showSaveDialog = false
            }
        )
    }

    if (editingIndex >= 0) {
        val intervalToEdit = intervals.getOrNull(editingIndex)
        if (intervalToEdit != null) {
            EditIntervalDialog(
                interval = intervalToEdit,
                onDismiss = { editingIndex = -1 },
                onSave = { edited ->
                    intervals = intervals.toMutableList().apply {
                        set(editingIndex, edited)
                    }
                    editingIndex = -1
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntervalItem(
    interval: CustomInterval,
    index: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (interval.type == IntervalType.WORK)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${index + 1}. ${interval.name}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${interval.durationSeconds}s - ${if (interval.type == IntervalType.WORK) "Trabajo" else "Descanso"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIntervalDialog(
    onDismiss: () -> Unit,
    onAdd: (CustomInterval) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var durationSeconds by remember { mutableStateOf("30") }
    var intervalType by remember { mutableStateOf(IntervalType.WORK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Intervalo") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    placeholder = { Text("ej: Burpees") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = durationSeconds,
                    onValueChange = { durationSeconds = it.filter { char -> char.isDigit() } },
                    label = { Text("Duración (segundos)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = intervalType == IntervalType.WORK,
                        onClick = { intervalType = IntervalType.WORK },
                        label = { Text("Trabajo") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = intervalType == IntervalType.REST,
                        onClick = { intervalType = IntervalType.REST },
                        label = { Text("Descanso") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && durationSeconds.isNotBlank()) {
                        onAdd(
                            CustomInterval(
                                name = name,
                                durationSeconds = durationSeconds.toIntOrNull() ?: 30,
                                type = intervalType
                            )
                        )
                    }
                }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIntervalDialog(
    interval: CustomInterval,
    onDismiss: () -> Unit,
    onSave: (CustomInterval) -> Unit
) {
    var name by remember { mutableStateOf(interval.name) }
    var durationSeconds by remember { mutableStateOf(interval.durationSeconds.toString()) }
    var intervalType by remember { mutableStateOf(interval.type) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Intervalo") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = durationSeconds,
                    onValueChange = { durationSeconds = it.filter { char -> char.isDigit() } },
                    label = { Text("Duración (segundos)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = intervalType == IntervalType.WORK,
                        onClick = { intervalType = IntervalType.WORK },
                        label = { Text("Trabajo") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = intervalType == IntervalType.REST,
                        onClick = { intervalType = IntervalType.REST },
                        label = { Text("Descanso") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && durationSeconds.isNotBlank()) {
                        onSave(
                            interval.copy(
                                name = name,
                                durationSeconds = durationSeconds.toIntOrNull() ?: 30,
                                type = intervalType
                            )
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun SavePresetDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Guardar Favorito") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                placeholder = { Text("ej: Tabata, HIIT...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onSave(name) },
                enabled = name.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun ConfigSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface // Usar color de superficie del tema
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

private fun getModeDisplayName(mode: TimerMode): String {
    return when (mode) {
        TimerMode.AMRAP -> "AMRAP"
        TimerMode.EMOM -> "EMOM"
        TimerMode.FOR_TIME -> "For Time"
        TimerMode.CUSTOM -> "Custom"
        TimerMode.COUNTER -> "Contador"
    }
}
