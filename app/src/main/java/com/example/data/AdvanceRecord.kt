package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advance_records")
data class AdvanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val reason: String,
    val date: String // "yyyy-MM-dd"
)
