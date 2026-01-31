package com.example.snoredetector.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object Notif {
    const val CHANNEL_ID = "snore_detect"
    const val NOTIF_ID = 1001

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        mgr.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "鼾声检测", NotificationManager.IMPORTANCE_LOW)
        )
    }

    fun buildRunning(ctx: Context, content: String): Notification {
        val stop = Intent(ctx, SnoreService::class.java).apply { action = SnoreService.ACTION_STOP }
        val pi = PendingIntent.getService(
            ctx,
            1,
            stop,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("鼾声检测运行中")
            .setContentText(content)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "停止", pi)
            .build()
    }
}
