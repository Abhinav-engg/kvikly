package com.abhinav.kvickly.core.session

import com.abhinav.kvickly.core.network.dto.UserDto

internal fun mapUserDtoToSessionUser(userDto: UserDto): SessionUser? {
    val phone = userDto.phone.trim().takeIf { it.isNotEmpty() } ?: return null
    val role = parseSessionUserRole(userDto.role) ?: return null
    val status = parseSessionUserStatus(userDto.status) ?: return null
    return SessionUser(
        id = userDto.id?.trim()?.takeIf { it.isNotEmpty() },
        phone = phone,
        name = userDto.name?.trim()?.takeIf { it.isNotEmpty() },
        role = role,
        status = status,
    )
}
