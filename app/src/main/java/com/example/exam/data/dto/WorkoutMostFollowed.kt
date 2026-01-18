package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class WorkoutMostFollowed (
    val name: String,
    val status: String,
    val participants: Int
)