package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swim_sessions")
data class SwimSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateMillis: Long = System.currentTimeMillis(),
    val totalTimeMillis: Long,
    val startDelaySeconds: Int,
    val lapCount: Int,
    val bestLapMillis: Long,
    val averageLapMillis: Long,
    val poolLengthMeters: Int = 25, // default 25m or 50m
    val strokeType: String = "Freestyle", // Freestyle, Breaststroke, Backstroke, Butterfly, Medley
    val notes: String = ""
)
