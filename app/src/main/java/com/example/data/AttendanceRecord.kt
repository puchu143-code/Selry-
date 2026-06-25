package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey val date: String, // "yyyy-MM-dd"
    val status: String // "FULL_DAY", "HALF_DAY", "ABSENT"
)
