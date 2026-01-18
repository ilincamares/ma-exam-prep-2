package com.example.exam.data

import com.example.exam.data.dto.WorkoutAddRequest
import com.example.exam.data.dto.WorkoutDetails
import com.example.exam.data.dto.WorkoutInProgress
import com.example.exam.data.dto.WorkoutMostFollowed
import com.example.exam.data.network.ApiService
import com.example.exam.room.WorkoutDao
import com.example.exam.data.dto.WorkoutSummary
import com.example.exam.data.dto.WorkoutUpdateRequest
import com.example.exam.room.Workout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class Repository(
    private val apiService: ApiService,
    private val workoutDao: WorkoutDao
) {

    val workouts: Flow<List<WorkoutSummary>> = workoutDao.getAll().map { workouts ->
        workouts.map { workout ->
            WorkoutSummary(
                workout.serverId?:workout.localId,
                workout.name,
                workout.trainer,
                workout.type
            )
        }
    }

    suspend fun fetchWorkouts() {
        try{
            syncPendingWorkouts()

            val workouts = apiService.getWorkouts()
            workoutDao.clearAll()
            workoutDao.insertAll(workouts.map { workout ->
                Workout(
                    serverId = workout.id,
                    name = workout.name,
                    trainer = workout.trainer,
                    description = workout.description,
                    status = workout.status,
                    participants = workout.participants,
                    type = workout.type,
                    duration = workout.duration,
                    isUnsynced = false
                )
            })
        } catch (e: Exception) {
            throw Exception("You are offline. Please retry.", e)
        }
    }

    private suspend fun syncPendingWorkouts() {
        val pendingWorkouts = workoutDao.getUnsyncedBooks()

        pendingWorkouts.forEach { localWorkout ->
            try {
                val request = WorkoutAddRequest(
                    name = localWorkout.name,
                    trainer = localWorkout.trainer,
                    description = localWorkout.description,
                    status = localWorkout.status,
                    participants = localWorkout.participants,
                    type = localWorkout.type,
                    duration = localWorkout.duration
                )

                val serverWorkout = apiService.addWorkout(request)

                workoutDao.insert(
                    localWorkout.copy(
                        serverId = serverWorkout.id,
                        isUnsynced = false
                    )
                )

            } catch (e: Exception) {
                android.util.Log.e("Repo", "Failed to sync workout ${localWorkout.name}", e)
            }
        }
    }

    suspend fun addWorkout(workoutAddRequest: WorkoutAddRequest) {
        val workout = Workout(
            name = workoutAddRequest.name,
            trainer = workoutAddRequest.trainer,
            description = workoutAddRequest.description,
            status = workoutAddRequest.status,
            participants = workoutAddRequest.participants,
            type = workoutAddRequest.type,
            duration = workoutAddRequest.duration,
            isUnsynced = true
        )
        try{
            // online add
            val workoutDetails = apiService.addWorkout(workoutAddRequest)
            workoutDao.insert(workout.copy(serverId = workoutDetails.id, isUnsynced = false))
        } catch (e: Exception) {
            // offline add
            workoutDao.insert(workout)
        }
    }

    suspend fun getWorkout(id: Int): Result<WorkoutDetails> {
        try{
            val workout = apiService.getWorkoutById(id)
            return Result.success(workout)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun updateWorkout(workoutUpdateRequest: WorkoutUpdateRequest): Result<WorkoutDetails> {
        try {
            val updatedWorkout = apiService.updateWorkout(workoutUpdateRequest)
            workoutDao.update(
                updatedWorkout.id,
                updatedWorkout.name,
                updatedWorkout.trainer,
                updatedWorkout.description,
                updatedWorkout.status,
                updatedWorkout.participants,
                updatedWorkout.type,
                updatedWorkout.duration
            )
            return Result.success(updatedWorkout)
        } catch (e: Exception){
            return Result.failure(e)
        }
    }

    suspend fun getInProgressWorkouts(): Result<List<WorkoutInProgress>> {
        try{
            val workouts = apiService.getAll()
                .filter { workout -> workout.status == "in progress" }
                .map{ workout ->
                WorkoutInProgress(
                    workout.name,
                    workout.duration,
                    workout.status,
                    workout.participants
                )
            }
            return Result.success(workouts)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    suspend fun getTopFiveMostFollowedWorkouts(): Result<List<WorkoutMostFollowed>> {
        try{
            val workouts = apiService.getAll()
                .sortedBy { it.status }
                .sortedByDescending { it.participants }
                .take(5)
                .map{ workout ->
                    WorkoutMostFollowed(
                        workout.name,
                        workout.status,
                        workout.participants
                    )
                }
            return Result.success(workouts)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}