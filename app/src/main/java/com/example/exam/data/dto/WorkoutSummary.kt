package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutSummary (
    val id: Int,
    val name: String,
    val trainer: String,
    val type: String
)