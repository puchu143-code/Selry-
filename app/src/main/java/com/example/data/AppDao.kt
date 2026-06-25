package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Attendance
    @Query("SELECT * FROM attendance_records")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    @Delete
    suspend fun deleteAttendance(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records WHERE date = :date")
    suspend fun deleteAttendanceByDate(date: String)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAllAttendance()

    // Advances
    @Query("SELECT * FROM advance_records ORDER BY date DESC, id DESC")
    fun getAllAdvances(): Flow<List<AdvanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvance(record: AdvanceRecord)

    @Delete
    suspend fun deleteAdvance(record: AdvanceRecord)

    @Query("DELETE FROM advance_records WHERE id = :id")
    suspend fun deleteAdvanceById(id: Int)

    @Query("DELETE FROM advance_records")
    suspend fun clearAllAdvances()

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()
}
