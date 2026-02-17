package com.crossfit.timer.presentation.screens.timer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crossfit.timer.data.local.SettingsDataStore
import com.crossfit.timer.data.model.*
import com.crossfit.timer.util.Constants
import com.crossfit.timer.util.SoundManager
import com.crossfit.timer.util.VibrationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var startTimeMillis: Long = 0
    private val soundManager = SoundManager()
    private val vibrationManager = VibrationManager(context)
    private var lastWarningSecond: Int = -1
    private var lastEmomRound: Int = -1
    private var lastCustomIntervalIndex: Int = -1
    private var beepLastSeconds: Int = Constants.DEFAULT_BEEP_LAST_SECONDS

    fun setConfig(config: TimerConfig) {
        _uiState.update {
            it.copy(
                config = config,
                timerState = TimerState.Ready
            )
        }
    }

    fun startTimer() {
        when (_uiState.value.timerState) {
            is TimerState.Ready -> startCountdown()
            is TimerState.Paused -> resumeTimer()
            else -> {}
        }
    }

    fun pauseTimer() {
        if (_uiState.value.timerState is TimerState.Running) {
            timerJob?.cancel()
            _uiState.update { it.copy(timerState = TimerState.Paused) }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        lastWarningSecond = -1
        lastEmomRound = -1
        lastCustomIntervalIndex = -1
        _uiState.update {
            it.copy(
                timerState = TimerState.Ready,
                elapsedSeconds = 0,
                currentRound = 0,
                currentIntervalIndex = 0
            )
        }
    }

    fun resetTimer() {
        stopTimer()
    }

    fun addRound() {
        val config = _uiState.value.config
        if (config.mode == TimerMode.AMRAP || config.mode == TimerMode.FOR_TIME) {
            _uiState.update { it.copy(currentRound = it.currentRound + 1) }
        }
    }

    private fun startCountdown() {
        timerJob = viewModelScope.launch {
            beepLastSeconds = settingsDataStore.beepLastSeconds.first()
            val countdownSecs = settingsDataStore.countdownSeconds.first()
            _uiState.update { it.copy(timerState = TimerState.Countdown(countdownSecs)) }
            val config = _uiState.value.config
            for (count in countdownSecs downTo 1) {
                _uiState.update { it.copy(timerState = TimerState.Countdown(count)) }
                if (config.soundEnabled) soundManager.playCountdownTick()
                if (config.vibrationEnabled) vibrationManager.vibrateCountdownTick()
                delay(1000)
            }
            if (config.soundEnabled) soundManager.playGoBeep()
            if (config.vibrationEnabled) vibrationManager.vibrateGo()
            startMainTimer()
        }
    }

    private fun startMainTimer() {
        startTimeMillis = System.currentTimeMillis()
        lastWarningSecond = -1
        lastEmomRound = -1
        lastCustomIntervalIndex = -1
        _uiState.update {
            it.copy(
                timerState = TimerState.Running,
                currentRound = if (it.config.mode == TimerMode.AMRAP || it.config.mode == TimerMode.FOR_TIME) 0 else 1
            )
        }

        timerJob = viewModelScope.launch {
            while (_uiState.value.timerState is TimerState.Running) {
                delay(100)

                val currentMillis = System.currentTimeMillis()
                val elapsedMillis = currentMillis - startTimeMillis
                val elapsedSeconds = (elapsedMillis / 1000).toInt()

                _uiState.update { it.copy(elapsedSeconds = elapsedSeconds) }

                when (_uiState.value.config.mode) {
                    TimerMode.AMRAP -> handleAmrapTick()
                    TimerMode.EMOM -> handleEmomTick()
                    TimerMode.FOR_TIME -> handleForTimeTick()
                    TimerMode.CUSTOM -> handleCustomTick()
                    TimerMode.COUNTER -> {}
                }
            }
        }
    }

    private fun resumeTimer() {
        val pausedSeconds = _uiState.value.elapsedSeconds
        startTimeMillis = System.currentTimeMillis() - (pausedSeconds * 1000L)

        _uiState.update { it.copy(timerState = TimerState.Running) }

        timerJob = viewModelScope.launch {
            while (_uiState.value.timerState is TimerState.Running) {
                delay(100)

                val currentMillis = System.currentTimeMillis()
                val elapsedMillis = currentMillis - startTimeMillis
                val elapsedSeconds = (elapsedMillis / 1000).toInt()

                _uiState.update { it.copy(elapsedSeconds = elapsedSeconds) }

                when (_uiState.value.config.mode) {
                    TimerMode.AMRAP -> handleAmrapTick()
                    TimerMode.EMOM -> handleEmomTick()
                    TimerMode.FOR_TIME -> handleForTimeTick()
                    TimerMode.CUSTOM -> handleCustomTick()
                    TimerMode.COUNTER -> {}
                }
            }
        }
    }

    private fun handleAmrapTick() {
        val config = _uiState.value.config
        val elapsed = _uiState.value.elapsedSeconds

        if (elapsed >= config.amrapDurationSeconds) {
            completeTimer()
            return
        }

        // Warning beeps in last seconds
        val remaining = config.amrapDurationSeconds - elapsed
        _uiState.update { it.copy(isWarning = remaining <= beepLastSeconds) }
        if (remaining <= beepLastSeconds && remaining != lastWarningSecond) {
            lastWarningSecond = remaining
            if (config.soundEnabled) soundManager.playWarningBeep()
            if (config.vibrationEnabled) vibrationManager.vibrateWarning()
        }
    }

    private fun handleEmomTick() {
        val config = _uiState.value.config
        val elapsed = _uiState.value.elapsedSeconds

        val currentRound = (elapsed / 60) + 1

        if (currentRound > config.emomRounds) {
            completeTimer()
            return
        }

        // Sound/vibration on round transition
        if (currentRound != lastEmomRound) {
            if (lastEmomRound != -1) {
                if (config.soundEnabled) soundManager.playRoundTransition()
                if (config.vibrationEnabled) vibrationManager.vibrateRoundTransition()
            }
            lastEmomRound = currentRound
            lastWarningSecond = -1 // Reset so warnings work for the new minute
        }

        // Warning beeps in last seconds of each minute
        val secondsInMinute = elapsed % 60
        val remainingInMinute = 60 - secondsInMinute
        _uiState.update { it.copy(isWarning = remainingInMinute <= 5) }
        if (remainingInMinute <= 5 && remainingInMinute != lastWarningSecond) {
            lastWarningSecond = remainingInMinute
            if (config.soundEnabled) soundManager.playWarningBeep()
            if (config.vibrationEnabled) vibrationManager.vibrateWarning()
        }

        _uiState.update { it.copy(currentRound = currentRound) }
    }

    private fun handleForTimeTick() {
        val config = _uiState.value.config
        val elapsed = _uiState.value.elapsedSeconds

        if (config.forTimeWithCap && elapsed >= config.forTimeCapSeconds) {
            completeTimer()
            return
        }

        // Warning beeps for time cap
        if (config.forTimeWithCap) {
            val remaining = config.forTimeCapSeconds - elapsed
            _uiState.update { it.copy(isWarning = remaining <= beepLastSeconds) }
            if (remaining <= beepLastSeconds && remaining != lastWarningSecond) {
                lastWarningSecond = remaining
                if (config.soundEnabled) soundManager.playWarningBeep()
                if (config.vibrationEnabled) vibrationManager.vibrateWarning()
            }
        }
    }

    private fun handleCustomTick() {
        val config = _uiState.value.config
        val intervals = config.customIntervals

        if (intervals.isEmpty()) {
            completeTimer()
            return
        }

        val roundDuration = intervals.sumOf { it.durationSeconds }
        val totalDuration = roundDuration * config.customTotalRounds

        val elapsed = _uiState.value.elapsedSeconds

        if (elapsed >= totalDuration) {
            completeTimer()
            return
        }

        val currentRound = (elapsed / roundDuration) + 1
        val timeInRound = elapsed % roundDuration

        var accumulatedTime = 0
        var currentIntervalIndex = 0

        for ((index, interval) in intervals.withIndex()) {
            if (timeInRound < accumulatedTime + interval.durationSeconds) {
                currentIntervalIndex = index
                break
            }
            accumulatedTime += interval.durationSeconds
        }

        // Sound/vibration on interval transition with distinct work/rest sounds
        if (currentIntervalIndex != lastCustomIntervalIndex) {
            if (lastCustomIntervalIndex != -1) {
                val currentType = intervals.getOrNull(currentIntervalIndex)?.type
                if (config.soundEnabled) {
                    when (currentType) {
                        IntervalType.WORK -> soundManager.playWorkStart()
                        IntervalType.REST -> soundManager.playRestStart()
                        else -> soundManager.playRoundTransition()
                    }
                }
                if (config.vibrationEnabled) vibrationManager.vibrateRoundTransition()
            }
            lastCustomIntervalIndex = currentIntervalIndex
        }

        _uiState.update {
            it.copy(
                currentRound = currentRound,
                currentIntervalIndex = currentIntervalIndex
            )
        }
    }

    private fun completeTimer() {
        timerJob?.cancel()
        val config = _uiState.value.config
        if (config.soundEnabled) soundManager.playComplete()
        if (config.vibrationEnabled) vibrationManager.vibrateComplete()
        _uiState.update { it.copy(timerState = TimerState.Completed) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundManager.release()
    }
}

data class TimerUiState(
    val config: TimerConfig = TimerConfig(mode = TimerMode.FOR_TIME),
    val timerState: TimerState = TimerState.Ready,
    val elapsedSeconds: Int = 0,
    val currentRound: Int = 0,
    val currentIntervalIndex: Int = 0,
    val isWarning: Boolean = false
) {
    val displaySeconds: Int
        get() {
            if (!config.countdownMode) return elapsedSeconds
            return when (config.mode) {
                TimerMode.AMRAP -> (config.amrapDurationSeconds - elapsedSeconds).coerceAtLeast(0)
                TimerMode.EMOM -> (60 - (elapsedSeconds % 60)).let { if (it == 60) 60 else it }
                TimerMode.CUSTOM -> {
                    val intervals = config.customIntervals
                    if (intervals.isEmpty()) return elapsedSeconds
                    val roundDuration = intervals.sumOf { it.durationSeconds }
                    if (roundDuration == 0) return elapsedSeconds
                    val timeInRound = elapsedSeconds % roundDuration
                    var accumulatedTime = 0
                    for (interval in intervals) {
                        if (timeInRound < accumulatedTime + interval.durationSeconds) {
                            return (accumulatedTime + interval.durationSeconds - timeInRound)
                        }
                        accumulatedTime += interval.durationSeconds
                    }
                    0
                }
                else -> elapsedSeconds
            }
        }
}
