package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

private val regionRegex = Regex(WorkerConstants.NAME_REGEX_PATTERN)

fun validateRegionName(
    raw: String,
    isCity: Boolean,
): UiText? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> UiText(
            if (isCity) R.string.worker_validation_city_required else R.string.worker_validation_state_required,
        )
        trimmed.length > WorkerConstants.MAX_REGION_LENGTH -> UiText(
            if (isCity) R.string.worker_validation_city_too_long else R.string.worker_validation_state_too_long,
            WorkerConstants.MAX_REGION_LENGTH,
        )
        !regionRegex.matches(trimmed) -> UiText(
            if (isCity) R.string.worker_validation_city_invalid else R.string.worker_validation_state_invalid,
        )
        else -> null
    }
}
