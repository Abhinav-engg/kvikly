package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.dto.WorkerProfileResponseDto
import com.abhinav.kvickly.core.session.SessionUserStatus
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile
import java.time.LocalDate

internal fun toDomainWorkerProfile(
    dto: WorkerProfileResponseDto,
    fallbackUserStatus: SessionUserStatus? = null,
): WorkerProfile? {
    val parsedGender = parseWorkerGender(dto.gender) ?: return null
    val parsedDate = runCatching { LocalDate.parse(dto.dateOfBirth.trim()) }.getOrNull() ?: return null
    return WorkerProfile(
        name = dto.name?.trim().orEmpty(),
        gender = parsedGender,
        dateOfBirth = parsedDate,
        profilePictureUrl = dto.profilePictureUrl?.trim()?.takeIf { it.isNotEmpty() },
        alternateMobileNumber = dto.alternateMobileNumber?.trim()?.takeIf { it.isNotEmpty() },
        emailId = dto.emailId?.trim()?.takeIf { it.isNotEmpty() },
        bio = dto.bio?.trim()?.takeIf { it.isNotEmpty() },
        address = dto.address?.trim().orEmpty(),
        pincode = dto.pincode?.trim().orEmpty(),
        state = dto.state?.trim().orEmpty(),
        city = dto.city?.trim().orEmpty(),
        serviceArea = dto.serviceArea?.trim()?.takeIf { it.isNotEmpty() },
        verificationStatus = parseWorkerVerificationStatus(dto.verificationStatus, fallbackUserStatus),
    )
}
