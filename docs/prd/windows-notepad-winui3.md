# PRD: WinUI 3 Windows Notepad App

## Problem Statement

Users need a lightweight Windows desktop text editor that behaves like Windows Notepad: fast to open, simple to understand, and reliable for editing plain UTF-8 text files. The app should support core file operations, keyboard shortcuts, find/replace, and a localized UI without adding rich document features that would make the product harder to use.

## Solution

Build a WinUI 3 desktop application for Windows that provides a Notepad-like plain text editing experience. The app will use MVVM so document state, file operations, settings, localization, and search behavior can be tested independently from the UI.

The first version will support UTF-8 text files, manual save, Korean and English UI language selection, keyboard shortcuts, unsaved-change protection, word wrap, zoom, a status bar, and an integrated find/replace panel.

## User Stories

1. As a user, I want to open the app and immediately see an empty document, so that I can start typing without setup.
2. As a user, I want to create a new document, so that I can replace the current document with a blank one.
3. As a user, I want to be warned before losing unsaved changes, so that I do not accidentally discard my work.
4. As a user, I want to open an existing UTF-8 text file, so that I can view or edit saved plain text.
5. As a user, I want to save the current file, so that my changes are written to disk.
6. As a user, I want to save a new document with a chosen file name and location, so that I can create a persistent text file.
7. As a user, I want to use Save As, so that I can save the current document to a different path.
8. As a user, I want the window title to show the current file name, so that I know which file I am editing.
9. As a user, I want the window title to show when there are unsaved changes, so that I know whether I need to save.
10. As a user, I want to use `Ctrl+S`, so that I can save quickly from the keyboard.
11. As a user, I want common editing shortcuts such as copy, paste, cut, undo, redo, and select all, so that the editor behaves like a normal Windows text editor.
12. As a user, I want to find text in the document, so that I can navigate long files quickly.
13. As a user, I want to find the next and previous match, so that I can move through search results.
14. As a user, I want to replace one match, so that I can make controlled edits.
15. As a user, I want to replace all matches, so that I can update repeated text efficiently.
16. As a user, I want to toggle word wrap, so that I can choose between horizontal scrolling and wrapped lines.
17. As a user, I want to zoom in and out, so that I can read text comfortably.
18. As a user, I want to reset zoom to the default level, so that I can return to a normal view.
19. As a user, I want to see line and column information, so that I can understand cursor position.
20. As a user, I want to switch the UI between Korean and English, so that I can use the app in my preferred language.
21. As a user, I want the selected language to persist after restart, so that I do not need to set it every time.
22. As a user, I want file errors to be shown clearly, so that I understand when opening or saving fails.

## Functional Requirements

### File

- New document
- Open UTF-8 text file
- Save
- Save As
- Exit
- Unsaved-change confirmation before New, Open, and Exit
- UTF-8 read and write only
- Error message when open fails
- Error message when save fails

### Edit

- Undo
- Redo
- Cut
- Copy
- Paste
- Delete
- Select all
- Insert current time/date

### Search

- Show and hide find/replace panel
- Find current query
- Find next match
- Find previous match
- Replace current match
- Replace all matches
- Show no-match state

### Format

- Toggle word wrap
- Choose font family
- Choose font size

### View

- Zoom in
- Zoom out
- Reset zoom
- Show or hide status bar
- Display current line and column in the status bar

### Language

- Korean UI
- English UI
- Language setting screen or menu
- Persist selected language
- Apply localized strings to menus, buttons, dialogs, status messages, and default document names

## Keyboard Shortcuts

- `Ctrl+N`: New
- `Ctrl+O`: Open
- `Ctrl+S`: Save
- `Ctrl+Shift+S`: Save As
- `Ctrl+Z`: Undo
- `Ctrl+Y`: Redo
- `Ctrl+X`: Cut
- `Ctrl+C`: Copy
- `Ctrl+V`: Paste
- `Delete`: Delete
- `Ctrl+A`: Select all
- `Ctrl+F`: Show find panel
- `F3`: Find next
- `Shift+F3`: Find previous
- `Ctrl+H`: Show replace panel
- `Ctrl+Plus`: Zoom in
- `Ctrl+Minus`: Zoom out
- `Ctrl+0`: Reset zoom

## UX Requirements

- The app should feel close to Windows Notepad while staying simple for a first implementation.
- The main layout should have a top menu bar, a large central text editor, an optional find/replace panel, and a bottom status bar.
- The find/replace UI should be an integrated panel instead of a separate dialog.
- The default new document title should be localized as `제목 없음` in Korean and `Untitled` in English.
- Unsaved changes should be visible in the window title with a leading or trailing `*`.
- Confirmation dialogs should offer Save, Do Not Save, and Cancel when unsaved changes may be lost.
- Error dialogs should be short, localized, and specific enough to explain the failed operation.

## Implementation Decisions

- Build the production app with WinUI 3 and Windows App SDK.
- Use MVVM as the primary presentation pattern.
- Treat the current Compose Desktop implementation as an earlier prototype, not the target architecture.
- Keep document state separate from WinUI controls.
- Keep file system operations in a dedicated service.
- Keep localization in resource files.
- Keep user settings in a dedicated settings service.
- Keep find/replace logic in a dedicated search service or document operation module.
- Use UTF-8 only for the first version.
- Use manual save only.
- Do not implement auto-save in the first version.
- Do not implement recent files in the first version.
- Do not implement printing in the first version.
- Do not implement rich text, images, markdown preview, or multiple tabs in the first version.

## Proposed Modules

- `DocumentState`: tracks content, file path, file name, dirty state, word wrap, zoom, and cursor position.
- `EditorViewModel`: coordinates document editing commands and exposes state to the view.
- `FileService`: opens and saves UTF-8 text files.
- `DialogService`: wraps file pickers, save pickers, confirmation dialogs, and error dialogs.
- `SearchService`: performs find, find next, find previous, replace, and replace all operations.
- `SettingsService`: persists language, word wrap, zoom, status bar visibility, font family, and font size.
- `LocalizationService`: resolves Korean and English UI strings.

## State Model

```csharp
public sealed class DocumentState
{
    public string Content { get; set; } = "";
    public string? FilePath { get; set; }
    public string FileName { get; set; } = "Untitled";
    public bool IsDirty { get; set; }
    public bool WordWrap { get; set; } = true;
    public double ZoomLevel { get; set; } = 1.0;
    public int CursorLine { get; set; } = 1;
    public int CursorColumn { get; set; } = 1;
}
```

## Testing Decisions

- Tests should verify externally visible behavior rather than UI implementation details.
- Unit test file reading and writing through `FileService`.
- Unit test dirty-state transitions in `EditorViewModel`.
- Unit test New, Open, Save, and Save As command behavior with fake services.
- Unit test unsaved-change confirmation paths: Save, Do Not Save, and Cancel.
- Unit test find next, find previous, replace current, and replace all behavior.
- Unit test language setting persistence.
- Unit test settings persistence for word wrap, zoom, status bar visibility, and font preferences.
- Add lightweight UI or integration tests later for menu commands and keyboard shortcuts once the WinUI shell exists.

## Out of Scope

- Auto-save
- Recent file list
- Printing
- Cloud sync
- Collaborative editing
- Rich text formatting
- Image insertion
- Table insertion
- Markdown preview
- Plugin system
- Multiple tabs
- Non-UTF-8 encoding selection

## Open Questions

- Should the first WinUI implementation replace the current Compose Desktop project entirely, or should it be created as a separate project inside the repository first?
- Should the default UI language be Korean or follow the Windows system language?
- Should settings changes apply immediately, or should some settings require app restart?
