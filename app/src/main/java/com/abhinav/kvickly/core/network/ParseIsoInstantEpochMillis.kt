package com.abhinav.kvickly.core.network

import java.time.Instant
import java.time.OffsetDateTime

internal fun parseIsoInstantEpochMillis(value: String?): Long? {
    val trimmed = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return runCatching { Instant.parse(trimmed).toEpochMilli() }
        .getOrElse {
            runCatching { OffsetDateTime.parse(trimmed).toInstant().toEpochMilli() }.getOrNull()
        }
}
