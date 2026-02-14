package com.crossfit.timer.data.repository

import com.crossfit.timer.data.local.dao.DailyWorkoutDao
import com.crossfit.timer.data.local.entity.DailyWorkout
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyWorkoutRepository @Inject constructor(
    private val dailyWorkoutDao: DailyWorkoutDao
) {

    fun getAllWorkouts(): Flow<List<DailyWorkout>> {
        return dailyWorkoutDao.getAllWorkouts()
    }

    suspend fun getWorkoutById(id: Long): DailyWorkout? {
        return dailyWorkoutDao.getWorkoutById(id)
    }

    fun getWorkoutsByDateRange(startDate: Long, endDate: Long): Flow<List<DailyWorkout>> {
        return dailyWorkoutDao.getWorkoutsByDateRange(startDate, endDate)
    }

    suspend fun insertWorkout(workout: DailyWorkout): Long {
        return dailyWorkoutDao.insertWorkout(workout)
    }

    suspend fun updateWorkout(workout: DailyWorkout) {
        dailyWorkoutDao.updateWorkout(workout)
    }

    suspend fun deleteWorkout(workout: DailyWorkout) {
        dailyWorkoutDao.deleteWorkout(workout)
    }

    suspend fun deleteWorkoutById(id: Long) {
        dailyWorkoutDao.deleteWorkoutById(id)
    }
}
