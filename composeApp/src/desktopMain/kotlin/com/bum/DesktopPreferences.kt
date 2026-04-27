package com.bum

import java.util.prefs.Preferences

class DesktopPreferencesManager : PreferencesManager {
    private val prefs = Preferences.userRoot().node("com/bum/memoappai")

    override fun loadRecentFiles(): List<Pair<String, String>> {
        val data = prefs.get("recentFiles", "").ifEmpty { return emptyList() }
        return data.split("|").mapNotNull { entry ->
            val idx = entry.indexOf(":::")
            if (idx < 0) null else Pair(entry.substring(0, idx), entry.substring(idx + 3))
        }
    }

    override fun saveRecentFiles(files: List<Pair<String, String>>) {
        prefs.put("recentFiles", files.joinToString("|") { "${it.first}:::${it.second}" })
    }

    override fun loadFontSize(): Float = prefs.getFloat("fontSize", 15f)
    override fun saveFontSize(size: Float) { prefs.putFloat("fontSize", size) }

    override fun loadWordWrap(): Boolean = prefs.getBoolean("wordWrap", true)
    override fun saveWordWrap(value: Boolean) { prefs.putBoolean("wordWrap", value) }

    override fun loadDarkTheme(): Boolean = prefs.getBoolean("darkTheme", false)
    override fun saveDarkTheme(value: Boolean) { prefs.putBoolean("darkTheme", value) }

    override fun loadMinimap(): Boolean = prefs.getBoolean("minimap", true)
    override fun saveMinimap(value: Boolean) { prefs.putBoolean("minimap", value) }
}
