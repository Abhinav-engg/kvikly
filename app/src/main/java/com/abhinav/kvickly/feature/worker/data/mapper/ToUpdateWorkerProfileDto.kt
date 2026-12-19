package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.UpdateWorkerProfileRequestDto
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput

internal fun toUpdateWorkerProfileDto(
    input: UpdateWorkerProfileInput,
): UpdateWorkerProfileRequestDto =
    UpdateWorkerProfileRequestDto(
        alternateMobileNumber = input.alternateMobileNumber?.trim()?.takeIf { it.isNotEmpty() },
        emailId = input.emailId?.trim()?.takeIf { it.isNotEmpty() },
        bio = input.bio?.trim()?.takeIf { it.isNotEmpty() },
        serviceArea = input.serviceArea?.trim()?.takeIf { it.isNotEmpty() },
    )
