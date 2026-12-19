package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

private val workerNameRegex = Regex(WorkerConstants.NAME_REGEX_PATTERN)

fun validateWorkerName(raw: String): UiText? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> UiText(R.string.worker_validation_name_required)
        trimmed.length > WorkerConstants.MAX_NAME_LENGTH ->
            UiText(R.string.worker_validation_name_too_long, WorkerConstants.MAX_NAME_LENGTH)
        !workerNameRegex.matches(trimmed) -> UiText(R.string.worker_validation_name_invalid)
        else -> null
    }
}
