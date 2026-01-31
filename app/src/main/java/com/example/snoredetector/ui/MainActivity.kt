package com.example.snoredetector.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.*
import com.example.snoredetector.SnoreApp
import com.example.snoredetector.service.SnoreService
import com.example.snoredetector.ui.screens.*
import com.example.snoredetector.ui.player.AudioPlayer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SnoreRoot() }
    }
}

@Composable
private fun SnoreRoot() {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as SnoreApp
    val nav = rememberNavController()
    val player = remember { AudioPlayer() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* 结果在 HomeScreen 里处理也行，这里简单忽略 */ }

    fun requestBasicPermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms += Manifest.permission.POST_NOTIFICATIONS
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val current = nav.currentBackStackEntryAsState().value?.destination?.route
                    listOf(Dest.Home, Dest.Events, Dest.Charts, Dest.Settings).forEach { d ->
                        NavigationBarItem(
                            selected = current == d.route,
                            onClick = { nav.navigate(d.route) { launchSingleTop = true } },
                            label = { Text(d.title) },
                            icon = {}
                        )
                    }
                }
            }
        ) { pad ->
            NavHost(
                navController = nav,
                startDestination = Dest.Home.route
            ) {
                composable(Dest.Home.route) {
                    HomeScreen(
                        modifier = androidx.compose.ui.Modifier.padding(pad),
                        graph = app.graph,
                        onRequestPermissions = { requestBasicPermissions() },
                        onStart = {
                            val i = Intent(ctx, SnoreService::class.java).apply { action = SnoreService.ACTION_START }
                            ContextCompat.startForegroundService(ctx, i)
                        },
                        onStop = {
                            val i = Intent(ctx, SnoreService::class.java).apply { action = SnoreService.ACTION_STOP }
                            ctx.startService(i)
                        }
                    )
                }
                composable(Dest.Events.route) {
                    EventsScreen(
                        modifier = androidx.compose.ui.Modifier.padding(pad),
                        graph = app.graph,
                        player = player
                    )
                }
                composable(Dest.Charts.route) {
                    ChartsScreen(
                        modifier = androidx.compose.ui.Modifier.padding(pad),
                        graph = app.graph
                    )
                }
                composable(Dest.Settings.route) {
                    SettingsScreen(
                        modifier = androidx.compose.ui.Modifier.padding(pad),
                        graph = app.graph
                    )
                }
            }
        }
    }
}
