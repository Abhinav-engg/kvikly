package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.ErrorDto

internal fun mapApiError(
    statusCode: Int,
    errorDto: ErrorDto?,
    retryAfterSeconds: Long?,
): AppError {
    val code = errorDto?.code?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
    val detail = errorDto?.detail
    return when (code) {
        NetworkConstants.ERROR_OTP_INVALID -> AppError.OtpInvalid(errorDto.attemptsRemaining, detail)
        NetworkConstants.ERROR_OTP_EXPIRED -> AppError.OtpExpired(detail)
        NetworkConstants.ERROR_OTP_RESEND_COOLDOWN -> AppError.OtpResendCooldown(retryAfterSeconds, detail)
        NetworkConstants.ERROR_OTP_RATE_LIMITED -> AppError.RateLimited(retryAfterSeconds, detail)
        NetworkConstants.ERROR_ACCOUNT_SUSPENDED -> AppError.AccountSuspended(detail)
        NetworkConstants.ERROR_ROLE_MISMATCH -> AppError.RoleMismatch(detail)
        NetworkConstants.ERROR_REFRESH_TOKEN_INVALID,
        NetworkConstants.ERROR_REFRESH_TOKEN_REUSED,
        NetworkConstants.ERROR_REFRESH_TOKEN_EXPIRED,
        -> AppError.SessionExpired(code, detail)
        NetworkConstants.ERROR_REFRESH_TOKEN_CONFLICT -> AppError.TokenConflict(detail)
        NetworkConstants.ERROR_USER_NOT_FOUND -> AppError.UserNotFound(detail)
        else -> when (statusCode) {
            NetworkConstants.HTTP_TOO_MANY_REQUESTS -> AppError.RateLimited(retryAfterSeconds, detail)
            NetworkConstants.HTTP_UNAUTHORIZED -> AppError.Unauthorized(code, detail)
            NetworkConstants.HTTP_FORBIDDEN -> AppError.Forbidden(code, detail)
            NetworkConstants.HTTP_BAD_REQUEST -> AppError.BadRequest(code, detail)
            in NetworkConstants.HTTP_SERVER_ERROR_MIN..NetworkConstants.HTTP_SERVER_ERROR_MAX -> {
                AppError.ServerError(statusCode, code, detail)
            }
            else -> AppError.Unknown(statusCode, code, detail)
        }
    }
}
