package com.abhinav.kvickly.feature.worker.domain.validation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole

fun validateJobRole(role: WorkerJobRole?): UiText? =
    if (role == null) UiText(R.string.worker_validation_job_role_required) else null
