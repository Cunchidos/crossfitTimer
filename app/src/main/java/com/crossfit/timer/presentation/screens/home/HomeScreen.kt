package com.crossfit.timer.presentation.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crossfit.timer.data.model.TimerMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToTimer: (String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCounter: () -> Unit,
    onNavigateToReels: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CrossFit Timer") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Selecciona un modo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Grid de modos de entrenamiento
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(getModes()) { mode ->
                    val onClick = if (mode.mode == TimerMode.COUNTER) {
                        onNavigateToCounter
                    } else {
                        { onNavigateToTimer(mode.mode.name) }
                    }
                    ModeCard(
                        mode = mode,
                        onClick = onClick
                    )
                }
            }

            // Botones de navegación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavButton(
                    text = "Historial",
                    icon = Icons.Default.History,
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f)
                )
                NavButton(
                    text = "Reels",
                    icon = Icons.Default.Movie, // Icono para Reels
                    onClick = onNavigateToReels,
                    modifier = Modifier.weight(1f)
                )
                NavButton(
                    text = "Ajustes",
                    icon = Icons.Default.Settings,
                    onClick = onNavigateToSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun NavButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = text)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text)
        }
    }
}

@Composable
fun ModeCard(
    mode: ModeInfo,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary // Usar color primario del tema
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = mode.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary // Usar color sobre primario
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) // Igual, pero con opacidad
                )
            }
        }
    }
}

data class ModeInfo(
    val mode: TimerMode,
    val displayName: String,
    val description: String
)

fun getModes(): List<ModeInfo> = listOf(
    ModeInfo(
        mode = TimerMode.AMRAP,
        displayName = "AMRAP",
        description = "As Many Rounds As Possible"
    ),
    ModeInfo(
        mode = TimerMode.EMOM,
        displayName = "EMOM",
        description = "Every Minute On the Minute"
    ),
    ModeInfo(
        mode = TimerMode.FOR_TIME,
        displayName = "For Time",
        description = "Cronómetro ascendente"
    ),
    ModeInfo(
        mode = TimerMode.CUSTOM,
        displayName = "Personalizado",
        description = "Intervalos personalizados"
    ),
    ModeInfo(
        mode = TimerMode.COUNTER,
        displayName = "Contador",
        description = "Contador de rondas simple"
    )
)
