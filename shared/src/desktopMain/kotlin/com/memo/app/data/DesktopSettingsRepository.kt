package com.memo.app.data

import com.memo.app.domain.AppSettings
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.Path.Companion.toPath

class DesktopSettingsRepository : SettingsRepository {
    private val fs = FileSystem.SYSTEM
    private val configDir = "${System.getProperty("user.home")}/.config/mymemoapp".toPath()
    private val settingsFile = configDir / "settings.json"
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    override suspend fun getSettings(): AppSettings {
        if (!fs.exists(settingsFile)) return AppSettings()
        return try {
            val content = fs.read(settingsFile) { readUtf8() }
            json.decodeFromString(content)
        } catch (_: Exception) {
            AppSettings()
        }
    }

    override suspend fun saveSettings(settings: AppSettings) {
        fs.createDirectories(configDir)
        fs.write(settingsFile) {
            writeUtf8(json.encodeToString(settings))
        }
    }
}
