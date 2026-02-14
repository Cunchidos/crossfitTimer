package com.crossfit.timer.presentation.screens.reels

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crossfit.timer.presentation.viewmodel.DailyWorkoutViewModel
import com.crossfit.timer.util.TextRecognitionHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutEditScreen(
    photoUri: Uri?,
    onBack: () -> Unit,
    onSave: () -> Unit,
    viewModel: DailyWorkoutViewModel = hiltViewModel(),
    textRecognitionHelper: TextRecognitionHelper
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var results by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf(System.currentTimeMillis()) }

    // Procesar OCR cuando se carga la pantalla
    LaunchedEffect(photoUri) {
        if (photoUri != null) {
            isProcessing = true
            val result = textRecognitionHelper.recognizeText(context, photoUri)
            result.onSuccess { text ->
                description = text
                // Intentar extraer título de la primera línea
                val lines = text.lines()
                if (lines.isNotEmpty()) {
                    title = lines.first().take(50)
                }
            }
            isProcessing = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Entrenamiento") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                viewModel.saveWorkout(
                                    title = title,
                                    description = description,
                                    results = results.takeIf { it.isNotBlank() },
                                    photoUri = photoUri,
                                    date = selectedDate
                                )
                                onSave()
                            }
                        },
                        enabled = title.isNotBlank() && description.isNotBlank()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator()
                    Text("Leyendo texto de la imagen...")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Fecha
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "Fecha",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                .format(Date(selectedDate)),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                // Título
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del WOD") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Descripción (texto OCR)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción / Ejercicios") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp),
                    minLines = 8,
                    maxLines = 15,
                    supportingText = {
                        Text("Texto reconocido de la imagen. Puedes editarlo.")
                    }
                )

                // Resultados/Pesos
                OutlinedTextField(
                    value = results,
                    onValueChange = { results = it },
                    label = { Text("Pesos y Resultados (opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp),
                    minLines = 5,
                    maxLines = 10,
                    placeholder = {
                        Text("Ej:\nBack Squat: 100kg x 5\nDeadlift: 120kg x 3\nTiempo total: 15:30")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
