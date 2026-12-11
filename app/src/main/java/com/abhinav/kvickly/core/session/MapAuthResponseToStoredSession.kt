package com.abhinav.kvickly.core.session

import com.abhinav.kvickly.core.network.dto.AuthResponseDto
import com.abhinav.kvickly.core.network.parseIsoInstantEpochMillis

internal fun mapAuthResponseToStoredSession(authResponse: AuthResponseDto): StoredSession? {
    val user = mapUserDtoToSessionUser(authResponse.user) ?: return null
    val refreshExpiresAtMillis = parseIsoInstantEpochMillis(authResponse.refreshExpiresAt) ?: return null
    val sessionExpiresAtMillis = parseIsoInstantEpochMillis(authResponse.sessionExpiresAt) ?: return null
    if (refreshExpiresAtMillis <= SessionConstants.ZERO_MILLIS ||
        sessionExpiresAtMillis <= SessionConstants.ZERO_MILLIS
    ) {
        return null
    }
    return StoredSession(
        user = user,
        refreshExpiresAtMillis = refreshExpiresAtMillis,
        sessionExpiresAtMillis = sessionExpiresAtMillis,
    )
}
