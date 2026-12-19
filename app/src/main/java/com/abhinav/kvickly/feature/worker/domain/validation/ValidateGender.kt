package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

fun validateGender(gender: WorkerGender?): UiText? =
    if (gender == null) UiText(R.string.worker_validation_gender_required) else null
