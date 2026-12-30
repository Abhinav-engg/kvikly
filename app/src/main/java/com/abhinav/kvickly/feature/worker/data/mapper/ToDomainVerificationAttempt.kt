package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.VerificationStatusResponseDto
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt

internal fun toDomainVerificationAttempt(dto: VerificationStatusResponseDto): VerificationAttempt? {
    val id = dto.verificationId.trim().takeIf { it.isNotEmpty() } ?: return null
    val status = parseVerificationAttemptStatus(dto.status) ?: return null
    return VerificationAttempt(
        verificationId = id,
        provider = dto.provider?.trim()?.takeIf { it.isNotEmpty() },
        status = status,
        consentedScopes = dto.consentedScopes?.trim()?.takeIf { it.isNotEmpty() },
        maskedAadhaar = dto.maskedAadhaar?.trim()?.takeIf { it.isNotEmpty() },
        rejectionReason = dto.rejectionReason?.trim()?.takeIf { it.isNotEmpty() },
        validUpto = dto.validUpto?.trim()?.takeIf { it.isNotEmpty() },
        completedAt = dto.completedAt?.trim()?.takeIf { it.isNotEmpty() },
        createdAt = dto.createdAt?.trim()?.takeIf { it.isNotEmpty() },
    )
}
