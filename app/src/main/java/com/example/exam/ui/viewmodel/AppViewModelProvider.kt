package com.example.exam.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.exam.ExamApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            TrainerViewModel(examApplication().repository)
        }
        initializer {
            UserViewModel(examApplication().repository)
        }
        initializer {
            AnalyticsViewModel(examApplication().repository)
        }
    }
}

fun CreationExtras.examApplication(): ExamApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as ExamApplication)