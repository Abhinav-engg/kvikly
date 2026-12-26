package com.abhinav.kvickly.feature.worker.onboarding

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.domain.models.WorkerJobRole

internal fun workerJobRoleLabel(role: WorkerJobRole): Int =
    when (role) {
        WorkerJobRole.HOUSE_HELP -> R.string.worker_job_role_house_help
        WorkerJobRole.TECHNICIAN -> R.string.worker_job_role_technician
        WorkerJobRole.PERSONAL_CARE -> R.string.worker_job_role_personal_care
    }
