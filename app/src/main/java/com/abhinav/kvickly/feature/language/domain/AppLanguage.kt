package com.abhinav.kvickly.feature.language.domain

import androidx.annotation.StringRes
import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.language.LanguageConstants

enum class AppLanguage(
    val languageTag: String,
    @param:StringRes val nativeNameResId: Int,
) {
    ENGLISH(LanguageConstants.TAG_ENGLISH, R.string.language_option_english),
    HINDI(LanguageConstants.TAG_HINDI, R.string.language_option_hindi),
}
