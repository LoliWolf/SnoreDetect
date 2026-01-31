package com.example.snoredetector.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.snoredetector.AppGraph
import com.example.snoredetector.data.db.SleepSessionEntity
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    modifier: Modifier,
    graph: AppGraph,
    onRequestPermissions: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    val ctx = LocalContext.current
    var latestSession by remember { mutableStateOf<SleepSessionEntity?>(null) }

    LaunchedEffect(Unit) {
        graph.repo.latestSessionFlow().collectLatest { latestSession = it }
    }

    val audioGranted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("鼾声检测", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("隐私提示：默认仅本地处理。是否保存“鼾声片段”可在设置中关闭。")
                Text("启动后会显示前台服务通知。")
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = {
                if (!audioGranted) onRequestPermissions()
                else onStart()
            }) { Text("开始检测") }

            OutlinedButton(onClick = { onStop() }) { Text("停止") }
        }

        Spacer(Modifier.height(12.dp))

        Text("麦克风权限：${if (audioGranted) "已授予" else "未授予"}")

        Spacer(Modifier.height(12.dp))
        Divider()
        Spacer(Modifier.height(12.dp))

        Text("最近一次会话：")
        if (latestSession == null) {
            Text("暂无")
        } else {
            Text("开始：${fmt(latestSession!!.startTimeMs)}")
            Text("结束：${latestSession!!.endTimeMs?.let { fmt(it) } ?: "进行中"}")
            Text("SessionId：${latestSession!!.id}")
        }
    }
}

private fun fmt(ms: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(ms))
