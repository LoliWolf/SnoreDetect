package com.example.snoredetector.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.snoredetector.AppGraph
import com.example.snoredetector.data.db.SnoreEventEntity
import com.example.snoredetector.ui.player.AudioPlayer
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EventsScreen(
    modifier: Modifier,
    graph: AppGraph,
    player: AudioPlayer
) {
    var events by remember { mutableStateOf<List<SnoreEventEntity>>(emptyList()) }
    val playerState by player.state.collectAsState()

    LaunchedEffect(Unit) {
        graph.repo.latestEventsFlow(200).collectLatest { events = it }
    }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("事件列表", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.fillMaxSize()) {
            items(events) { e ->
                Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${fmt(e.startTimeMs)} → ${fmt(e.endTimeMs)}")
                        Text("持续：${e.durationMs}ms | peakLowRms=${"%.4f".format(e.peakLowRms)}")

                        if (e.audioPath != null) {
                            val isPlaying = playerState.playingPath == e.audioPath
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = {
                                    if (isPlaying) player.stop() else player.play(e.audioPath)
                                }) {
                                    Text(if (isPlaying) "停止回放" else "回放片段")
                                }
                                OutlinedButton(onClick = { /* 你可加分享 */ }) {
                                    Text("（可扩展：分享）")
                                }
                            }
                        } else {
                            Spacer(Modifier.height(6.dp))
                            Text("未保存音频片段（可在设置开启）", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

private fun fmt(ms: Long): String =
    SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()).format(Date(ms))
