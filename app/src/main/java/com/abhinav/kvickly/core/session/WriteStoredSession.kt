package com.abhinav.kvickly.core.session

import androidx.datastore.preferences.core.MutablePreferences

internal fun writeStoredSession(
    preferences: MutablePreferences,
    session: StoredSession,
) {
    val preservedWorkerHasProfile = preferences[SessionPreferenceKeys.WORKER_HAS_PROFILE]
    preferences.clear()
    session.user.id
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { preferences[SessionPreferenceKeys.USER_ID] = it }
    preferences[SessionPreferenceKeys.USER_PHONE] = session.user.phone.trim()
    session.user.name
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { preferences[SessionPreferenceKeys.USER_NAME] = it }
    preferences[SessionPreferenceKeys.USER_ROLE] = session.user.role.name
    preferences[SessionPreferenceKeys.USER_STATUS] = session.user.status.name
    preferences[SessionPreferenceKeys.REFRESH_EXPIRES_AT_MILLIS] = session.refreshExpiresAtMillis
    preferences[SessionPreferenceKeys.SESSION_EXPIRES_AT_MILLIS] = session.sessionExpiresAtMillis
    if (preservedWorkerHasProfile != null) {
        preferences[SessionPreferenceKeys.WORKER_HAS_PROFILE] = preservedWorkerHasProfile
    }
}
