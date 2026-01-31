package com.example.snoredetector.detect

import android.content.Context
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TfliteClassifier(
    context: Context,
    private val threshold: Float
) : FrameScorer {

    private var interpreter: Interpreter? = null

    init {
        runCatching {
            val model = FileUtil.loadMappedFile(context, "snore_model.tflite")
            val opt = Interpreter.Options().apply { setNumThreads(2) }
            interpreter = Interpreter(model, opt)
        }
    }

    override fun score(frame: ShortArray, features: FrameFeatures): Double {
        // 这里不直接用 frame（通常 frame 太短）
        // 真正使用时：服务里会给它喂“1秒窗口”的数据（见 SnoreService）
        // 所以这里返回 0，避免误用
        return 0.0
    }

    fun scoreWindow1s(window: FloatArray): Double {
        val itp = interpreter ?: return 0.0

        // 输入：float32 [1,16000]
        val input = ByteBuffer.allocateDirect(4 * window.size).order(ByteOrder.nativeOrder())
        for (v in window) input.putFloat(v)
        input.rewind()

        val output = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder())
        itp.run(input, output)
        output.rewind()
        val p = output.float.toDouble()
        return p.coerceIn(0.0, 1.0)
    }

    fun isAvailable(): Boolean = interpreter != null

    override fun close() {
        interpreter?.close()
        interpreter = null
    }
}
