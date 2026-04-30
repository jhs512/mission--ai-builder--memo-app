package com.back.data

import com.back.model.Memo
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class MemoRepository {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val dataDir = File(System.getProperty("user.home"), ".memoapp")
    private val dataFile = File(dataDir, "memos.json")

    init {
        dataDir.mkdirs()
        if (!dataFile.exists()) dataFile.writeText("[]")
    }

    fun loadMemos(): List<Memo> = try {
        json.decodeFromString(dataFile.readText())
    } catch (e: Exception) {
        emptyList()
    }

    fun saveMemos(memos: List<Memo>) {
        dataFile.writeText(json.encodeToString(memos))
    }
}
