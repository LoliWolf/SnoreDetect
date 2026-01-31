package com.example.snoredetector.ui

sealed class Dest(val route: String, val title: String) {
    data object Home : Dest("home", "首页")
    data object Events : Dest("events", "事件")
    data object Charts : Dest("charts", "图表")
    data object Settings : Dest("settings", "设置")
}
