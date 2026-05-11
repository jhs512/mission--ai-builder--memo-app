package com.memo.app.data

import kotlinx.coroutines.flow.StateFlow

interface TerminalSession {
    val lines: StateFlow<List<String>>
    val workingDirectory: StateFlow<String>
    fun setInitialDirectory(path: String)
    fun sendCommand(command: String)
    fun complete(input: String): List<String>
    fun showCompletions(completions: List<String>)
    fun clear()
}
