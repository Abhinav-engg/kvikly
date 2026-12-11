package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.AuthConstants

private val otpExtractRegex = Regex(AuthConstants.OTP_EXTRACT_REGEX_PATTERN)

internal fun extractOtpCode(message: String?): String? {
    val text = message ?: return null
    return otpExtractRegex.find(text)?.value
}
