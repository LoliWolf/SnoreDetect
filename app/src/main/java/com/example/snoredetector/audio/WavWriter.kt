package com.example.snoredetector.audio

import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object WavWriter {

    fun write16BitMono(
        file: File,
        pcm: ShortArray,
        sampleRate: Int
    ) {
        FileOutputStream(file).use { fos ->
            val byteRate = sampleRate * 2 // mono * 16-bit
            val dataSize = pcm.size * 2
            val riffSize = 36 + dataSize

            fos.write("RIFF".toByteArray())
            fos.write(intLE(riffSize))
            fos.write("WAVE".toByteArray())

            fos.write("fmt ".toByteArray())
            fos.write(intLE(16))           // Subchunk1Size
            fos.write(shortLE(1))          // PCM
            fos.write(shortLE(1))          // Mono
            fos.write(intLE(sampleRate))
            fos.write(intLE(byteRate))
            fos.write(shortLE(2))          // BlockAlign
            fos.write(shortLE(16))         // BitsPerSample

            fos.write("data".toByteArray())
            fos.write(intLE(dataSize))

            // PCM data
            val bb = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            for (s in pcm) bb.putShort(s)
            fos.write(bb.array())
        }
    }

    private fun intLE(v: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(v).array()

    private fun shortLE(v: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(v.toShort()).array()
}
