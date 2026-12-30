package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.feature.worker.WorkerConstants
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttemptStatus

internal fun parseVerificationAttemptStatus(raw: String?): VerificationAttemptStatus? =
    when (raw?.trim()?.uppercase()) {
        WorkerConstants.STATUS_INITIATED -> VerificationAttemptStatus.INITIATED
        WorkerConstants.STATUS_AUTHENTICATED -> VerificationAttemptStatus.AUTHENTICATED
        WorkerConstants.STATUS_VERIFIED -> VerificationAttemptStatus.VERIFIED
        WorkerConstants.STATUS_REJECTED -> VerificationAttemptStatus.REJECTED
        WorkerConstants.STATUS_MANUAL_REVIEW -> VerificationAttemptStatus.MANUAL_REVIEW
        WorkerConstants.STATUS_EXPIRED -> VerificationAttemptStatus.EXPIRED
        WorkerConstants.STATUS_FAILED -> VerificationAttemptStatus.FAILED
        else -> null
    }
