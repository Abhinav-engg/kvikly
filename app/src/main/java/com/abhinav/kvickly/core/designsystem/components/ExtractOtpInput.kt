package com.abhinav.kvickly.core.designsystem.components

import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants

private val otpExtractRegex = Regex(DesignSystemConstants.OTP_EXTRACT_REGEX_PATTERN)

internal fun extractOtpInput(
    previousOtp: String,
    newText: String,
    length: Int,
): String {
    if (newText.length - previousOtp.length > 1) {
        val candidate = if (previousOtp.isNotEmpty() && newText.startsWith(previousOtp)) {
            newText.removePrefix(previousOtp)
        } else {
            newText
        }
        if (length == DesignSystemConstants.DEFAULT_OTP_LENGTH) {
            otpExtractRegex.find(candidate)?.value?.let { return it }
        }
        val candidateDigits = candidate.filter { it in '0'..'9' }
        if (candidateDigits.length >= length) {
            return candidateDigits.take(length)
        }
        val allDigits = newText.filter { it in '0'..'9' }
        return if (allDigits.length > length) allDigits.takeLast(length) else allDigits
    }
    return newText.filter { it in '0'..'9' }.take(length)
}
