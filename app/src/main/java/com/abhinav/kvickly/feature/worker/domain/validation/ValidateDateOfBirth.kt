package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants
import java.time.LocalDate
import java.time.Period

fun validateDateOfBirth(
    raw: String,
    today: LocalDate = LocalDate.now(),
): UiText? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return UiText(R.string.worker_validation_dob_required)
    val parsed = runCatching { LocalDate.parse(trimmed) }.getOrNull()
        ?: return UiText(R.string.worker_validation_dob_invalid)
    if (!parsed.isBefore(today)) return UiText(R.string.worker_validation_dob_future)
    val ageYears = Period.between(parsed, today).years
    return if (ageYears < WorkerConstants.MIN_AGE_YEARS) {
        UiText(R.string.worker_validation_dob_underage, WorkerConstants.MIN_AGE_YEARS)
    } else {
        null
    }
}
