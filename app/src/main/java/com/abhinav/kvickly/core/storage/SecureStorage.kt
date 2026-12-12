package com.abhinav.kvickly.core.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class SecureStorage internal constructor(
    private val dataStore: DataStore<Preferences>,
    private val getAead: () -> Aead,
    private val resetAead: () -> Aead,
) {
    @Inject
    constructor(
        @SecureAuthDataStore dataStore: DataStore<Preferences>,
        tinkAeadProvider: TinkAeadProvider,
    ) : this(
        dataStore = dataStore,
        getAead = tinkAeadProvider::getAead,
        resetAead = tinkAeadProvider::resetAead,
    )
    private val mutex = Mutex()
    private val refreshTokenKey = stringPreferencesKey(StorageConstants.KEY_ENCRYPTED_REFRESH_TOKEN)
    private val associatedData = StorageConstants.KEY_ENCRYPTED_REFRESH_TOKEN.toByteArray(Charsets.UTF_8)

    suspend fun saveRefreshToken(token: String) {
        mutex.withLock {
            if (token.isBlank()) {
                dataStore.edit { it.remove(refreshTokenKey) }
                return@withLock
            }
            val encoded = withContext(Dispatchers.IO) {
                Base64.getEncoder().encodeToString(encryptWithRecovery(token))
            }
            dataStore.edit { preferences ->
                preferences[refreshTokenKey] = encoded
            }
        }
    }

    suspend fun getRefreshToken(): String? =
        mutex.withLock {
            val encoded = dataStore.readPreferencesSafe()[refreshTokenKey]
                ?.takeIf { it.isNotBlank() }
                ?: return@withLock null
            val decrypted = withContext(Dispatchers.IO) {
                decryptOrNull(encoded)
            }?.takeIf { it.isNotBlank() }
            if (decrypted == null) {
                dataStore.edit { it.remove(refreshTokenKey) }
            }
            decrypted
        }

    suspend fun clearRefreshToken() {
        mutex.withLock {
            dataStore.edit { it.remove(refreshTokenKey) }
        }
    }

    suspend fun clear() {
        mutex.withLock {
            dataStore.edit { it.clear() }
        }
    }

    private fun encryptWithRecovery(plaintext: String): ByteArray {
        val bytes = plaintext.toByteArray(Charsets.UTF_8)
        return try {
            getAead().encrypt(bytes, associatedData)
        } catch (exception: Exception) {
            when (exception) {
                is GeneralSecurityException, is IOException, is ProviderException -> {
                    resetAead().encrypt(bytes, associatedData)
                }
                else -> throw exception
            }
        }
    }

    private fun decryptOrNull(encoded: String): String? =
        try {
            val ciphertext = Base64.getDecoder().decode(encoded)
            getAead()
                .decrypt(ciphertext, associatedData)
                .toString(Charsets.UTF_8)
        } catch (exception: Exception) {
            when (exception) {
                is GeneralSecurityException,
                is IOException,
                is IllegalArgumentException,
                is ProviderException,
                -> null
                else -> throw exception
            }
        }
}
