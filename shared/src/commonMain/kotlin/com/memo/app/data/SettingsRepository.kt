package com.memo.app.data

import com.memo.app.domain.AppSettings

interface SettingsRepository {
    suspend fun getSettings(): AppSettings
    suspend fun saveSettings(settings: AppSettings)
}
