package com.example.snoredetector.detect

import kotlin.math.PI

class OnePoleLowPass(cutoffHz: Double, sampleRate: Int) {
    private val dt = 1.0 / sampleRate
    private val rc = 1.0 / (2.0 * PI * cutoffHz)
    private val alpha = dt / (rc + dt)
    private var y = 0.0
    fun process(x: Double): Double {
        y = y + alpha * (x - y)
        return y
    }
}

class OnePoleHighPass(cutoffHz: Double, sampleRate: Int) {
    private val dt = 1.0 / sampleRate
    private val rc = 1.0 / (2.0 * PI * cutoffHz)
    private val alpha = rc / (rc + dt)
    private var y = 0.0
    private var xPrev = 0.0
    fun process(x: Double): Double {
        y = alpha * (y + x - xPrev)
        xPrev = x
        return y
    }
}

class BandPass(lowCutHz: Double, highCutHz: Double, sampleRate: Int) {
    private val hp = OnePoleHighPass(lowCutHz, sampleRate)
    private val lp = OnePoleLowPass(highCutHz, sampleRate)
    fun process(x: Double): Double = lp.process(hp.process(x))
}
