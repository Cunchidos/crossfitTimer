package com.crossfit.timer.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crossfit.timer.data.local.entity.DailyWorkout
import com.crossfit.timer.data.repository.DailyWorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DailyWorkoutViewModel @Inject constructor(
    private val repository: DailyWorkoutRepository
) : ViewModel() {

    private val _workouts = MutableStateFlow<List<DailyWorkout>>(emptyList())
    val workouts: StateFlow<List<DailyWorkout>> = _workouts.asStateFlow()

    private val _currentWorkout = MutableStateFlow<DailyWorkout?>(null)
    val currentWorkout: StateFlow<DailyWorkout?> = _currentWorkout.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadWorkouts()
    }

    private fun loadWorkouts() {
        viewModelScope.launch {
            repository.getAllWorkouts().collect { workoutList ->
                _workouts.value = workoutList
            }
        }
    }

    fun loadWorkoutById(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentWorkout.value = repository.getWorkoutById(id)
            _isLoading.value = false
        }
    }

    fun saveWorkout(
        title: String,
        description: String,
        results: String?,
        photoUri: Uri?,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val workout = DailyWorkout(
                date = date,
                title = title,
                description = description,
                results = results,
                photoUri = photoUri?.toString(),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.insertWorkout(workout)
        }
    }

    fun updateWorkout(workout: DailyWorkout) {
        viewModelScope.launch {
            repository.updateWorkout(
                workout.copy(updatedAt = System.currentTimeMillis())
            )
        }
    }

    fun deleteWorkout(workout: DailyWorkout) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
        }
    }

    fun setOcrText(text: String) {
        _currentWorkout.value = _currentWorkout.value?.copy(
            description = text
        ) ?: DailyWorkout(
            date = System.currentTimeMillis(),
            title = "",
            description = text,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun setPhotoUri(uri: Uri) {
        _currentWorkout.value = _currentWorkout.value?.copy(
            photoUri = uri.toString()
        ) ?: DailyWorkout(
            date = System.currentTimeMillis(),
            title = "",
            description = "",
            photoUri = uri.toString(),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun clearCurrentWorkout() {
        _currentWorkout.value = null
    }
}
