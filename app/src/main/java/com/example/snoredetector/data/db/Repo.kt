package com.example.snoredetector.data.db

import kotlinx.coroutines.flow.Flow

class SnoreRepository(private val dao: SnoreDao) {

    fun latestSessionFlow(): Flow<SleepSessionEntity?> = dao.latestSessionFlow()
    fun latestEventsFlow(limit: Int = 200): Flow<List<SnoreEventEntity>> = dao.latestEventsFlow(limit)

    fun eventsBySessionFlow(sessionId: Long): Flow<List<SnoreEventEntity>> =
        dao.eventsBySessionFlow(sessionId)

    fun hourStatsForSessionFlow(sessionId: Long): Flow<List<HourStat>> =
        dao.hourStatsForSessionFlow(sessionId)

    fun dayStatsBetweenFlow(fromMs: Long, toMs: Long): Flow<List<DayStat>> =
        dao.dayStatsBetweenFlow(fromMs, toMs)

    suspend fun ensureNewSession(startMs: Long): Long {
        // 如果已有未结束 session，就复用
        val open = dao.getOpenSession()
        if (open != null) return open.id
        return dao.insertSession(SleepSessionEntity(startTimeMs = startMs))
    }

    suspend fun endSession(sessionId: Long, endMs: Long) = dao.endSession(sessionId, endMs)

    suspend fun insertEvent(e: SnoreEventEntity) = dao.insertEvent(e)
}
