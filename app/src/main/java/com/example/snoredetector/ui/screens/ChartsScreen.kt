package com.example.snoredetector.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.snoredetector.AppGraph
import com.example.snoredetector.data.db.DayStat
import com.example.snoredetector.data.db.HourStat
import kotlinx.coroutines.flow.collectLatest
import java.util.concurrent.TimeUnit

@Composable
fun ChartsScreen(
    modifier: Modifier,
    graph: AppGraph
) {
    var latestSessionId by remember { mutableStateOf<Long?>(null) }
    var hourStats by remember { mutableStateOf<List<HourStat>>(emptyList()) }
    var dayStats by remember { mutableStateOf<List<DayStat>>(emptyList()) }

    LaunchedEffect(Unit) {
        graph.repo.latestSessionFlow().collectLatest { s ->
            latestSessionId = s?.id
        }
    }

    LaunchedEffect(latestSessionId) {
        val sid = latestSessionId ?: return@LaunchedEffect
        graph.repo.hourStatsForSessionFlow(sid).collectLatest { hourStats = it }
    }

    LaunchedEffect(Unit) {
        val now = System.currentTimeMillis()
        val from = now - TimeUnit.DAYS.toMillis(6)
        graph.repo.dayStatsBetweenFlow(from, now).collectLatest { dayStats = it }
    }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("图表", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Text("本次会话按小时分布")
        Spacer(Modifier.height(8.dp))
        BarChart(hourStats.map { it.hour.toString() to it.count }, Modifier.height(160.dp).fillMaxWidth())

        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(16.dp))

        Text("近7天趋势（按天次数）")
        Spacer(Modifier.height(8.dp))
        BarChart(dayStats.map { it.date.substring(5) to it.count }, Modifier.height(160.dp).fillMaxWidth())
    }
}

@Composable
private fun BarChart(
    data: List<Pair<String, Int>>,
    modifier: Modifier
) {
    val maxV = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Canvas(modifier) {
        if (data.isEmpty()) return@Canvas
        val w = size.width
        val h = size.height
        val barW = w / data.size
        for ((i, pair) in data.withIndex()) {
            val v = pair.second
            val bh = (v.toFloat() / maxV) * (h * 0.9f)
            val x = i * barW + barW * 0.15f
            drawLine(
                color = Color.Blue,
                start = Offset(x, h),
                end = Offset(x, h - bh),
                strokeWidth = barW * 0.5f
            )
        }
    }
}
