package com.abhinav.kvickly.core.session

internal object SessionConstants {
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_PHONE = "user_phone"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_ROLE = "user_role"
    const val KEY_USER_STATUS = "user_status"
    const val KEY_SKIPPED_LOGIN = "skipped_login"
    const val KEY_WORKER_HAS_PROFILE = "worker_has_profile"
    const val KEY_PENDING_VERIFICATION_ID = "pending_verification_id"
    const val KEY_PENDING_VERIFICATION_VALID_UPTO = "pending_verification_valid_upto"
    const val KEY_REFRESH_EXPIRES_AT_MILLIS = "refresh_expires_at_millis"
    const val KEY_SESSION_EXPIRES_AT_MILLIS = "session_expires_at_millis"

    const val ZERO_MILLIS = 0L
    const val INITIAL_RESET_VERSION = 0L
    const val RESET_VERSION_STEP = 1L
    const val HALF_DIVISOR = 2L
    const val MIN_PROACTIVE_REFRESH_DELAY_MILLIS = 1_000L
    const val PROACTIVE_RETRY_BACKOFF_MILLIS = 30_000L
}
