package com.abhinav.kvickly.core.session

internal fun parseSessionUserRole(raw: String?): SessionUserRole? {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return SessionUserRole.entries.firstOrNull { it.name == normalized }
}
