package com.example.data

import androidx.room.Embedded
import androidx.room.Relation

data class SwimSessionWithLaps(
    @Embedded val session: SwimSession,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val laps: List<SwimLap>
)
