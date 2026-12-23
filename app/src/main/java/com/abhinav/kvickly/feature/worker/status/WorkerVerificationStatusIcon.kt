package com.abhinav.kvickly.feature.worker.status

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus

internal fun workerVerificationStatusIcon(status: WorkerVerificationStatus): Int =
    when (status) {
        WorkerVerificationStatus.NOT_STARTED -> R.drawable.ic_auth_profile
        WorkerVerificationStatus.PENDING -> R.drawable.ic_account_pending
        WorkerVerificationStatus.VERIFIED -> R.drawable.ic_account_verified
        WorkerVerificationStatus.REJECTED -> R.drawable.ic_account_suspended
    }
