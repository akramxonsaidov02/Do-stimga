package com.example.data

import kotlinx.coroutines.flow.Flow

class SwimRepository(private val swimDao: SwimDao) {
    val allSessionsWithLaps: Flow<List<SwimSessionWithLaps>> = swimDao.getAllSessionsWithLaps()

    suspend fun getSessionWithLapsById(sessionId: Long): SwimSessionWithLaps? {
        return swimDao.getSessionWithLapsById(sessionId)
    }

    suspend fun saveSwimSession(session: SwimSession, laps: List<SwimLap>): Long {
        return swimDao.insertSessionAndLaps(session, laps)
    }

    suspend fun deleteSession(sessionId: Long) {
        swimDao.deleteSessionById(sessionId)
    }

    suspend fun deleteAll() {
        swimDao.deleteAllSessions()
    }
}
