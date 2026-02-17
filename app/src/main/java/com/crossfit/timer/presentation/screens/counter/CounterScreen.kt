package com.crossfit.timer.presentation.screens.counter

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val backgroundColors = listOf(
    Color(0xFF1E1E1E), // Dark gray
    Color(0xFFB71C1C), // Red
    Color(0xFF0D47A1), // Blue
    Color(0xFF1B5E20), // Green
    Color(0xFFFF6F00), // Orange
    Color(0xFF4A148C), // Purple
    Color(0xFF00695C), // Teal
    Color(0xFFC62828), // Crimson
    Color(0xFF283593), // Indigo
    Color(0xFF558B2F), // Lime green
    Color(0xFFE65100), // Deep orange
    Color(0xFF6A1B9A), // Deep purple
    Color(0xFF00838F), // Cyan
    Color(0xFFAD1457), // Pink
    Color(0xFF2E7D32), // Forest green
    Color(0xFF4527A0)  // Violet
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen(
    onBack: () -> Unit
) {
    var count by remember { mutableStateOf(0) }
    var colorIndex by remember { mutableStateOf(0) }
    val view = LocalView.current

    KeepScreenOn()
    AllowRotation()

    Scaffold(
        containerColor = backgroundColors[colorIndex],
        topBar = {
            TopAppBar(
                title = { Text("Contador de Rondas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, titleContentColor = Color.White)
            )
        },
        floatingActionButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        if (count > 0) {
                            count--
                            colorIndex = if (colorIndex > 0) colorIndex - 1 else backgroundColors.lastIndex
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar uno")
                }
                FloatingActionButton(
                    onClick = {
                        count = 0
                        colorIndex = 0
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar contador")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    count++
                    colorIndex = (colorIndex + 1) % backgroundColors.size
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                fontSize = 300.sp,
                fontWeight = FontWeight.Black,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun AllowRotation() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context as? Activity
        val original = activity?.requestedOrientation
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR
        onDispose {
            activity?.requestedOrientation = original ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
        }
    }
}
