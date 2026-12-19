package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

fun validateServiceArea(raw: String): UiText? =
    if (raw.trim().length > WorkerConstants.MAX_SERVICE_AREA_LENGTH) {
        UiText(R.string.worker_validation_service_area_too_long, WorkerConstants.MAX_SERVICE_AREA_LENGTH)
    } else {
        null
    }
