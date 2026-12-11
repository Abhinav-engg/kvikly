package com.abhinav.kvickly.core.session

internal fun parseSessionUserStatus(raw: String?): SessionUserStatus? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return SessionUserStatus.entries.firstOrNull { it.name == normalized }
}
