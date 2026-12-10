package com.abhinav.kvickly.core.network

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

internal fun parseHttpDateEpochSeconds(headerValue: String?): Long? {
    val trimmed = headerValue?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return runCatching {
        ZonedDateTime.parse(trimmed, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().epochSecond
    }.getOrNull()
}
