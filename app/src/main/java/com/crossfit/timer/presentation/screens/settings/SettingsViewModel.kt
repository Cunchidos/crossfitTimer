package com.crossfit.timer.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crossfit.timer.data.local.CustomPreset
import com.crossfit.timer.data.local.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val soundEnabled = settingsDataStore.soundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val vibrationEnabled = settingsDataStore.vibrationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val keepScreenOn = settingsDataStore.keepScreenOn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val beepLastSeconds = settingsDataStore.beepLastSeconds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 10)

    val countdownSeconds = settingsDataStore.countdownSeconds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3)

    val customPresets = settingsDataStore.customPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setSoundEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setVibrationEnabled(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setKeepScreenOn(enabled) }
    }

    fun setBeepLastSeconds(seconds: Int) {
        viewModelScope.launch { settingsDataStore.setBeepLastSeconds(seconds) }
    }

    fun setCountdownSeconds(seconds: Int) {
        viewModelScope.launch { settingsDataStore.setCountdownSeconds(seconds) }
    }

    fun saveCustomPreset(preset: CustomPreset) {
        viewModelScope.launch { settingsDataStore.saveCustomPreset(preset) }
    }

    fun deleteCustomPreset(name: String) {
        viewModelScope.launch { settingsDataStore.deleteCustomPreset(name) }
    }
}
