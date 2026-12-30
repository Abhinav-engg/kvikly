package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.CompleteVerificationRequestDto
import com.abhinav.kvickly.feature.worker.domain.models.CompleteVerificationInput

internal fun toCompleteVerificationDto(input: CompleteVerificationInput): CompleteVerificationRequestDto =
    CompleteVerificationRequestDto(
        success = input.success,
        scope = input.scope?.trim()?.takeIf { it.isNotEmpty() },
        errCode = input.errCode?.trim()?.takeIf { it.isNotEmpty() },
        errMessage = input.errMessage?.trim()?.takeIf { it.isNotEmpty() },
    )
