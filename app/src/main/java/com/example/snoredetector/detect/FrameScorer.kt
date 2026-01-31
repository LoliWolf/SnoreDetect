package com.example.snoredetector.detect

interface FrameScorer {
    /**
     * @return 0..1 分数（越接近 1 越像鼾声）
     */
    fun score(frame: ShortArray, features: FrameFeatures): Double
    fun close() {}
}
