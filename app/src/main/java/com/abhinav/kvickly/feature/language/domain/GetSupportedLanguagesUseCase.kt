package com.abhinav.kvickly.feature.language.domain

import javax.inject.Inject

class GetSupportedLanguagesUseCase @Inject constructor(
    private val languageRepository: LanguageRepository,
) {
    operator fun invoke(): List<AppLanguage> = languageRepository.getSupportedLanguages()
}
