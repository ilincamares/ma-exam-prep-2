package com.example.exam.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts")
    fun getAll(): Flow<List<Workout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: Workout)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<Workout>)

    @Query("UPDATE workouts SET name = :name, trainer = :trainer, description = :description, status = :status, participants = :participants, type = :type, duration = :duration WHERE serverId = :serverId")
    suspend fun update(serverId: Int, name: String, trainer: String, description: String, status: String, participants: Int, type: String, duration: Int)

    @Query("DELETE FROM workouts")
    suspend fun clearAll()

    @Query("SELECT * FROM workouts WHERE isUnsynced = 1")
    suspend fun getUnsyncedBooks(): List<Workout>
}
