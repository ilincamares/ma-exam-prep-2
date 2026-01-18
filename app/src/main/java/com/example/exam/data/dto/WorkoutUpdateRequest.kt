package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutUpdateRequest (
    val id: Int,
    val name: String,
    val trainer: String,
    val description: String,
    val status: String,
    val participants: Int,
    val type: String,
    val duration: Int,
)