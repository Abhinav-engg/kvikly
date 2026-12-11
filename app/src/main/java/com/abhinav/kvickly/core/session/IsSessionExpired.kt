package com.abhinav.kvickly.core.session

internal fun isSessionExpired(
    refreshExpiresAtMillis: Long,
    sessionExpiresAtMillis: Long,
    nowMillis: Long,
): Boolean =
    refreshExpiresAtMillis <= SessionConstants.ZERO_MILLIS ||
        sessionExpiresAtMillis <= SessionConstants.ZERO_MILLIS ||
        nowMillis >= refreshExpiresAtMillis ||
        nowMillis >= sessionExpiresAtMillis
