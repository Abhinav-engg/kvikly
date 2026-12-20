package com.abhinav.kvickly.feature.language.presentation

import com.abhinav.kvickly.feature.language.domain.AppLanguage

sealed interface LanguageEvent {
    data class LanguageSaved(val language: AppLanguage) : LanguageEvent
}
