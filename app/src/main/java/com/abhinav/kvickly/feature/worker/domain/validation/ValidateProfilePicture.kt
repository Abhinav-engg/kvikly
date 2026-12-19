package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText

fun validateProfilePicture(uploadedUrl: String?): UiText? =
    if (uploadedUrl.isNullOrBlank()) UiText(R.string.worker_validation_photo_required) else null
