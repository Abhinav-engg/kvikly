package com.abhinav.kvickly.feature.auth.domain.models

sealed interface AuthError {
    data object InvalidPhone : AuthError

    data object InvalidOtpFormat : AuthError

    data class OtpInvalid(
        val attemptsRemaining: Int? = null,
        val detail: String? = null,
    ) : AuthError

    data class OtpExpired(
        val detail: String? = null,
    ) : AuthError

    data class ResendCooldown(
        val retryAfterSeconds: Long? = null,
        val detail: String? = null,
    ) : AuthError

    data class RateLimited(
        val retryAfterSeconds: Long? = null,
        val detail: String? = null,
    ) : AuthError

    data class LockedOut(
        val retryAfterSeconds: Long,
        val detail: String? = null,
    ) : AuthError

    data class AccountSuspended(
        val detail: String? = null,
    ) : AuthError

    data class RoleMismatch(
        val expectedRole: UserRole? = null,
        val actualRole: UserRole? = null,
        val detail: String? = null,
    ) : AuthError

    data class SessionExpired(
        val detail: String? = null,
    ) : AuthError

    data class UserNotFound(
        val detail: String? = null,
    ) : AuthError

    data class Unauthorized(
        val detail: String? = null,
    ) : AuthError

    data class Forbidden(
        val detail: String? = null,
    ) : AuthError

    data class BadRequest(
        val detail: String? = null,
    ) : AuthError

    data class Network(
        val isTimeout: Boolean,
    ) : AuthError

    data class Server(
        val detail: String? = null,
    ) : AuthError

    data class Unknown(
        val detail: String? = null,
    ) : AuthError
}
