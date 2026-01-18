package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutInProgress (
    val name: String,
    val duration: Int,
    val status: String,
    val participants: Int
)