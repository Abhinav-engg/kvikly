package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.WorkerConstants
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val displayDateFormatter = DateTimeFormatter.ofPattern(WorkerConstants.DATE_DISPLAY_PATTERN)

fun formatDisplayDate(isoDate: String): String {
    val trimmed = isoDate.trim()
    if (trimmed.isEmpty()) return ""
    return runCatching { LocalDate.parse(trimmed).format(displayDateFormatter) }.getOrDefault(trimmed)
}
