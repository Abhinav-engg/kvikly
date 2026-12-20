package com.abhinav.kvickly.feature.language.domain

import java.util.Locale

fun resolveAppLanguage(
    storedLanguageTag: String?,
    deviceLanguageTag: String = Locale.getDefault().language,
    supportedLanguages: List<AppLanguage> = AppLanguage.entries,
): AppLanguage {
    val normalizedStored = storedLanguageTag?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
    if (normalizedStored != null) {
        matchLanguage(normalizedStored, supportedLanguages)?.let { return it }
    }
    val normalizedDevice = deviceLanguageTag.trim().lowercase()
    return matchLanguage(normalizedDevice, supportedLanguages) ?: AppLanguage.ENGLISH
}

private fun matchLanguage(
    tag: String,
    supportedLanguages: List<AppLanguage>,
): AppLanguage? =
    supportedLanguages.firstOrNull { language ->
        tag == language.languageTag || tag.startsWith("${language.languageTag}-")
    }
