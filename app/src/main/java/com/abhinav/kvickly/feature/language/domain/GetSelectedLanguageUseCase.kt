package com.abhinav.kvickly.feature.language.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetSelectedLanguageUseCase @Inject constructor(
    private val languageRepository: LanguageRepository,
) {
    fun observe(): Flow<AppLanguage> =
        languageRepository.observeSelectedLanguageTag().map { tag ->
            resolveAppLanguage(
                storedLanguageTag = tag,
                supportedLanguages = languageRepository.getSupportedLanguages(),
            )
        }

    suspend operator fun invoke(): AppLanguage =
        resolveAppLanguage(
            storedLanguageTag = languageRepository.getSelectedLanguageTag(),
            supportedLanguages = languageRepository.getSupportedLanguages(),
        )
}
