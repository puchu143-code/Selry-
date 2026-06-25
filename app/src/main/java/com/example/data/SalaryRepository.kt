package com.example.data

import kotlinx.coroutines.flow.Flow

class SalaryRepository(private val appDao: AppDao) {
    val allAttendance: Flow<List<AttendanceRecord>> = appDao.getAllAttendance()
    val allAdvances: Flow<List<AdvanceRecord>> = appDao.getAllAdvances()
    val userProfile: Flow<UserProfile?> = appDao.getUserProfile()

    suspend fun insertAttendance(record: AttendanceRecord) = appDao.insertAttendance(record)
    suspend fun deleteAttendanceByDate(date: String) = appDao.deleteAttendanceByDate(date)
    suspend fun clearAllAttendance() = appDao.clearAllAttendance()

    suspend fun insertAdvance(record: AdvanceRecord) = appDao.insertAdvance(record)
    suspend fun deleteAdvanceById(id: Int) = appDao.deleteAdvanceById(id)
    suspend fun clearAllAdvances() = appDao.clearAllAdvances()

    suspend fun insertUserProfile(profile: UserProfile) = appDao.insertUserProfile(profile)
    suspend fun clearUserProfile() = appDao.clearUserProfile()
}
