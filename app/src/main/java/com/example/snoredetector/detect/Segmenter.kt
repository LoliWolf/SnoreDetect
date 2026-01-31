package com.example.snoredetector.detect

import kotlin.math.max

data class SnoreEventLite(
    val startMs: Long,
    val endMs: Long,
    val peakLowRms: Double,
    val peakScore: Double
) {
    val durationMs: Long get() = endMs - startMs
}

class Segmenter(
    private val sampleRate: Int,
    private val frameSize: Int,
    private val sensitivity: Float
) {
    private val frameMs = (frameSize * 1000L) / sampleRate

    // 越灵敏 -> 更容易触发、更慢结束
    private val onNeed = (5 - (3 * sensitivity)).toInt().coerceIn(2, 6)
    private val offNeed = (10 - (4 * sensitivity)).toInt().coerceIn(6, 14)
    private val startThreshold = (0.60 - 0.20 * sensitivity).coerceIn(0.35, 0.60)
    private val stopThreshold = (0.35 - 0.10 * sensitivity).coerceIn(0.20, 0.35)
    private val minDurationMs = (350L - (150L * sensitivity).toLong()).coerceIn(200L, 350L)

    private var inSnore = false
    private var onCnt = 0
    private var offCnt = 0

    private var startMs: Long = 0
    private var peakLow = 0.0
    private var peakScore = 0.0

    /**
     * @return Pair(started?, endedEvent?)
     */
    fun update(score: Double, lowRms: Double, nowMs: Long): Pair<Boolean, SnoreEventLite?> {
        if (!inSnore) {
            if (score >= startThreshold) onCnt++ else onCnt = 0

            if (onCnt >= onNeed) {
                inSnore = true
                offCnt = 0
                peakLow = lowRms
                peakScore = score
                startMs = nowMs - frameMs * onCnt
                return true to null
            }
            return false to null
        } else {
            peakLow = max(peakLow, lowRms)
            peakScore = max(peakScore, score)

            if (score <= stopThreshold) offCnt++ else offCnt = 0

            if (offCnt >= offNeed) {
                inSnore = false
                onCnt = 0
                val end = nowMs
                val ev = SnoreEventLite(startMs, end, peakLow, peakScore)
                return false to if (ev.durationMs >= minDurationMs) ev else null
            }
            return false to null
        }
    }
}
