package com.abhinav.kvickly.core.storage

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TinkAeadProvider @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val lock = Any()

    @Volatile
    private var cachedAead: Aead? = null

    fun getAead(): Aead =
        cachedAead ?: synchronized(lock) {
            cachedAead ?: buildAeadWithRecovery().also { cachedAead = it }
        }

    fun resetAead(): Aead =
        synchronized(lock) {
            cachedAead = null
            AeadConfig.register()
            clearKeysetAndMasterKey()
            buildAead().also { cachedAead = it }
        }

    private fun buildAeadWithRecovery(): Aead {
        AeadConfig.register()
        return try {
            buildAead()
        } catch (exception: Exception) {
            when (exception) {
                is GeneralSecurityException,
                is IOException,
                is IllegalArgumentException,
                is ProviderException,
                -> {
                    clearKeysetAndMasterKey()
                    buildAead()
                }
                else -> throw exception
            }
        }
    }

    private fun buildAead(): Aead =
        AndroidKeysetManager.Builder()
            .withSharedPref(
                context,
                StorageConstants.TINK_KEYSET_NAME,
                StorageConstants.TINK_KEYSET_PREFS,
            )
            .withKeyTemplate(KeyTemplates.get(StorageConstants.TINK_KEY_TEMPLATE_AES256_GCM))
            .withMasterKeyUri(StorageConstants.TINK_MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

    private fun clearKeysetAndMasterKey() {
        context.deleteSharedPreferences(StorageConstants.TINK_KEYSET_PREFS)
        runCatching {
            val keyStore = KeyStore.getInstance(StorageConstants.ANDROID_KEYSTORE_PROVIDER)
            keyStore.load(null)
            if (keyStore.containsAlias(StorageConstants.TINK_MASTER_KEY_ALIAS)) {
                keyStore.deleteEntry(StorageConstants.TINK_MASTER_KEY_ALIAS)
            }
        }
    }
}
