package com.abhinav.kvickly.core.session

import androidx.datastore.preferences.core.Preferences

internal fun readStoredSession(preferences: Preferences): StoredSession? {
    val phone = preferences[SessionPreferenceKeys.USER_PHONE]
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return null
    val role = parseSessionUserRole(preferences[SessionPreferenceKeys.USER_ROLE]) ?: return null
    val status = parseSessionUserStatus(preferences[SessionPreferenceKeys.USER_STATUS]) ?: return null
    val refreshExpiresAtMillis = preferences[SessionPreferenceKeys.REFRESH_EXPIRES_AT_MILLIS] ?: return null
    val sessionExpiresAtMillis = preferences[SessionPreferenceKeys.SESSION_EXPIRES_AT_MILLIS] ?: return null
    if (refreshExpiresAtMillis <= SessionConstants.ZERO_MILLIS ||
        sessionExpiresAtMillis <= SessionConstants.ZERO_MILLIS
    ) {
        return null
    }
    val user = SessionUser(
        id = preferences[SessionPreferenceKeys.USER_ID]?.trim()?.takeIf { it.isNotEmpty() },
        phone = phone,
        name = preferences[SessionPreferenceKeys.USER_NAME]?.trim()?.takeIf { it.isNotEmpty() },
        role = role,
        status = status,
    )
    return StoredSession(
        user = user,
        refreshExpiresAtMillis = refreshExpiresAtMillis,
        sessionExpiresAtMillis = sessionExpiresAtMillis,
    )
}
