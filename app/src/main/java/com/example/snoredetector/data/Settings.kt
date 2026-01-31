package com.example.snoredetector.data

enum class DetectionMode { RULE, TFLITE }

data class DetectorSettings(
    val mode: DetectionMode = DetectionMode.RULE,
    val sensitivity: Float = 0.55f,          // 0..1（越大越灵敏）
    val saveClips: Boolean = true,
    val preRollSec: Int = 2,
    val postRollSec: Int = 2,
    val tfliteThreshold: Float = 0.60f,      // 模型概率阈值
    val sampleRate: Int = 16000
)
