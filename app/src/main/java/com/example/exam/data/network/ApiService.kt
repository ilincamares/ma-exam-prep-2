package com.example.exam.data.network

import com.example.exam.data.dto.WorkoutAddRequest
import com.example.exam.data.dto.WorkoutDetails
import com.example.exam.data.dto.WorkoutUpdateRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("workout")
    suspend fun addWorkout(@Body workoutAddRequest: WorkoutAddRequest): WorkoutDetails

    @GET("workouts")
    suspend fun getWorkouts(): List<WorkoutDetails>

    @GET("workout/{id}")
    suspend fun getWorkoutById(@Path("id") id: Int): WorkoutDetails

    @PUT("workout")
    suspend fun updateWorkout(@Body workoutUpdateRequest: WorkoutUpdateRequest): WorkoutDetails

    @GET("allWorkouts")
    suspend fun getAll(): List<WorkoutDetails>
}