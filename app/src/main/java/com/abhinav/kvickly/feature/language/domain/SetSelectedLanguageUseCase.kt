package com.abhinav.kvickly.feature.language.domain

import javax.inject.Inject

class SetSelectedLanguageUseCase @Inject constructor(
    private val languageRepository: LanguageRepository,
    private val appLocaleApplier: AppLocaleApplier,
) {
    suspend operator fun invoke(language: AppLanguage) {
        languageRepository.setSelectedLanguageTag(language.languageTag)
        appLocaleApplier.apply(language.languageTag)
    }
}
