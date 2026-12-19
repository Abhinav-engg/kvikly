package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

private val simpleNameRegex = Regex(WorkerConstants.SIMPLE_NAME_REGEX_PATTERN)

fun validateProfileName(raw: String): UiText? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> UiText(R.string.worker_validation_name_required)
        trimmed.length > WorkerConstants.MAX_NAME_LENGTH ->
            UiText(R.string.worker_validation_name_too_long, WorkerConstants.MAX_NAME_LENGTH)
        !simpleNameRegex.matches(trimmed) -> UiText(R.string.worker_validation_profile_name_invalid)
        else -> null
    }
}
