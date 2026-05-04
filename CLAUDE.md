# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Run the desktop app
.\gradlew.bat :composeApp:run          # Windows

# Run tests
.\gradlew.bat :composeApp:desktopTest

# Build Windows MSI installer (requires WiX Toolset 3.x on PATH)
.\gradlew.bat :composeApp:packageMsi
# Output: composeApp/build/compose/binaries/main/msi/

# Clean build (necessary after Gradle source-set changes)
.\gradlew.bat clean
```

## Architecture

KMP Compose Desktop notepad for Windows. Single `jvm("desktop")` Gradle target — this creates the `desktopMain`/`desktopTest` source sets (not `jvmMain`/`jvmTest`).

**Stack:** Kotlin 2.3.20, Compose Multiplatform 1.10.3, Material3, AndroidX Lifecycle, Kotlinx-Coroutines (Swing dispatcher).

### Source sets

```
composeApp/src/
├── commonMain/kotlin/com/bum/
│   ├── AppState.kt          — state holder + FileOperations interface + ConfirmResult enum
│   ├── App.kt               — root composable + handleNew/handleOpen/performSave/performSaveAs
│   ├── EditorPanel.kt       — BasicTextField with TextFieldState + keyboard shortcut handling
│   └── FindReplacePanel.kt  — find/replace overlay panel at bottom of editor
└── desktopMain/kotlin/com/bum/
    ├── FileOperations.kt    — DesktopFileOperations: java.awt.FileDialog + javax.swing.JOptionPane
    └── main.kt              — application entry, Window, MenuBar, DisposableEffect close handler
```

### Key design points

- **Undo/Redo**: `TextFieldState.undoState.undo()/redo()` — built-in, synchronous, safe to call from event handlers.
- **Text mutation**: `TextFieldState.edit { }` and `setTextAndPlaceCursorAtEnd()` are both non-suspend.
- **isModified tracking**: `snapshotFlow { textState.text.toString() }.drop(1)` in `LaunchedEffect`. Use `state.suppressModified = true` around programmatic text loads to prevent false dirty-flag.
- **File dialogs**: `java.awt.FileDialog` (native Windows picker). Frame reference obtained via `LocalWindow.current` inside `Window {}`.
- **Close confirmation**: `DisposableEffect` adds a `WindowAdapter` with `JFrame.DO_NOTHING_ON_CLOSE` to handle the X button correctly.
- **MenuBar shortcuts**: Intercepted at OS level before `onKeyEvent` — no duplicate handling. Ctrl+F/H/Escape are handled in `EditorPanel.onKeyEvent` for editor focus.

### Dependency catalog

`gradle/libs.versions.toml` — all versions centralized here. Key versions: Kotlin 2.3.20, CMP 1.10.3, Material3 1.10.0-alpha05.
