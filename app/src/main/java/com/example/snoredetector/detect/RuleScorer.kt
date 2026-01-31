package com.example.snoredetector.detect

import kotlin.math.max
import kotlin.math.min

class RuleScorer(
    private val sensitivity: Float
) : FrameScorer {

    // 噪声底（低频 RMS）
    private var noise = 0.0

    // 灵敏度映射：越灵敏 -> 阈值因子越小
    private val factor: Double = (6.0 - 3.0 * sensitivity).coerceIn(2.5, 6.0)
    private val minRatio: Double = (1.35 - 0.25 * sensitivity).coerceIn(1.05, 1.35)
    private val noiseAlpha: Double = 0.005

    override fun score(frame: ShortArray, features: FrameFeatures): Double {
        val low = features.lowRms
        val mid = features.midRms
        if (noise <= 0.0) noise = low

        val ratio = low / (mid + 1e-9)
        val thr = noise * factor

        val raw = when {
            low <= thr -> 0.0
            ratio <= minRatio -> 0.0
            else -> {
                // 超过阈值越多分数越高
                val a = (low - thr) / (thr + 1e-9)
                val b = (ratio - minRatio) / (minRatio + 1e-9)
                min(1.0, max(0.0, 0.7 * a + 0.3 * b))
            }
        }

        // 非鼾声时更新噪声底
        if (raw < 0.2) {
            noise = (1.0 - noiseAlpha) * noise + noiseAlpha * low
        }

        return raw
    }
}
