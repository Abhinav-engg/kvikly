package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.CreateWorkerProfileRequestDto
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput

internal fun toCreateWorkerProfileDto(
    input: CreateWorkerProfileInput,
): CreateWorkerProfileRequestDto =
    CreateWorkerProfileRequestDto(
        name = input.name.trim(),
        gender = input.gender.name,
        dateOfBirth = input.dateOfBirth.toString(),
        alternateMobileNumber = input.alternateMobileNumber?.trim()?.takeIf { it.isNotEmpty() },
        emailId = input.emailId?.trim()?.takeIf { it.isNotEmpty() },
        bio = input.bio?.trim()?.takeIf { it.isNotEmpty() },
        address = input.address.trim(),
        pincode = input.pincode.trim(),
        state = input.state.trim(),
        city = input.city.trim(),
    )
