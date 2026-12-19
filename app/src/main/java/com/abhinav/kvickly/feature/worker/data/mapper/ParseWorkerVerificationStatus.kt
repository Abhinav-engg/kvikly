package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.session.SessionUserStatus
import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus

internal fun parseWorkerVerificationStatus(
    raw: String?,
    fallbackUserStatus: SessionUserStatus? = null,
): WorkerVerificationStatus {
    val normalized = raw?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
    return when (normalized) {
        WorkerConstants.STATUS_NOT_STARTED -> WorkerVerificationStatus.NOT_STARTED
        WorkerConstants.STATUS_PROFILE_COMPLETED,
        WorkerConstants.STATUS_PENDING,
        WorkerConstants.STATUS_PENDING_VERIFICATION,
        WorkerConstants.STATUS_TRAINING,
        WorkerConstants.STATUS_ASSESSMENT,
        -> WorkerVerificationStatus.PENDING
        WorkerConstants.STATUS_VERIFIED -> WorkerVerificationStatus.VERIFIED
        WorkerConstants.STATUS_REJECTED -> WorkerVerificationStatus.REJECTED
        else -> when (fallbackUserStatus) {
            SessionUserStatus.ACTIVE -> WorkerVerificationStatus.VERIFIED
            SessionUserStatus.PENDING_VERIFICATION -> WorkerVerificationStatus.PENDING
            SessionUserStatus.SUSPENDED, null -> WorkerVerificationStatus.PENDING
        }
    }
}
