package com.example.exam.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "workouts")
data class Workout (
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val serverId: Int? = null,

    val name: String,
    val trainer: String,
    val description: String,
    val status: String,
    val participants: Int,
    val type: String,
    val duration: Int,

    val isUnsynced: Boolean = false
)