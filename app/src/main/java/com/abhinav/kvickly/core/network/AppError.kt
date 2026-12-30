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

    data class WorkerProfileNotFound(
        val detail: String? = null,
    ) : AppError

    data class ProfileCreationNotAllowed(
        val detail: String? = null,
    ) : AppError

    data class UserAlreadyExists(
        val detail: String? = null,
    ) : AppError

    data class WorkerAccountRequired(
        val detail: String? = null,
    ) : AppError

    data class EmptyFile(
        val detail: String? = null,
    ) : AppError

    data class FileTooLarge(
        val detail: String? = null,
    ) : AppError

    data class InvalidFileType(
        val detail: String? = null,
    ) : AppError

    data class StorageError(
        val detail: String? = null,
    ) : AppError

    data class FileReadError(
        val detail: String? = null,
    ) : AppError

    data class AlreadyVerified(
        val detail: String? = null,
    ) : AppError

    data class VerificationNotFound(
        val detail: String? = null,
    ) : AppError

    data class DigiLockerNotAuthenticated(
        val detail: String? = null,
    ) : AppError

    data class KycProviderError(
        val detail: String? = null,
    ) : AppError

    data class Conflict(
        val code: String? = null,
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
        val fieldErrors: Map<String, String> = emptyMap(),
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
