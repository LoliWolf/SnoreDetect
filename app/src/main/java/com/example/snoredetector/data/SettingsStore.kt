package com.example.snoredetector.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("snore_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("mode")
        val SENS = floatPreferencesKey("sensitivity")
        val SAVE = booleanPreferencesKey("save_clips")
        val PRE = intPreferencesKey("pre_roll_sec")
        val POST = intPreferencesKey("post_roll_sec")
        val TH = floatPreferencesKey("tflite_threshold")
        val SR = intPreferencesKey("sample_rate")
    }

    val settingsFlow: Flow<DetectorSettings> = context.ds.data.map { p ->
        DetectorSettings(
            mode = runCatching { DetectionMode.valueOf(p[Keys.MODE] ?: DetectionMode.RULE.name) }
                .getOrElse { DetectionMode.RULE },
            sensitivity = p[Keys.SENS] ?: 0.55f,
            saveClips = p[Keys.SAVE] ?: true,
            preRollSec = p[Keys.PRE] ?: 2,
            postRollSec = p[Keys.POST] ?: 2,
            tfliteThreshold = p[Keys.TH] ?: 0.60f,
            sampleRate = p[Keys.SR] ?: 16000
        )
    }

    suspend fun updateMode(mode: DetectionMode) {
        context.ds.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun updateSensitivity(v: Float) {
        context.ds.edit { it[Keys.SENS] = v.coerceIn(0f, 1f) }
    }

    suspend fun updateSaveClips(v: Boolean) {
        context.ds.edit { it[Keys.SAVE] = v }
    }

    suspend fun updatePreRoll(sec: Int) {
        context.ds.edit { it[Keys.PRE] = sec.coerceIn(0, 10) }
    }

    suspend fun updatePostRoll(sec: Int) {
        context.ds.edit { it[Keys.POST] = sec.coerceIn(0, 10) }
    }

    suspend fun updateTfliteThreshold(v: Float) {
        context.ds.edit { it[Keys.TH] = v.coerceIn(0f, 1f) }
    }

    suspend fun updateSampleRate(sr: Int) {
        context.ds.edit { it[Keys.SR] = sr }
    }
}
