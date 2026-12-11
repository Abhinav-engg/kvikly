package com.abhinav.kvickly.core.session

import com.abhinav.kvickly.core.network.NetworkConstants

internal fun computeProactiveRefreshDelayMillis(
    expiresAtMillis: Long,
    nowMillis: Long,
    totalTtlMillis: Long? = null,
    leewaySeconds: Long = NetworkConstants.PROACTIVE_REFRESH_LEEWAY_SECONDS,
): Long {
    val remainingMillis = expiresAtMillis - nowMillis
    if (remainingMillis <= SessionConstants.ZERO_MILLIS) {
        return SessionConstants.ZERO_MILLIS
    }
    val configuredLeewayMillis = leewaySeconds.coerceAtLeast(NetworkConstants.ZERO_SECONDS) *
        NetworkConstants.MILLIS_PER_SECOND
    val effectiveLeewayMillis = if (totalTtlMillis != null && totalTtlMillis > SessionConstants.ZERO_MILLIS) {
        minOf(configuredLeewayMillis, totalTtlMillis / SessionConstants.HALF_DIVISOR)
    } else {
        configuredLeewayMillis
    }
    return (remainingMillis - effectiveLeewayMillis).coerceAtLeast(SessionConstants.ZERO_MILLIS)
}
