package com.abhinav.kvickly.feature.language.data

import androidx.datastore.preferences.core.stringPreferencesKey
import com.abhinav.kvickly.feature.language.LanguageConstants

internal object LanguagePreferenceKeys {
    val SELECTED_LANGUAGE_TAG = stringPreferencesKey(LanguageConstants.KEY_SELECTED_LANGUAGE_TAG)
}
