package com.example.exam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exam.data.Repository
import com.example.exam.data.dto.WorkoutInProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserViewModel(private val repository: Repository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _inProgressWorkouts = MutableStateFlow<List<WorkoutInProgress>>(emptyList())
    val inProgressWorkouts: StateFlow<List<WorkoutInProgress>> = _inProgressWorkouts

    fun fetchInProgressWorkouts() {
        launchDataLoad {
            repository.getInProgressWorkouts().onSuccess { _inProgressWorkouts.value = it }
        }
    }

    private fun launchDataLoad(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                block()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}