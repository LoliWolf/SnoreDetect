package com.example.snoredetector.service

import android.Manifest
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.example.snoredetector.SnoreApp
import com.example.snoredetector.audio.*
import com.example.snoredetector.data.DetectionMode
import com.example.snoredetector.data.db.SnoreEventEntity
import com.example.snoredetector.detect.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.io.File
import kotlin.math.max

class SnoreService : Service() {

    companion object {
        const val ACTION_START = "snore.START"
        const val ACTION_STOP = "snore.STOP"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var job: Job? = null
    private var sessionId: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startWork()
            ACTION_STOP -> stopWork()
        }
        return START_NOT_STICKY
    }

    private fun startWork() {
        if (job != null) return

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            stopSelf()
            return
        }

        Notif.ensureChannel(this)
        val n = Notif.buildRunning(this, "正在监听…")
        startForegroundCompat(n)

        val app = application as SnoreApp
        val repo = app.graph.repo
        val settingsStore = app.graph.settingsStore

        job = scope.launch {
            val settings = settingsStore.settingsFlow.first()

            val sampleRate = settings.sampleRate
            val frameSize = 1024
            val src = AudioSource(sampleRate, frameSize)

            if (!src.start()) {
                stopWork()
                return@launch
            }

            val now = System.currentTimeMillis()
            sessionId = repo.ensureNewSession(now)

            val extractor = FeatureExtractor(sampleRate)
            val scorer: FrameScorer
            val tflite = TfliteClassifier(this@SnoreService, settings.tfliteThreshold)
            val useTflite = (settings.mode == DetectionMode.TFLITE) && tflite.isAvailable()

            scorer = if (useTflite) tflite else RuleScorer(settings.sensitivity)

            val segmenter = Segmenter(sampleRate, frameSize, settings.sensitivity)

            val ringSec = max(10, settings.preRollSec + settings.postRollSec + 3)
            val ring = PcmRingBuffer(ringSec * sampleRate)

            val clipRecorder = ClipRecorder(
                sampleRate = sampleRate,
                preRollSec = settings.preRollSec,
                postRollSec = settings.postRollSec
            )

            val clipsDir = File(getExternalFilesDir(null), "snore_clips").apply { mkdirs() }

            val frame = ShortArray(frameSize)
            var peakLowForCurrent = 0.0

            while (isActive) {
                val r = src.readFrame(frame)
                if (r <= 0) continue

                val nowMs = System.currentTimeMillis()

                // 写入环形缓冲（用于 pre-roll）
                ring.write(frame)

                val feats = extractor.extract(frame)

                // 分数：规则 or TFLite
                val score = if (useTflite) {
                    // 取 1 秒窗口给模型
                    val win = ring.snapshotLast(sampleRate) // 1s
                    val floats = FloatArray(win.size) { i -> win[i] / 32768.0f }
                    (tflite.scoreWindow1s(floats))
                } else {
                    scorer.score(frame, feats)
                }

                peakLowForCurrent = max(peakLowForCurrent, feats.lowRms)

                val (started, ended) = segmenter.update(score, feats.lowRms, nowMs)

                if (started) {
                    peakLowForCurrent = feats.lowRms
                    if (settings.saveClips) {
                        val pre = ring.snapshotLast(settings.preRollSec * sampleRate)
                        clipRecorder.onSnoreStart(preRoll = pre, startMs = nowMs)
                    }
                }

                // 收集音频（事件期间 + post-roll）
                if (settings.saveClips) {
                    clipRecorder.onFrame(frame)
                }

                if (ended != null) {
                    if (settings.saveClips) {
                        clipRecorder.onSnoreEnd(ended.endMs)
                    } else {
                        // 不保存片段，也要入库
                        repo.insertEvent(
                            SnoreEventEntity(
                                sessionId = sessionId,
                                startTimeMs = ended.startMs,
                                endTimeMs = ended.endMs,
                                durationMs = ended.durationMs,
                                peakLowRms = ended.peakLowRms,
                                score = ended.peakScore,
                                audioPath = null
                            )
                        )
                    }
                }

                // 如果 post-roll 收集完了，就写 WAV 并入库（IO 线程）
                val payload = if (settings.saveClips) clipRecorder.finishIfReady() else null
                if (payload != null) {
                    val fileName = "snore_${payload.startMs}_${payload.endMs}.wav"
                    val out = File(clipsDir, fileName)

                    val start = payload.startMs
                    val end = payload.endMs
                    val pcm = payload.pcm
                    val peakLow = peakLowForCurrent

                    scope.launch(Dispatchers.IO) {
                        runCatching {
                            WavWriter.write16BitMono(out, pcm, sampleRate)
                        }
                        repo.insertEvent(
                            SnoreEventEntity(
                                sessionId = sessionId,
                                startTimeMs = start,
                                endTimeMs = end,
                                durationMs = end - start,
                                peakLowRms = peakLow,
                                score = null,           // 你也可以存 peakScore（这里简化）
                                audioPath = out.absolutePath
                            )
                        )
                    }
                }
            }

            // stop
            scorer.close()
            src.stop()
        }
    }

    private fun stopWork() {
        job?.cancel()
        job = null

        val app = application as SnoreApp
        val repo = app.graph.repo
        val sid = sessionId
        if (sid != 0L) {
            scope.launch(Dispatchers.IO) {
                repo.endSession(sid, System.currentTimeMillis())
            }
        }

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopWork()
        scope.cancel()
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                Notif.NOTIF_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(Notif.NOTIF_ID, notification)
        }
    }
}
