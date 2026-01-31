package com.example.snoredetector.audio

class PcmRingBuffer(capacitySamples: Int) {
    private val buf = ShortArray(capacitySamples)
    private var writePos = 0
    private var size = 0

    fun write(input: ShortArray, len: Int = input.size) {
        var i = 0
        while (i < len) {
            buf[writePos] = input[i]
            writePos = (writePos + 1) % buf.size
            size = (size + 1).coerceAtMost(buf.size)
            i++
        }
    }

    fun snapshotLast(samples: Int): ShortArray {
        val n = samples.coerceAtMost(size).coerceAtLeast(0)
        val out = ShortArray(n)
        val start = (writePos - n + buf.size) % buf.size
        for (i in 0 until n) {
            out[i] = buf[(start + i) % buf.size]
        }
        return out
    }
}
