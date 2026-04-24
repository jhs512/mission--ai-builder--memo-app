package com.back

import com.back.ui.components.OGData
import java.net.HttpURLConnection
import java.net.URL

suspend fun fetchOGData(rawUrl: String): OGData? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    runCatching {
        val conn = URL(rawUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 5_000
        conn.readTimeout    = 5_000
        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
        conn.instanceFollowRedirects = true
        if (conn.responseCode !in 200..299) return@withContext null
        val html  = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val title = ogMeta(html, "og:title") ?: htmlTitle(html)
        val desc  = ogMeta(html, "og:description")
        OGData(
            title       = title?.take(120)?.trim() ?: rawUrl,
            description = desc?.take(200)?.trim(),
            url         = rawUrl,
        )
    }.getOrNull()
}

private fun ogMeta(html: String, property: String): String? {
    val patterns = listOf(
        Regex("""<meta[^>]+property=["']$property["'][^>]+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE),
        Regex("""<meta[^>]+content=["']([^"']+)["'][^>]+property=["']$property["']""", RegexOption.IGNORE_CASE),
    )
    for (p in patterns) p.find(html)?.groupValues?.get(1)?.let { return it }
    return null
}

private fun htmlTitle(html: String): String? =
    Regex("""<title[^>]*>([^<]+)</title>""", RegexOption.IGNORE_CASE)
        .find(html)?.groupValues?.get(1)?.trim()
