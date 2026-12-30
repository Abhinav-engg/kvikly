package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.InitiateVerificationResponseDto
import com.abhinav.kvickly.feature.worker.domain.models.InitiateVerificationResult

internal fun toDomainInitiateVerification(dto: InitiateVerificationResponseDto): InitiateVerificationResult? {
    val id = dto.verificationId.trim().takeIf { it.isNotEmpty() } ?: return null
    val url = dto.url.trim().takeIf { it.isNotEmpty() } ?: return null
    return InitiateVerificationResult(
        verificationId = id,
        url = url,
        validUpto = dto.validUpto.trim(),
    )
}
