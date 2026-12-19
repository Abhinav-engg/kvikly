package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.domain.PhoneNormalizer
import com.abhinav.kvickly.feature.auth.presentation.UiText

fun validateAlternateMobile(
    raw: String,
    loginPhone: String?,
): UiText? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val normalized = PhoneNormalizer.normalize(trimmed)
        ?: return UiText(R.string.worker_validation_alternate_mobile_invalid)
    val normalizedLogin = loginPhone?.let(PhoneNormalizer::normalize) ?: loginPhone?.trim()
    return if (normalizedLogin != null && normalized == normalizedLogin) {
        UiText(R.string.worker_validation_alternate_mobile_same_as_login)
    } else {
        null
    }
}
