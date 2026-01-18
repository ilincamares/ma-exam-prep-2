package com.example.exam.data.network

import kotlinx.serialization.Serializable

@Serializable
data class SocketWorkout (
    val name: String,
    val trainer: String,
    val description: String,
)