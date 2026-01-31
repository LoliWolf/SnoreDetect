package com.example.snoredetector.detect

import kotlin.math.sqrt

data class FrameFeatures(
    val lowRms: Double,
    val midRms: Double
)

class FeatureExtractor(sampleRate: Int) {
    private val low = BandPass(80.0, 500.0, sampleRate)
    private val mid = BandPass(500.0, 2000.0, sampleRate)

    fun extract(frame: ShortArray): FrameFeatures {
        var lowSum = 0.0
        var midSum = 0.0
        for (s in frame) {
            val x = s.toDouble() / 32768.0
            val l = low.process(x)
            val m = mid.process(x)
            lowSum += l * l
            midSum += m * m
        }
        return FrameFeatures(
            lowRms = sqrt(lowSum / frame.size),
            midRms = sqrt(midSum / frame.size)
        )
    }
}
