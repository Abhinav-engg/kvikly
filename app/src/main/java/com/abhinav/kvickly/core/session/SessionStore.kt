package com.abhinav.kvickly.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.abhinav.kvickly.core.storage.AuthSessionDataStore
import com.abhinav.kvickly.core.storage.readPreferencesSafe
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class SessionStore @Inject constructor(
    @param:AuthSessionDataStore private val dataStore: DataStore<Preferences>,
) {
    val sessionFlow: Flow<StoredSession?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map(::readStoredSession)
        .distinctUntilChanged()

    suspend fun getSession(): StoredSession? =
        readStoredSession(dataStore.readPreferencesSafe())

    suspend fun saveSession(session: StoredSession): Boolean {
        if (session.user.phone.isBlank() ||
            session.refreshExpiresAtMillis <= SessionConstants.ZERO_MILLIS ||
            session.sessionExpiresAtMillis <= SessionConstants.ZERO_MILLIS
        ) {
            return false
        }
        dataStore.edit { preferences ->
            writeStoredSession(preferences, session)
        }
        return true
    }

    suspend fun updateUser(user: SessionUser): Boolean {
        if (user.phone.isBlank()) return false
        var updated = false
        dataStore.edit { preferences ->
            val existing = readStoredSession(preferences) ?: return@edit
            writeStoredSession(preferences, existing.copy(user = user))
            updated = true
        }
        return updated
    }

    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    suspend fun setLoginSkipped(skipped: Boolean) {
        dataStore.edit { preferences ->
            if (skipped) {
                preferences[SessionPreferenceKeys.SKIPPED_LOGIN] = true
            } else if (SessionPreferenceKeys.SKIPPED_LOGIN in preferences) {
                preferences.remove(SessionPreferenceKeys.SKIPPED_LOGIN)
            }
        }
    }

    suspend fun isLoginSkipped(): Boolean =
        dataStore.readPreferencesSafe()[SessionPreferenceKeys.SKIPPED_LOGIN] == true

    suspend fun setWorkerHasProfile(hasProfile: Boolean?) {
        dataStore.edit { preferences ->
            if (hasProfile == null) {
                preferences.remove(SessionPreferenceKeys.WORKER_HAS_PROFILE)
            } else {
                preferences[SessionPreferenceKeys.WORKER_HAS_PROFILE] = hasProfile
            }
        }
    }

    suspend fun getWorkerHasProfile(): Boolean? =
        dataStore.readPreferencesSafe()[SessionPreferenceKeys.WORKER_HAS_PROFILE]
}
