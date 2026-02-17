
package com.crossfit.timer.data.model

data class TimerConfig(
    val mode: TimerMode,
    val amrapDurationSeconds: Int = 0,
    val emomRounds: Int = 0,
    val forTimeWithCap: Boolean = false,
    val forTimeCapSeconds: Int = 0,
    val customTotalRounds: Int = 0,
    val customIntervals: List<CustomInterval> = emptyList(),
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val countdownMode: Boolean = false
)
