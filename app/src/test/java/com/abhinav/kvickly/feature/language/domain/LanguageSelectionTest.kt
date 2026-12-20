package com.abhinav.kvickly.feature.language.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageSelectionTest {
    private class FakeLanguageRepository(initialTag: String? = null) : LanguageRepository {
        private val tagFlow = MutableStateFlow(initialTag)

        override fun getSupportedLanguages(): List<AppLanguage> = AppLanguage.entries

        override fun observeSelectedLanguageTag(): Flow<String?> = tagFlow

        override suspend fun getSelectedLanguageTag(): String? = tagFlow.value

        override suspend fun setSelectedLanguageTag(languageTag: String?) {
            tagFlow.value = languageTag
        }
    }

    private class FakeLocaleApplier : AppLocaleApplier {
        var appliedTag: String? = null

        override fun apply(languageTag: String?) {
            appliedTag = languageTag
        }
    }

    @Test
    fun resolvesStoredThenDeviceThenEnglishFallback() {
        assertEquals(AppLanguage.HINDI, resolveAppLanguage(storedLanguageTag = "hi", deviceLanguageTag = "en"))
        assertEquals(AppLanguage.HINDI, resolveAppLanguage(storedLanguageTag = "hi-IN", deviceLanguageTag = "en"))
        assertEquals(AppLanguage.HINDI, resolveAppLanguage(storedLanguageTag = null, deviceLanguageTag = "hi"))
        assertEquals(AppLanguage.ENGLISH, resolveAppLanguage(storedLanguageTag = null, deviceLanguageTag = "fr"))
        assertEquals(AppLanguage.ENGLISH, resolveAppLanguage(storedLanguageTag = "de", deviceLanguageTag = "es"))
    }

    @Test
    fun setSelectedLanguagePersistsAndAppliesLocale() = runBlocking {
        val repository = FakeLanguageRepository()
        val applier = FakeLocaleApplier()
        val setLanguage = SetSelectedLanguageUseCase(repository, applier)
        val getLanguage = GetSelectedLanguageUseCase(repository)

        setLanguage(AppLanguage.HINDI)

        assertEquals("hi", repository.getSelectedLanguageTag())
        assertEquals("hi", applier.appliedTag)
        assertEquals(AppLanguage.HINDI, getLanguage())
    }

    @Test
    fun applySavedLanguagePassesNullWhenNothingStored() = runBlocking {
        val repository = FakeLanguageRepository(initialTag = null)
        val applier = FakeLocaleApplier().apply { appliedTag = "en" }
        ApplySavedLanguageUseCase(repository, applier)()
        assertEquals(null, applier.appliedTag)
    }
}
