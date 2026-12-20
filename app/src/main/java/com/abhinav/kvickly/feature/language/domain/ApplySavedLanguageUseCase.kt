package com.abhinav.kvickly.feature.language.domain

import javax.inject.Inject

class ApplySavedLanguageUseCase @Inject constructor(
    private val languageRepository: LanguageRepository,
    private val appLocaleApplier: AppLocaleApplier,
) {
    suspend operator fun invoke() {
        val savedTag = languageRepository.getSelectedLanguageTag()
        appLocaleApplier.apply(savedTag)
    }
}
