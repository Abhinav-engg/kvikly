package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.ErrorDto

internal fun mapApiError(
    statusCode: Int,
    errorDto: ErrorDto?,
    retryAfterSeconds: Long?,
): AppError {
    val code = errorDto?.code?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
    val detail = errorDto?.detail
    val fieldErrors = errorDto?.fieldErrors ?: errorDto?.errors ?: emptyMap()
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
        NetworkConstants.ERROR_WORKER_PROFILE_NOT_FOUND,
        NetworkConstants.ERROR_WORKER_NOT_FOUND,
        -> AppError.WorkerProfileNotFound(detail)
        NetworkConstants.ERROR_PROFILE_CREATION_NOT_ALLOWED -> AppError.ProfileCreationNotAllowed(detail)
        NetworkConstants.ERROR_USER_ALREADY_EXISTS -> AppError.UserAlreadyExists(detail)
        NetworkConstants.ERROR_WORKER_ACCOUNT_REQUIRED -> AppError.WorkerAccountRequired(detail)
        NetworkConstants.ERROR_EMPTY_FILE -> AppError.EmptyFile(detail)
        NetworkConstants.ERROR_FILE_TOO_LARGE -> AppError.FileTooLarge(detail)
        NetworkConstants.ERROR_INVALID_FILE_TYPE -> AppError.InvalidFileType(detail)
        NetworkConstants.ERROR_STORAGE_ERROR -> AppError.StorageError(detail)
        NetworkConstants.ERROR_FILE_READ_ERROR -> AppError.FileReadError(detail)
        NetworkConstants.ERROR_ALREADY_VERIFIED -> AppError.AlreadyVerified(detail)
        NetworkConstants.ERROR_VERIFICATION_NOT_FOUND -> AppError.VerificationNotFound(detail)
        NetworkConstants.ERROR_DIGILOCKER_NOT_AUTHENTICATED -> AppError.DigiLockerNotAuthenticated(detail)
        NetworkConstants.ERROR_KYC_PROVIDER_ERROR -> AppError.KycProviderError(detail)
        else -> when (statusCode) {
            NetworkConstants.HTTP_TOO_MANY_REQUESTS -> AppError.RateLimited(retryAfterSeconds, detail)
            NetworkConstants.HTTP_UNAUTHORIZED -> AppError.Unauthorized(code, detail)
            NetworkConstants.HTTP_FORBIDDEN -> AppError.Forbidden(code, detail)
            NetworkConstants.HTTP_CONFLICT -> AppError.Conflict(code, detail)
            NetworkConstants.HTTP_BAD_REQUEST,
            NetworkConstants.HTTP_UNPROCESSABLE_ENTITY,
            -> AppError.BadRequest(code, detail, fieldErrors)
            in NetworkConstants.HTTP_SERVER_ERROR_MIN..NetworkConstants.HTTP_SERVER_ERROR_MAX -> {
                AppError.ServerError(statusCode, code, detail)
            }
            else -> AppError.Unknown(statusCode, code, detail)
        }
    }
}
