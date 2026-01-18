package com.example.exam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exam.data.Repository
import com.example.exam.data.dto.WorkoutDetails
import com.example.exam.data.dto.WorkoutAddRequest
import com.example.exam.data.dto.WorkoutSummary
import com.example.exam.data.dto.WorkoutUpdateRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainerViewModel(private val repository: Repository): ViewModel() {
    val workouts: StateFlow<List<WorkoutSummary>> = repository.workouts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentWorkout = MutableStateFlow<WorkoutDetails?>(null)
    val currentWorkout: StateFlow<WorkoutDetails?> = _currentWorkout

    init {
        fetchWorkouts()
    }

    fun fetchWorkouts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.fetchWorkouts()
            } catch (e: Exception) {
                android.util.Log.e("ViewModel", "Fetch failed", e)
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchWorkoutDetails(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _currentWorkout.value = null

            val result = repository.getWorkout(id)

            result.onSuccess { book ->
                _currentWorkout.value = book
            }.onFailure { e ->
                _error.value = "Failed to load details: You are offline"
            }
            _isLoading.value = false
        }
    }

    fun updateWorkout(
        id: Int,
        name: String,
        trainer: String,
        description: String,
        status: String,
        participants: String,
        type: String,
        duration: String,
        onSuccess: () -> Unit
    ) {
        if(name.isBlank() || trainer.isBlank() || description.isBlank() || status.isBlank() || participants.isBlank() || type.isBlank() || duration.isBlank()){
            _error.value = "Please fill in all the fields"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val participantsInt = participants.toIntOrNull() ?: 0
                val durationInt = duration.toIntOrNull() ?: 0
                val request = WorkoutUpdateRequest(
                    id = id,
                    name = name,
                    trainer = trainer,
                    description = description,
                    status = status,
                    participants = participantsInt,
                    type = type,
                    duration = durationInt
                )
                val result = repository.updateWorkout(request)
                result.onSuccess { workout ->
                    _currentWorkout.value = workout
                    onSuccess()
                }.onFailure { e ->
                    _error.value = "Failed to update: Server error"
                }
            } catch (e: Exception) {
                _error.value = "Failed to update: You are offline"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addWorkout(
        name: String,
        trainer: String,
        description: String,
        status: String,
        participants: String,
        type: String,
        duration: String,
        onSuccess: () -> Unit
    ) {
        if(name.isBlank() || trainer.isBlank() || description.isBlank() || status.isBlank() || participants.isBlank() || type.isBlank() || duration.isBlank()){
            _error.value = "Please fill in all the fields"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val participantsInt = participants.toIntOrNull() ?: 0
                val durationInt = duration.toIntOrNull() ?: 0
                val request = WorkoutAddRequest(
                    name = name,
                    trainer = trainer,
                    description = description,
                    status = status,
                    participants = participantsInt,
                    type = type,
                    duration = durationInt
                )

                repository.addWorkout(request)

                onSuccess()

            } catch (e: Exception) {
                _error.value = "Failed to save: Server error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError(){
        _error.value = null
    }
}