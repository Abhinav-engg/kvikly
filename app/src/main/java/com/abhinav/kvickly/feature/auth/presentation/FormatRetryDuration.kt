package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.AuthConstants

internal fun formatRetryDuration(seconds: Long): UiText {
    val safeSeconds = seconds.coerceAtLeast(AuthConstants.MIN_RETRY_SECONDS)
    if (safeSeconds < AuthConstants.SECONDS_PER_MINUTE) {
        return UiText(R.string.duration_seconds_format, safeSeconds)
    }
    val minutes = safeSeconds / AuthConstants.SECONDS_PER_MINUTE
    val remainderSeconds = safeSeconds % AuthConstants.SECONDS_PER_MINUTE
    return if (remainderSeconds == AuthConstants.ZERO_SECONDS) {
        UiText(R.string.duration_minutes_format, minutes)
    } else {
        UiText(R.string.duration_minutes_seconds_format, minutes, remainderSeconds)
    }
}
