package com.memo.app.domain

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val vaultPath: String? = null,
)
