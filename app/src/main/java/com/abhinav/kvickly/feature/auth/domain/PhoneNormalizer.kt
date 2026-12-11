package com.abhinav.kvickly.feature.auth.domain

import com.abhinav.kvickly.feature.auth.AuthConstants

object PhoneNormalizer {
    private val phoneRegex = Regex(AuthConstants.PHONE_REGEX_PATTERN)

    fun normalize(raw: String): String? {
        if (raw.any(Char::isLetter)) return null
        var normalized = raw.filter(Char::isDigit).trimStart(AuthConstants.LEADING_ZERO_CHAR)
        if (normalized.length > AuthConstants.PHONE_NUMBER_LENGTH &&
            normalized.startsWith(AuthConstants.INDIA_DIALING_DIGITS)
        ) {
            normalized = normalized
                .removePrefix(AuthConstants.INDIA_DIALING_DIGITS)
                .trimStart(AuthConstants.LEADING_ZERO_CHAR)
        }
        return normalized.takeIf { phoneRegex.matches(it) }
    }
}
