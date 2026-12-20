package com.abhinav.kvickly.feature.language.domain

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    fun getSupportedLanguages(): List<AppLanguage>

    fun observeSelectedLanguageTag(): Flow<String?>

    suspend fun getSelectedLanguageTag(): String?

    suspend fun setSelectedLanguageTag(languageTag: String?)
}
