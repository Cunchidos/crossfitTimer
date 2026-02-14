package com.crossfit.timer.presentation.screens.reels

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.crossfit.timer.data.local.entity.DailyWorkout
import com.crossfit.timer.presentation.viewmodel.DailyWorkoutViewModel
import com.crossfit.timer.util.TextRecognitionHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.text.SimpleDateFormat
import java.util.*

enum class ReelsScreenState {
    LIST, CAMERA, EDIT
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ReelsScreen(
    onBack: () -> Unit,
    viewModel: DailyWorkoutViewModel = hiltViewModel(),
    textRecognitionHelper: TextRecognitionHelper = TextRecognitionHelper()
) {
    val workouts by viewModel.workouts.collectAsState()
    var screenState by remember { mutableStateOf(ReelsScreenState.LIST) }
    var capturedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraPermissionState = rememberPermissionState(
        android.Manifest.permission.CAMERA
    )

    when (screenState) {
        ReelsScreenState.LIST -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Entrenamientos") },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            if (cameraPermissionState.status.isGranted) {
                                screenState = ReelsScreenState.CAMERA
                            } else {
                                cameraPermissionState.launchPermissionRequest()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar entrenamiento")
                    }
                }
            ) { paddingValues ->
                if (workouts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "No hay entrenamientos",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "Presiona + para agregar uno",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(workouts) { workout ->
                            WorkoutCard(workout = workout)
                        }
                    }
                }
            }
        }

        ReelsScreenState.CAMERA -> {
            CameraScreen(
                onBack = {
                    screenState = ReelsScreenState.LIST
                },
                onPhotoCaptured = { uri ->
                    capturedPhotoUri = uri
                    screenState = ReelsScreenState.EDIT
                }
            )
        }

        ReelsScreenState.EDIT -> {
            WorkoutEditScreen(
                photoUri = capturedPhotoUri,
                onBack = {
                    capturedPhotoUri = null
                    screenState = ReelsScreenState.LIST
                },
                onSave = {
                    capturedPhotoUri = null
                    screenState = ReelsScreenState.LIST
                },
                textRecognitionHelper = textRecognitionHelper
            )
        }
    }
}

@Composable
fun WorkoutCard(
    workout: DailyWorkout,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Fecha
            Text(
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    .format(Date(workout.date)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Título
            Text(
                workout.title,
                style = MaterialTheme.typography.titleLarge
            )

            // Descripción (limitada)
            if (workout.description.isNotBlank()) {
                Text(
                    workout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Resultados si existen
            if (!workout.results.isNullOrBlank()) {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "Resultados:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    workout.results,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
        }
    }
}
