package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

fun validateAadhaar(raw: String): UiText? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val isValid = trimmed.length == WorkerConstants.AADHAAR_LENGTH && trimmed.all(Char::isDigit)
    return if (isValid) null else UiText(R.string.worker_validation_aadhaar_invalid)
}
