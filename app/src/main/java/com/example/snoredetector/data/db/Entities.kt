package com.example.snoredetector.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_sessions")
data class SleepSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTimeMs: Long,
    val endTimeMs: Long? = null
)

@Entity(tableName = "snore_events")
data class SnoreEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val durationMs: Long,
    val peakLowRms: Double,
    val score: Double?,          // 规则法可为空或放入规则分数；TFLite 放概率
    val audioPath: String?       // WAV 路径（用户可关闭保存）
)

data class HourStat(
    val hour: Int,
    val count: Int,
    val totalDurationMs: Long
)

data class DayStat(
    val date: String,
    val count: Int,
    val totalDurationMs: Long
)
