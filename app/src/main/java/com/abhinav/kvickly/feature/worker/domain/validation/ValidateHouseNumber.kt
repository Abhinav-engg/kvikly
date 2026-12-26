package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

fun validateHouseNumber(raw: String): UiText? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> UiText(R.string.worker_validation_house_number_required)
        trimmed.length > WorkerConstants.MAX_ADDRESS_LENGTH ->
            UiText(R.string.worker_validation_address_too_long, WorkerConstants.MAX_ADDRESS_LENGTH)
        else -> null
    }
}
