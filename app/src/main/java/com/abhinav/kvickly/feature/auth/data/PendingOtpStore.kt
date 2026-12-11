package com.abhinav.kvickly.feature.auth.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.abhinav.kvickly.core.storage.PendingOtpDataStore
import com.abhinav.kvickly.core.storage.readPreferencesSafe
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.PendingOtp
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class PendingOtpStore @Inject constructor(
    @param:PendingOtpDataStore private val dataStore: DataStore<Preferences>,
) {
    private val phoneKey = stringPreferencesKey(AuthConstants.KEY_PENDING_PHONE)
    private val countryCodeKey = stringPreferencesKey(AuthConstants.KEY_PENDING_COUNTRY_CODE)
    private val roleKey = stringPreferencesKey(AuthConstants.KEY_PENDING_ROLE)
    private val expiresAtMillisKey = longPreferencesKey(AuthConstants.KEY_PENDING_EXPIRES_AT_MILLIS)
    private val resendAvailableAtMillisKey = longPreferencesKey(AuthConstants.KEY_PENDING_RESEND_AVAILABLE_AT_MILLIS)
    private val lockoutUntilMillisKey = longPreferencesKey(AuthConstants.KEY_PENDING_LOCKOUT_UNTIL_MILLIS)
    private val attemptsLeftKey = intPreferencesKey(AuthConstants.KEY_PENDING_ATTEMPTS_LEFT)
    private val expiredWhileClosedNoticeKey = booleanPreferencesKey(AuthConstants.KEY_EXPIRED_WHILE_CLOSED_NOTICE)

    val pendingOtpFlow: Flow<PendingOtp?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map(::readPendingOtp)
        .distinctUntilChanged()

    suspend fun getPendingOtp(): PendingOtp? =
        readPendingOtp(dataStore.readPreferencesSafe())

    suspend fun savePendingOtp(
        pendingOtp: PendingOtp,
        expiredWhileClosedNotice: Boolean = false,
    ): Boolean {
        if (pendingOtp.phone.isBlank() ||
            pendingOtp.countryCode.isBlank() ||
            pendingOtp.expiresAtMillis <= AuthConstants.ZERO_MILLIS ||
            pendingOtp.resendAvailableAtMillis < AuthConstants.ZERO_MILLIS
        ) {
            return false
        }
        dataStore.edit { preferences ->
            writePendingOtp(preferences, pendingOtp, expiredWhileClosedNotice)
        }
        return true
    }

    suspend fun recordInvalidAttempt(serverAttemptsRemaining: Int?): PendingOtp? =
        updatePendingOtp { current ->
            val nextAttempts = (serverAttemptsRemaining ?: (current.attemptsLeft - AuthConstants.OTP_ATTEMPT_STEP))
                .coerceAtLeast(AuthConstants.ZERO_ATTEMPTS)
            current.copy(attemptsLeft = nextAttempts)
        }

    suspend fun updateLockoutUntil(lockoutUntilMillis: Long): PendingOtp? {
        if (lockoutUntilMillis <= AuthConstants.ZERO_MILLIS) return getPendingOtp()
        return updatePendingOtp { current ->
            current.copy(
                lockoutUntilMillis = lockoutUntilMillis,
                resendAvailableAtMillis = maxOf(current.resendAvailableAtMillis, lockoutUntilMillis),
            )
        }
    }

    suspend fun updateResendAvailableAt(resendAvailableAtMillis: Long): PendingOtp? {
        if (resendAvailableAtMillis <= AuthConstants.ZERO_MILLIS) return getPendingOtp()
        return updatePendingOtp { current ->
            current.copy(
                resendAvailableAtMillis = maxOf(current.resendAvailableAtMillis, resendAvailableAtMillis),
            )
        }
    }

    suspend fun setExpiredWhileClosedNotice(shown: Boolean) {
        dataStore.edit { preferences ->
            preferences[expiredWhileClosedNoticeKey] = shown
        }
    }

    suspend fun consumeExpiredWhileClosedNotice(): Boolean {
        var notice = false
        dataStore.edit { preferences ->
            notice = preferences[expiredWhileClosedNoticeKey] ?: false
            if (notice) {
                preferences[expiredWhileClosedNoticeKey] = false
            }
        }
        return notice
    }

    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    private suspend fun updatePendingOtp(transform: (PendingOtp) -> PendingOtp): PendingOtp? {
        var updated: PendingOtp? = null
        dataStore.edit { preferences ->
            val current = readPendingOtp(preferences) ?: return@edit
            val next = transform(current)
            val notice = preferences[expiredWhileClosedNoticeKey] ?: false
            writePendingOtp(preferences, next, notice)
            updated = next
        }
        return updated
    }

    private fun readPendingOtp(preferences: Preferences): PendingOtp? {
        val phone = preferences[phoneKey]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val countryCode = preferences[countryCodeKey]?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val expiresAtMillis = preferences[expiresAtMillisKey] ?: return null
        val resendAvailableAtMillis = preferences[resendAvailableAtMillisKey] ?: return null
        val attemptsLeft = preferences[attemptsLeftKey] ?: return null
        if (expiresAtMillis <= AuthConstants.ZERO_MILLIS ||
            resendAvailableAtMillis < AuthConstants.ZERO_MILLIS
        ) {
            return null
        }
        val role = preferences[roleKey]
            ?.trim()
            ?.uppercase()
            ?.let { raw -> UserRole.entries.firstOrNull { it.name == raw } }
        val lockoutUntilMillis = preferences[lockoutUntilMillisKey]
            ?.takeIf { it > AuthConstants.ZERO_MILLIS }
        return PendingOtp(
            phone = phone,
            countryCode = countryCode,
            role = role,
            expiresAtMillis = expiresAtMillis,
            resendAvailableAtMillis = resendAvailableAtMillis,
            lockoutUntilMillis = lockoutUntilMillis,
            attemptsLeft = attemptsLeft.coerceAtLeast(AuthConstants.ZERO_ATTEMPTS),
        )
    }

    private fun writePendingOtp(
        preferences: MutablePreferences,
        pendingOtp: PendingOtp,
        expiredWhileClosedNotice: Boolean,
    ) {
        preferences.clear()
        preferences[phoneKey] = pendingOtp.phone.trim()
        preferences[countryCodeKey] = pendingOtp.countryCode.trim()
        pendingOtp.role?.let { preferences[roleKey] = it.name }
        preferences[expiresAtMillisKey] = pendingOtp.expiresAtMillis
        preferences[resendAvailableAtMillisKey] = pendingOtp.resendAvailableAtMillis
        pendingOtp.lockoutUntilMillis
            ?.takeIf { it > AuthConstants.ZERO_MILLIS }
            ?.let { preferences[lockoutUntilMillisKey] = it }
        preferences[attemptsLeftKey] = pendingOtp.attemptsLeft.coerceAtLeast(AuthConstants.ZERO_ATTEMPTS)
        preferences[expiredWhileClosedNoticeKey] = expiredWhileClosedNotice
    }
}
