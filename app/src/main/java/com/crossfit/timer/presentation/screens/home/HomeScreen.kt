package com.crossfit.timer.presentation.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crossfit.timer.data.model.TimerMode
import com.crossfit.timer.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToTimer: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToCounter: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CrossFit Timer") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Selecciona un modo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Grid de modos de entrenamiento
            val modes = getModes()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(
                    items = modes,
                    span = { index, _ ->
                        // Last item on odd count gets full width
                        if (index == modes.lastIndex && modes.size % 2 != 0) {
                            GridItemSpan(2)
                        } else {
                            GridItemSpan(1)
                        }
                    }
                ) { _, mode ->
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
            .height(140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = mode.color
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = mode.icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mode.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = mode.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

data class ModeInfo(
    val mode: TimerMode,
    val displayName: String,
    val description: String,
    val color: Color,
    val icon: ImageVector
)

fun getModes(): List<ModeInfo> = listOf(
    ModeInfo(
        mode = TimerMode.AMRAP,
        displayName = "AMRAP",
        description = "As Many Rounds As Possible",
        color = AmrapRed,
        icon = Icons.Default.Timer
    ),
    ModeInfo(
        mode = TimerMode.EMOM,
        displayName = "EMOM",
        description = "Every Minute On the Minute",
        color = EmomBlue,
        icon = Icons.Default.Repeat
    ),
    ModeInfo(
        mode = TimerMode.FOR_TIME,
        displayName = "For Time",
        description = "Cronómetro ascendente",
        color = ForTimeGreen,
        icon = Icons.Default.Speed
    ),
    ModeInfo(
        mode = TimerMode.CUSTOM,
        displayName = "Personalizado",
        description = "Intervalos personalizados",
        color = CustomPurple,
        icon = Icons.Default.Tune
    ),
    ModeInfo(
        mode = TimerMode.COUNTER,
        displayName = "Contador",
        description = "Contador de rondas simple",
        color = CounterOrange,
        icon = Icons.Default.TouchApp
    )
)
