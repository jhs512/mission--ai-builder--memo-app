package com.bum

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NotepadStateTest {

    private val noPrefs = object : PreferencesManager {
        override fun loadRecentFiles() = emptyList<Pair<String, String>>()
        override fun saveRecentFiles(files: List<Pair<String, String>>) {}
        override fun loadFontSize() = 15f
        override fun saveFontSize(size: Float) {}
        override fun loadWordWrap() = true
        override fun saveWordWrap(value: Boolean) {}
        override fun loadDarkTheme() = false
        override fun saveDarkTheme(value: Boolean) {}
    }

    private fun fakeOps(
        openResult: Triple<String, String, String>? = null,
        readResult: String? = null,
        saveResult: Boolean = true,
        saveAsResult: Pair<String, String>? = null,
        confirmResult: ConfirmResult = ConfirmResult.DISCARD,
    ) = object : FileOperations {
        override fun openFile() = openResult
        override fun readFile(path: String) = readResult
        override fun saveFile(path: String, content: String) = saveResult
        override fun saveFileAs(content: String) = saveAsResult
        override fun confirmUnsaved(filename: String) = confirmResult
    }

    private fun state(ops: FileOperations = fakeOps()) = AppState(ops, noPrefs)

    @Test
    fun `initial state has Untitled filename and is not modified`() {
        val s = state()
        assertEquals("Untitled", s.currentFileName)
        assertFalse(s.isModified)
        assertNull(s.currentFilePath)
    }

    @Test
    fun `windowTitle prepends asterisk when isModified is true`() {
        val s = state()
        s.isModified = true
        assertTrue(s.windowTitle.startsWith("*"))
    }

    @Test
    fun `windowTitle has no asterisk when not modified`() {
        val s = state()
        assertFalse(s.windowTitle.startsWith("*"))
    }

    @Test
    fun `performSave with valid path clears isModified`() {
        val s = state(fakeOps(saveResult = true))
        s.currentFilePath = "/some/path.txt"
        s.isModified = true
        performSave(s)
        assertFalse(s.isModified)
    }

    @Test
    fun `performSave when saveFile fails keeps isModified`() {
        val s = state(fakeOps(saveResult = false))
        s.currentFilePath = "/some/path.txt"
        s.isModified = true
        performSave(s)
        assertTrue(s.isModified)
    }

    @Test
    fun `performSaveAs when cancelled does not change state`() {
        val s = state(fakeOps(saveAsResult = null))
        s.currentFilePath = "/original.txt"
        s.currentFileName = "original.txt"
        s.isModified = true
        performSaveAs(s)
        assertEquals("/original.txt", s.currentFilePath)
        assertTrue(s.isModified)
    }

    @Test
    fun `performSaveAs updates path and clears isModified on success`() {
        val s = state(fakeOps(saveAsResult = Pair("/new/file.txt", "file.txt")))
        s.isModified = true
        performSaveAs(s)
        assertEquals("/new/file.txt", s.currentFilePath)
        assertEquals("file.txt", s.currentFileName)
        assertFalse(s.isModified)
    }

    @Test
    fun `handleNew with CANCEL keeps existing state`() {
        val s = state(fakeOps(confirmResult = ConfirmResult.CANCEL))
        s.currentFileName = "draft.txt"
        s.isModified = true
        handleNew(s)
        assertEquals("draft.txt", s.currentFileName)
        assertTrue(s.isModified)
    }

    @Test
    fun `handleNew with DISCARD resets state`() {
        val s = state(fakeOps(confirmResult = ConfirmResult.DISCARD))
        s.currentFilePath = "/some.txt"
        s.currentFileName = "some.txt"
        s.isModified = true
        handleNew(s)
        assertNull(s.currentFilePath)
        assertEquals("Untitled", s.currentFileName)
        assertFalse(s.isModified)
    }

    @Test
    fun `handleOpen with CANCEL does not open file`() {
        var openCalled = false
        val ops = object : FileOperations {
            override fun openFile(): Triple<String, String, String>? { openCalled = true; return null }
            override fun readFile(path: String) = null
            override fun saveFile(path: String, content: String) = true
            override fun saveFileAs(content: String) = null
            override fun confirmUnsaved(filename: String) = ConfirmResult.CANCEL
        }
        val s = AppState(ops, noPrefs)
        s.isModified = true
        handleOpen(s)
        assertFalse(openCalled)
    }

    @Test
    fun `handleOpen populates fileName and clears isModified`() {
        val s = state(fakeOps(openResult = Triple("/docs/note.txt", "note.txt", "hello")))
        handleOpen(s)
        assertEquals("note.txt", s.currentFileName)
        assertEquals("/docs/note.txt", s.currentFilePath)
        assertFalse(s.isModified)
    }

    @Test
    fun `addRecentFile keeps at most 5 entries`() {
        val s = state()
        repeat(7) { i -> s.addRecentFile("/path/file$i.txt", "file$i.txt") }
        assertEquals(5, s.recentFiles.size)
    }

    @Test
    fun `addRecentFile moves existing path to front`() {
        val s = state()
        s.addRecentFile("/a.txt", "a.txt")
        s.addRecentFile("/b.txt", "b.txt")
        s.addRecentFile("/a.txt", "a.txt")
        assertEquals("/a.txt", s.recentFiles.first().first)
        assertEquals(2, s.recentFiles.size)
    }

    @Test
    fun `increaseFontSize clamps at 72`() {
        val s = state()
        s.fontSize = 70f
        s.increaseFontSize()
        s.increaseFontSize()
        assertEquals(72f, s.fontSize)
    }

    @Test
    fun `decreaseFontSize clamps at 8`() {
        val s = state()
        s.fontSize = 9f
        s.decreaseFontSize()
        s.decreaseFontSize()
        assertEquals(8f, s.fontSize)
    }

    @Test
    fun `toggleWordWrap inverts wordWrap`() {
        val s = state()
        val initial = s.wordWrap
        s.toggleWordWrap()
        assertEquals(!initial, s.wordWrap)
    }

    @Test
    fun `toggleDarkTheme inverts isDarkTheme`() {
        val s = state()
        val initial = s.isDarkTheme
        s.toggleDarkTheme()
        assertEquals(!initial, s.isDarkTheme)
    }

    @Test
    fun `resetFontSize returns to 15`() {
        val s = state()
        s.fontSize = 30f
        s.resetFontSize()
        assertEquals(15f, s.fontSize)
    }
}
