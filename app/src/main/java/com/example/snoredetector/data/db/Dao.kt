package com.example.snoredetector.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SnoreDao {

    // ----- Session -----
    @Insert
    suspend fun insertSession(e: SleepSessionEntity): Long

    @Query("UPDATE sleep_sessions SET endTimeMs = :endMs WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endMs: Long)

    @Query("SELECT * FROM sleep_sessions ORDER BY startTimeMs DESC LIMIT 1")
    fun latestSessionFlow(): Flow<SleepSessionEntity?>

    @Query("SELECT * FROM sleep_sessions WHERE endTimeMs IS NULL ORDER BY startTimeMs DESC LIMIT 1")
    suspend fun getOpenSession(): SleepSessionEntity?

    // ----- Events -----
    @Insert
    suspend fun insertEvent(e: SnoreEventEntity): Long

    @Query("SELECT * FROM snore_events WHERE sessionId = :sessionId ORDER BY startTimeMs DESC")
    fun eventsBySessionFlow(sessionId: Long): Flow<List<SnoreEventEntity>>

    @Query("SELECT * FROM snore_events ORDER BY startTimeMs DESC LIMIT :limit")
    fun latestEventsFlow(limit: Int = 200): Flow<List<SnoreEventEntity>>

    @Query("""
        SELECT 
          CAST(strftime('%H', startTimeMs/1000, 'unixepoch', 'localtime') AS INTEGER) AS hour,
          COUNT(*) AS count,
          COALESCE(SUM(durationMs), 0) AS totalDurationMs
        FROM snore_events
        WHERE sessionId = :sessionId
        GROUP BY hour
        ORDER BY hour
    """)
    fun hourStatsForSessionFlow(sessionId: Long): Flow<List<HourStat>>

    @Query("""
        SELECT 
          strftime('%Y-%m-%d', startTimeMs/1000, 'unixepoch', 'localtime') AS date,
          COUNT(*) AS count,
          COALESCE(SUM(durationMs), 0) AS totalDurationMs
        FROM snore_events
        WHERE startTimeMs BETWEEN :fromMs AND :toMs
        GROUP BY date
        ORDER BY date
    """)
    fun dayStatsBetweenFlow(fromMs: Long, toMs: Long): Flow<List<DayStat>>
}
