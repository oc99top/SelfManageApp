package com.selfmanageapp.meditation

import android.content.Context
import com.google.gson.Gson
import java.io.File

class MeditationManager(private val context: Context) {
    private val settingsFile = File(context.filesDir, "meditation_settings.json")
    private val gson = Gson()
    private var settings = MeditationSettings()

    init {
        loadSettings()
    }

    fun getSettings(): MeditationSettings {
        return settings
    }

    fun saveSettings(newSettings: MeditationSettings) {
        settings = newSettings
        val json = gson.toJson(settings)
        settingsFile.writeText(json)
    }

    private fun loadSettings() {
        if (settingsFile.exists()) {
            val json = settingsFile.readText()
            settings = gson.fromJson(json, MeditationSettings::class.java) ?: MeditationSettings()
        }
    }

    data class MeditationSettings(
        var password: String = "",
        var duration: Int = 10, // 分钟
        var backgroundImagePath: String? = null,
        var isOpenPort: Boolean = false,
        var port: Int = 8080,
        var remotePassword: String = ""
    )
}