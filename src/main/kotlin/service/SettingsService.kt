package service

import java.util.prefs.Preferences

object SettingsService {
    private val prefs = Preferences.userRoot().node("com/memoapp/winnotepad")

    var language: String
        get() = prefs.get("language", "ko-KR")
        set(v) = prefs.put("language", v)

    var wordWrap: Boolean
        get() = prefs.getBoolean("wordWrap", true)
        set(v) = prefs.putBoolean("wordWrap", v)

    var zoomLevel: Float
        get() = prefs.getFloat("zoomLevel", 1.0f)
        set(v) = prefs.putFloat("zoomLevel", v)

    var showStatusBar: Boolean
        get() = prefs.getBoolean("showStatusBar", true)
        set(v) = prefs.putBoolean("showStatusBar", v)

    var fontFamily: String
        get() = prefs.get("fontFamily", "Monospace")
        set(v) = prefs.put("fontFamily", v)

    var fontSize: Float
        get() = prefs.getFloat("fontSize", 14f)
        set(v) = prefs.putFloat("fontSize", v)

    val defaultMemoDirectory: String
        get() = System.getProperty("user.home") + "/Documents/메모장"

    var memoDirectory: String
        get() = prefs.get("memoDirectory", defaultMemoDirectory)
        set(v) = prefs.put("memoDirectory", v)

    var showSidebar: Boolean
        get() = prefs.getBoolean("showSidebar", true)
        set(v) = prefs.putBoolean("showSidebar", v)

    var showMinimap: Boolean
        get() = prefs.getBoolean("showMinimap", true)
        set(v) = prefs.putBoolean("showMinimap", v)
}
