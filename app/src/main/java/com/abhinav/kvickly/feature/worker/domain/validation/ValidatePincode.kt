package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

private val pincodeRegex = Regex(WorkerConstants.PINCODE_REGEX_PATTERN)

fun validatePincode(raw: String): UiText? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> UiText(R.string.worker_validation_pincode_required)
        !pincodeRegex.matches(trimmed) -> UiText(R.string.worker_validation_pincode_invalid)
        else -> null
    }
}
