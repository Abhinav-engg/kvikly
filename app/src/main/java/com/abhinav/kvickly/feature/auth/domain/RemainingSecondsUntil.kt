package com.abhinav.kvickly.feature.auth.domain

import com.abhinav.kvickly.feature.auth.AuthConstants

internal fun remainingSecondsUntil(
    targetMillis: Long,
    nowMillis: Long,
): Long {
    val remainingMillis = targetMillis - nowMillis
    if (remainingMillis <= AuthConstants.ZERO_MILLIS) return AuthConstants.ZERO_SECONDS
    return (remainingMillis + AuthConstants.CEIL_ROUNDING_OFFSET_MILLIS) /
        AuthConstants.MILLIS_PER_SECOND
}
