package com.memo.app.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.TimeUnit

class DesktopTerminalSession : TerminalSession {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val isWindows = System.getProperty("os.name").lowercase().contains("win")

    private val _lines = MutableStateFlow<List<String>>(emptyList())
    override val lines: StateFlow<List<String>> = _lines.asStateFlow()

    private val _workingDirectory = MutableStateFlow(System.getProperty("user.home"))
    override val workingDirectory: StateFlow<String> = _workingDirectory.asStateFlow()

    override fun setInitialDirectory(path: String) {
        if (File(path).isDirectory) {
            _workingDirectory.value = path
            if (_lines.value.isEmpty()) {
                appendLine("# 터미널 준비됨. 명령어를 입력하세요.")
                appendLine("# 작업 디렉토리: $path")
            }
        }
    }

    override fun sendCommand(command: String) {
        // Tab 자동완성 후보 목록 출력 (UI에서 "\t" 접두어로 전달)
        if (command.startsWith("\t")) {
            appendLine(command.removePrefix("\t"))
            return
        }
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return
        appendLine("$ $trimmed")

        when {
            trimmed == "clear" || trimmed == "cls" -> {
                _lines.value = emptyList()
                return
            }
            trimmed.startsWith("cd ") || trimmed == "cd" -> {
                handleCd(trimmed)
                return
            }
        }

        scope.launch {
            try {
                val shell = if (isWindows) listOf("cmd.exe", "/c", trimmed)
                            else listOf("/bin/sh", "-c", trimmed)
                val process = ProcessBuilder(shell)
                    .directory(File(_workingDirectory.value))
                    .redirectErrorStream(true)
                    .start()
                val output = process.inputStream.bufferedReader().readText()
                process.waitFor(30, TimeUnit.SECONDS)
                val stripped = output.stripAnsi().trimEnd()
                if (stripped.isNotEmpty()) appendLine(stripped)
            } catch (e: Exception) {
                appendLine("오류: ${e.message}")
            }
        }
    }

    override fun complete(input: String): List<String> {
        val lastSpace = input.lastIndexOf(' ')
        val prefix = if (lastSpace >= 0) input.substring(lastSpace + 1) else input
        val cwd = File(_workingDirectory.value)

        val (parentDir, namePrefix) = if ('/' in prefix) {
            val slash = prefix.lastIndexOf('/')
            File(cwd, prefix.substring(0, slash + 1)) to prefix.substring(slash + 1)
        } else {
            cwd to prefix
        }

        return parentDir.listFiles()
            ?.filter { it.name.startsWith(namePrefix) }
            ?.map { if (it.isDirectory) it.name + "/" else it.name }
            ?.sorted()
            ?: emptyList()
    }

    override fun clear() {
        _lines.value = emptyList()
    }

    private fun handleCd(command: String) {
        val arg = command.removePrefix("cd").trim()
        val target = when {
            arg.isEmpty() -> File(System.getProperty("user.home"))
            arg.startsWith("~") -> File(System.getProperty("user.home") + arg.drop(1))
            else -> File(_workingDirectory.value).resolve(arg)
        }
        val canonical = runCatching { target.canonicalFile }.getOrNull()
        if (canonical != null && canonical.isDirectory) {
            _workingDirectory.value = canonical.path
        } else {
            appendLine("cd: $arg: No such file or directory")
        }
    }

    private fun appendLine(text: String) {
        _lines.value = _lines.value + text
    }
}

private val ansiEscape = Regex("\\[[0-9;]*[a-zA-Z]")
private fun String.stripAnsi(): String = ansiEscape.replace(this, "")
