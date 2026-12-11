package com.abhinav.kvickly.core.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class DeviceIdProvider @Inject constructor(
    @param:DeviceIdDataStore private val dataStore: DataStore<Preferences>,
) {
    private val mutex = Mutex()
    private val deviceIdKey = stringPreferencesKey(StorageConstants.KEY_DEVICE_ID)

    @Volatile
    private var cachedDeviceId: String? = null

    suspend fun getDeviceId(): String {
        cachedDeviceId?.let { return it }
        return mutex.withLock {
            cachedDeviceId?.let { return@withLock it }
            val stored = dataStore.readPreferencesSafe()[deviceIdKey]
            val existing = formatDeviceId(stored)
            val resolved = existing ?: UUID.randomUUID().toString()
            if (stored != resolved) {
                dataStore.edit { preferences ->
                    preferences[deviceIdKey] = resolved
                }
            }
            cachedDeviceId = resolved
            resolved
        }
    }
}
