package com.abhinav.kvickly.feature.auth

internal object AuthConstants {
    const val PHONE_NUMBER_LENGTH = 10
    const val OTP_LENGTH = 6
    const val OTP_RESEND_TIMEOUT_SECONDS = 60
    const val ONE_SECOND_MS = 1000L
    const val OTP_AUTO_NAVIGATE_DELAY_MS = 1100L
    const val IME_HIDE_TIMEOUT_MS = 300L
    const val DEMO_VALID_OTP = "555555"

    const val DEFAULT_COUNTRY_CODE = "+91"
    const val INDIA_DIALING_DIGITS = "91"
    const val LEADING_ZERO_CHAR = '0'
    const val PHONE_REGEX_PATTERN = "^[6-9]\\d{9}$"
    const val OTP_REGEX_PATTERN = "^\\d{6}$"
    const val ZERO_SECONDS = 0L
    const val ZERO_MILLIS = 0L
    const val ZERO_ATTEMPTS = 0
    const val MILLIS_PER_SECOND = 1000L
    const val CEIL_ROUNDING_OFFSET_MILLIS = 999L
}
