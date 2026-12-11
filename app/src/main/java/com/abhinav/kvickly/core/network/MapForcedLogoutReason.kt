package com.abhinav.kvickly.core.network

internal fun mapForcedLogoutReason(
    statusCode: Int,
    error: AppError,
): ForcedLogoutReason = when {
    error is AppError.AccountSuspended -> ForcedLogoutReason.ACCOUNT_SUSPENDED
    statusCode == NetworkConstants.HTTP_FORBIDDEN -> ForcedLogoutReason.UNAUTHORIZED
    else -> ForcedLogoutReason.SESSION_EXPIRED
}
