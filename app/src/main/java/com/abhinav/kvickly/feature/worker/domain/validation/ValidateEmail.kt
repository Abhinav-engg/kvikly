package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

private val emailRegex = Regex(WorkerConstants.EMAIL_REGEX_PATTERN)

fun validateEmail(raw: String): UiText? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    return when {
        trimmed.length > WorkerConstants.MAX_EMAIL_LENGTH ->
            UiText(R.string.worker_validation_email_too_long, WorkerConstants.MAX_EMAIL_LENGTH)
        !emailRegex.matches(trimmed) -> UiText(R.string.worker_validation_email_invalid)
        else -> null
    }
}
