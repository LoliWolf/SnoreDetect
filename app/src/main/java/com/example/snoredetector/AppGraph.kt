package com.example.snoredetector

import android.content.Context
import com.example.snoredetector.data.SettingsStore
import com.example.snoredetector.data.db.SnoreDatabase
import com.example.snoredetector.data.db.SnoreRepository

class AppGraph(appContext: Context) {
    private val context = appContext.applicationContext

    val settingsStore = SettingsStore(context)
    val db = SnoreDatabase.build(context)
    val repo = SnoreRepository(db.dao())
}
