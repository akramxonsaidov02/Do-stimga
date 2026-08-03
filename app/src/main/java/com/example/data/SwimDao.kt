package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SwimDao {
    @Transaction
    @Query("SELECT * FROM swim_sessions ORDER BY dateMillis DESC")
    fun getAllSessionsWithLaps(): Flow<List<SwimSessionWithLaps>>

    @Transaction
    @Query("SELECT * FROM swim_sessions WHERE id = :sessionId")
    suspend fun getSessionWithLapsById(sessionId: Long): SwimSessionWithLaps?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SwimSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLaps(laps: List<SwimLap>)

    @Transaction
    suspend fun insertSessionAndLaps(session: SwimSession, laps: List<SwimLap>): Long {
        val sessionId = insertSession(session)
        val lapsWithSessionId = laps.map { it.copy(sessionId = sessionId) }
        insertLaps(lapsWithSessionId)
        return sessionId
    }

    @Query("DELETE FROM swim_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)

    @Query("DELETE FROM swim_sessions")
    suspend fun deleteAllSessions()
}
