package com.back

import java.net.URL

fun fetchLocation(): String? = runCatching {
    val json = URL("http://ip-api.com/json/?fields=city,regionName,country").readText()
    val city    = jsonField(json, "city")
    val region  = jsonField(json, "regionName")
    val country = jsonField(json, "country")
    val parts   = listOfNotNull(city, region?.takeIf { it != city }, country)
    if (parts.isEmpty()) null else "📍 ${parts.joinToString(", ")}"
}.getOrNull()

private fun jsonField(json: String, key: String): String? =
    Regex(""""$key"\s*:\s*"([^"]+)"""").find(json)?.groupValues?.get(1)
