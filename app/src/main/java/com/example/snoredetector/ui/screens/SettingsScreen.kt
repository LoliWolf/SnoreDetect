package com.example.snoredetector.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.snoredetector.AppGraph
import com.example.snoredetector.data.DetectionMode
import com.example.snoredetector.data.DetectorSettings
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier,
    graph: AppGraph
) {
    val scope = rememberCoroutineScope()
    var s by remember { mutableStateOf(DetectorSettings()) }

    LaunchedEffect(Unit) {
        graph.settingsStore.settingsFlow.collect { s = it }
    }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("设置", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Text("检测模式")
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = s.mode == DetectionMode.RULE,
                onClick = { scope.launch { graph.settingsStore.updateMode(DetectionMode.RULE) } },
                label = { Text("规则") }
            )
            FilterChip(
                selected = s.mode == DetectionMode.TFLITE,
                onClick = { scope.launch { graph.settingsStore.updateMode(DetectionMode.TFLITE) } },
                label = { Text("TFLite") }
            )
        }

        Spacer(Modifier.height(16.dp))

        Text("灵敏度：${"%.2f".format(s.sensitivity)}")
        Slider(
            value = s.sensitivity,
            onValueChange = { v -> scope.launch { graph.settingsStore.updateSensitivity(v) } }
        )

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("保存鼾声片段（WAV）", Modifier.weight(1f))
            Switch(
                checked = s.saveClips,
                onCheckedChange = { v -> scope.launch { graph.settingsStore.updateSaveClips(v) } }
            )
        }

        Spacer(Modifier.height(16.dp))

        Text("前置缓冲 pre-roll：${s.preRollSec}s")
        Slider(
            value = s.preRollSec.toFloat(),
            valueRange = 0f..6f,
            steps = 5,
            onValueChange = { v -> scope.launch { graph.settingsStore.updatePreRoll(v.toInt()) } }
        )

        Text("后置缓冲 post-roll：${s.postRollSec}s")
        Slider(
            value = s.postRollSec.toFloat(),
            valueRange = 0f..6f,
            steps = 5,
            onValueChange = { v -> scope.launch { graph.settingsStore.updatePostRoll(v.toInt()) } }
        )

        Spacer(Modifier.height(16.dp))

        Text("TFLite 阈值：${"%.2f".format(s.tfliteThreshold)}")
        Slider(
            value = s.tfliteThreshold,
            onValueChange = { v -> scope.launch { graph.settingsStore.updateTfliteThreshold(v) } }
        )

        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(12.dp))

        Text("提示：TFLite 模型文件放到 assets/snore_model.tflite。没有模型会自动无法启用。")
        Text("提示：如果误报多，降低灵敏度或切换到 TFLite。")
    }
}
