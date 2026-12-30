package com.abhinav.kvickly.core.session

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

internal object SessionPreferenceKeys {
    val USER_ID = stringPreferencesKey(SessionConstants.KEY_USER_ID)
    val USER_PHONE = stringPreferencesKey(SessionConstants.KEY_USER_PHONE)
    val USER_NAME = stringPreferencesKey(SessionConstants.KEY_USER_NAME)
    val USER_ROLE = stringPreferencesKey(SessionConstants.KEY_USER_ROLE)
    val USER_STATUS = stringPreferencesKey(SessionConstants.KEY_USER_STATUS)
    val REFRESH_EXPIRES_AT_MILLIS = longPreferencesKey(SessionConstants.KEY_REFRESH_EXPIRES_AT_MILLIS)
    val SESSION_EXPIRES_AT_MILLIS = longPreferencesKey(SessionConstants.KEY_SESSION_EXPIRES_AT_MILLIS)
    val SKIPPED_LOGIN = booleanPreferencesKey(SessionConstants.KEY_SKIPPED_LOGIN)
    val WORKER_HAS_PROFILE = booleanPreferencesKey(SessionConstants.KEY_WORKER_HAS_PROFILE)
    val PENDING_VERIFICATION_ID = stringPreferencesKey(SessionConstants.KEY_PENDING_VERIFICATION_ID)
    val PENDING_VERIFICATION_VALID_UPTO = stringPreferencesKey(SessionConstants.KEY_PENDING_VERIFICATION_VALID_UPTO)
}
