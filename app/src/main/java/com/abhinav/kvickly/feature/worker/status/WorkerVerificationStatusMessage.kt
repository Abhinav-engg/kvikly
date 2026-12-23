package com.abhinav.kvickly.feature.worker.status

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus

internal fun workerVerificationStatusMessage(status: WorkerVerificationStatus): Int =
    when (status) {
        WorkerVerificationStatus.NOT_STARTED -> R.string.worker_status_not_started_message
        WorkerVerificationStatus.PENDING -> R.string.worker_status_pending_message
        WorkerVerificationStatus.VERIFIED -> R.string.worker_status_verified_message
        WorkerVerificationStatus.REJECTED -> R.string.worker_status_rejected_message
    }
