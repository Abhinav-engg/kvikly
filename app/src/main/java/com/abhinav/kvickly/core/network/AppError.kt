package com.abhinav.kvickly.core.network

sealed interface AppError {
    data class OtpInvalid(
        val attemptsRemaining: Int? = null,
        val detail: String? = null,
    ) : AppError

    data class OtpExpired(
        val detail: String? = null,
    ) : AppError

    data class OtpResendCooldown(
        val retryAfterSeconds: Long? = null,
        val detail: String? = null,
    ) : AppError

    data class RateLimited(
        val retryAfterSeconds: Long? = null,
        val detail: String? = null,
    ) : AppError

    data class AccountSuspended(
        val detail: String? = null,
    ) : AppError

    data class RoleMismatch(
        val detail: String? = null,
    ) : AppError

    data class SessionExpired(
        val code: String? = null,
        val detail: String? = null,
    ) : AppError

    data class TokenConflict(
        val detail: String? = null,
    ) : AppError

    data class UserNotFound(
        val detail: String? = null,
    ) : AppError

    data class Unauthorized(
        val code: String? = null,
        val detail: String? = null,
    ) : AppError

    data class Forbidden(
        val code: String? = null,
        val detail: String? = null,
    ) : AppError

    data class BadRequest(
        val code: String? = null,
        val detail: String? = null,
    ) : AppError

    data class ServerError(
        val statusCode: Int,
        val code: String? = null,
        val detail: String? = null,
    ) : AppError

    data class Unknown(
        val statusCode: Int,
        val code: String? = null,
        val detail: String? = null,
    ) : AppError
}
