package com.example.snoredetector.ui.player

import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class PlayerState(
    val playingPath: String? = null
)

class AudioPlayer {
    private var mp: MediaPlayer? = null
    private val _state = MutableStateFlow(PlayerState())
    val state = _state.asStateFlow()

    fun play(path: String) {
        stop()
        val f = File(path)
        if (!f.exists()) return

        mp = MediaPlayer().apply {
            setDataSource(path)
            setOnCompletionListener { stop() }
            prepare()
            start()
        }
        _state.value = PlayerState(playingPath = path)
    }

    fun stop() {
        runCatching { mp?.stop() }
        runCatching { mp?.release() }
        mp = null
        _state.value = PlayerState(playingPath = null)
    }
}
