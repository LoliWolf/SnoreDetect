package com.example.snoredetector.audio

import kotlin.math.max

class ClipRecorder(
    private val sampleRate: Int,
    private val preRollSec: Int,
    private val postRollSec: Int
) {
    data class Payload(
        val startMs: Long,
        val endMs: Long,
        val pcm: ShortArray
    )

    private var active = false
    private var ended = false
    private var startMs: Long = 0
    private var endMs: Long = 0

    private var postRemainingSamples = 0
    private val chunks = ArrayList<ShortArray>(64)
    private var totalSamples = 0

    fun onSnoreStart(preRoll: ShortArray, startMs: Long) {
        if (active) return
        this.active = true
        this.ended = false
        this.startMs = startMs
        this.totalSamples = 0
        this.chunks.clear()

        append(preRoll)
    }

    fun onFrame(frame: ShortArray) {
        if (!active) return
        append(frame)

        if (ended) {
            postRemainingSamples = max(0, postRemainingSamples - frame.size)
        }
    }

    fun onSnoreEnd(endMs: Long) {
        if (!active || ended) return
        this.ended = true
        this.endMs = endMs
        postRemainingSamples = postRollSec * sampleRate
    }

    fun finishIfReady(): Payload? {
        if (!active) return null
        if (!ended) return null
        if (postRemainingSamples > 0) return null

        val out = ShortArray(totalSamples)
        var pos = 0
        for (c in chunks) {
            c.copyInto(out, destinationOffset = pos)
            pos += c.size
        }

        val payload = Payload(startMs = startMs, endMs = endMs, pcm = out)

        // reset
        active = false
        ended = false
        chunks.clear()
        totalSamples = 0
        postRemainingSamples = 0

        return payload
    }

    private fun append(a: ShortArray) {
        if (a.isEmpty()) return
        chunks.add(a.copyOf())
        totalSamples += a.size
    }
}
