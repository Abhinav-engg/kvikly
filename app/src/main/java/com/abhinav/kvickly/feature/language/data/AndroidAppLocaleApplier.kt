package com.abhinav.kvickly.feature.language.data

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.abhinav.kvickly.feature.language.domain.AppLocaleApplier
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAppLocaleApplier @Inject constructor() : AppLocaleApplier {
    override fun apply(languageTag: String?) {
        val normalized = languageTag?.trim()?.takeIf { it.isNotEmpty() }
        val target = if (normalized == null) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(normalized)
        }
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != target.toLanguageTags()) {
            AppCompatDelegate.setApplicationLocales(target)
        }
    }
}
