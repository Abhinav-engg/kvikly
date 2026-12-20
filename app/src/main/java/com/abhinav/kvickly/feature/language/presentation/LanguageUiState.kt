package com.abhinav.kvickly.feature.language.presentation

import com.abhinav.kvickly.feature.language.domain.AppLanguage

data class LanguageUiState(
    val supportedLanguages: List<AppLanguage> = AppLanguage.entries,
    val selectedLanguage: AppLanguage = AppLanguage.ENGLISH,
    val isSaving: Boolean = false,
)
