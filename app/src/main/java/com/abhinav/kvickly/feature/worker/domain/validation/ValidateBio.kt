package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.WorkerConstants

fun validateBio(raw: String): UiText? =
    if (raw.trim().length > WorkerConstants.MAX_BIO_LENGTH) {
        UiText(R.string.worker_validation_bio_too_long, WorkerConstants.MAX_BIO_LENGTH)
    } else {
        null
    }
