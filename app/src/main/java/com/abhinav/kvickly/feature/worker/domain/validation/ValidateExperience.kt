package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerExperience

fun validateExperience(experience: WorkerExperience?): UiText? =
    if (experience == null) UiText(R.string.worker_validation_experience_required) else null
