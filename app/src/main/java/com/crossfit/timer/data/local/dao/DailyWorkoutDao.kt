package com.crossfit.timer.data.local.dao

import androidx.room.*
import com.crossfit.timer.data.local.entity.DailyWorkout
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyWorkoutDao {

    @Query("SELECT * FROM daily_workouts ORDER BY date DESC")
    fun getAllWorkouts(): Flow<List<DailyWorkout>>

    @Query("SELECT * FROM daily_workouts WHERE id = :id")
    suspend fun getWorkoutById(id: Long): DailyWorkout?

    @Query("SELECT * FROM daily_workouts WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getWorkoutsByDateRange(startDate: Long, endDate: Long): Flow<List<DailyWorkout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: DailyWorkout): Long

    @Update
    suspend fun updateWorkout(workout: DailyWorkout)

    @Delete
    suspend fun deleteWorkout(workout: DailyWorkout)

    @Query("DELETE FROM daily_workouts WHERE id = :id")
    suspend fun deleteWorkoutById(id: Long)
}
