package com.abhinav.kvickly.core.network

internal fun parseRetryAfterSeconds(
    headerValue: String?,
    nowEpochSeconds: Long,
): Long? {
    val trimmed = headerValue?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val numericSeconds = trimmed.toLongOrNull()
    if (numericSeconds != null) {
        return numericSeconds.coerceAtLeast(NetworkConstants.MIN_RETRY_AFTER_SECONDS)
    }
    val targetEpochSeconds = parseHttpDateEpochSeconds(trimmed) ?: return null
    return (targetEpochSeconds - nowEpochSeconds).coerceAtLeast(NetworkConstants.MIN_RETRY_AFTER_SECONDS)
}
