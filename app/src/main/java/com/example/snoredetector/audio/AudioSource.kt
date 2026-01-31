package com.example.snoredetector.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlin.math.max

class AudioSource(
    val sampleRate: Int,
    val frameSize: Int
) {
    private var record: AudioRecord? = null

    fun start(): Boolean {
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufSize = max(minBuf, frameSize * 2) * 2

        // UNPROCESSED 更接近原始音频（不保证所有机型都支持）
        val source = MediaRecorder.AudioSource.UNPROCESSED

        try {
            record = AudioRecord(
                source,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufSize
            )
        } catch (e: SecurityException) {
            return false
        }

        if (record?.state != AudioRecord.STATE_INITIALIZED) return false
        record?.startRecording()
        return true
    }

    fun readFrame(out: ShortArray): Int {
        val r = record ?: return -1
        return r.read(out, 0, out.size)
    }

    fun stop() {
        try { record?.stop() } catch (_: Throwable) {}
        record?.release()
        record = null
    }
}
