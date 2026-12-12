package com.abhinav.kvickly.core.designsystem.components

import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants

internal fun formatDisplayPhoneNumber(
    raw: String,
    countryCode: String,
    maxLength: Int,
): String {
    var digits = raw.filter { it in '0'..'9' }
    if (digits.length > maxLength) {
        digits = digits.trimStart(DesignSystemConstants.LEADING_ZERO_CHAR)
        val dialDigits = countryCode.filter { it in '0'..'9' }
        if (digits.length > maxLength && dialDigits.isNotEmpty() && digits.startsWith(dialDigits)) {
            digits = digits
                .removePrefix(dialDigits)
                .trimStart(DesignSystemConstants.LEADING_ZERO_CHAR)
        }
    }
    return digits.take(maxLength)
}
