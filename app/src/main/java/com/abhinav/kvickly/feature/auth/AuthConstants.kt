package com.abhinav.kvickly.feature.auth

internal object AuthConstants {
    const val PHONE_NUMBER_LENGTH = 10
    const val OTP_LENGTH = 6
    const val OTP_RESEND_TIMEOUT_SECONDS = 30
    const val ONE_SECOND_MS = 1000L
    const val IME_HIDE_TIMEOUT_MS = 300L
    const val SMS_CONSENT_TIMEOUT_MS = 300_000L
    const val CLICK_DEBOUNCE_MS = 500L
    const val LOGOUT_REMOTE_TIMEOUT_MS = 2000L
    const val SUPPORT_EMAIL = "onespot906@gmail.com"
    const val MAILTO_SCHEME = "mailto"

    const val DEFAULT_COUNTRY_CODE = "+91"
    const val INDIA_DIALING_DIGITS = "91"
    const val LEADING_ZERO_CHAR = '0'
    const val PHONE_REGEX_PATTERN = "^[6-9]\\d{9}$"
    const val OTP_REGEX_PATTERN = "^\\d{6}$"
    const val OTP_EXTRACT_REGEX_PATTERN = "(?<!\\d)\\d{6}(?!\\d)"
    const val ZERO_SECONDS = 0L
    const val ZERO_MILLIS = 0L
    const val ZERO_ATTEMPTS = 0
    const val SINGLE_ATTEMPT = 1
    const val MIN_RETRY_SECONDS = 1L
    const val SECONDS_PER_MINUTE = 60L
    const val MILLIS_PER_SECOND = 1000L
    const val NANOS_PER_MILLI = 1_000_000L
    const val CEIL_ROUNDING_OFFSET_MILLIS = 999L
    const val OTP_TTL_SECONDS = 300L
    const val OTP_COOLDOWN_SECONDS = OTP_RESEND_TIMEOUT_SECONDS.toLong()
    const val OTP_RATE_LIMIT_LOCKOUT_SECONDS = 300L
    const val OTP_MAX_ATTEMPTS = 5
    const val OTP_ATTEMPT_STEP = 1

    const val KEY_SAVED_PHONE = "saved_phone"
    const val KEY_SAVED_COUNTRY_CODE = "saved_country_code"
    const val KEY_SAVED_ROLE = "saved_role"
    const val KEY_PENDING_PHONE = "pending_phone"
    const val KEY_PENDING_COUNTRY_CODE = "pending_country_code"
    const val KEY_PENDING_ROLE = "pending_role"
    const val KEY_PENDING_EXPIRES_AT_MILLIS = "pending_expires_at_millis"
    const val KEY_PENDING_RESEND_AVAILABLE_AT_MILLIS = "pending_resend_available_at_millis"
    const val KEY_PENDING_LOCKOUT_UNTIL_MILLIS = "pending_lockout_until_millis"
    const val KEY_PENDING_ATTEMPTS_LEFT = "pending_attempts_left"
    const val KEY_EXPIRED_WHILE_CLOSED_NOTICE = "expired_while_closed_notice"
}
