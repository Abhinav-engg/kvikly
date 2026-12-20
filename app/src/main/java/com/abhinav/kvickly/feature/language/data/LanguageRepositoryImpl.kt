package com.abhinav.kvickly.feature.language.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.abhinav.kvickly.core.storage.LanguageDataStore
import com.abhinav.kvickly.core.storage.readPreferencesSafe
import com.abhinav.kvickly.feature.language.domain.AppLanguage
import com.abhinav.kvickly.feature.language.domain.LanguageRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class LanguageRepositoryImpl @Inject constructor(
    @param:LanguageDataStore private val dataStore: DataStore<Preferences>,
) : LanguageRepository {
    override fun getSupportedLanguages(): List<AppLanguage> = AppLanguage.entries

    override fun observeSelectedLanguageTag(): Flow<String?> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences()) else throw exception
            }
            .map { preferences ->
                preferences[LanguagePreferenceKeys.SELECTED_LANGUAGE_TAG]
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            }
            .distinctUntilChanged()

    override suspend fun getSelectedLanguageTag(): String? =
        dataStore.readPreferencesSafe()[LanguagePreferenceKeys.SELECTED_LANGUAGE_TAG]
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

    override suspend fun setSelectedLanguageTag(languageTag: String?) {
        dataStore.edit { preferences ->
            val normalized = languageTag?.trim()?.takeIf { it.isNotEmpty() }
            if (normalized == null) {
                preferences.remove(LanguagePreferenceKeys.SELECTED_LANGUAGE_TAG)
            } else {
                preferences[LanguagePreferenceKeys.SELECTED_LANGUAGE_TAG] = normalized
            }
        }
    }
}
