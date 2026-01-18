package com.example.exam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exam.data.Repository
import com.example.exam.data.dto.WorkoutInProgress
import com.example.exam.data.dto.WorkoutMostFollowed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AnalyticsViewModel(private val repository: Repository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _topFollowed = MutableStateFlow<List<WorkoutMostFollowed>>(emptyList())
    val topFollowed: StateFlow<List<WorkoutMostFollowed>> = _topFollowed

    fun fetchTopFollowed() {
        launchDataLoad {
            repository.getTopFiveMostFollowedWorkouts().onSuccess { _topFollowed.value = it }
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