package com.abhinav.kvickly.feature.worker.data.mapper

import com.abhinav.kvickly.core.network.AppError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError

internal fun toWorkerError(error: AppError): WorkerError =
    when (error) {
        is AppError.WorkerProfileNotFound -> WorkerError.ProfileNotFound(error.detail)
        is AppError.UserAlreadyExists -> WorkerError.ProfileAlreadyExists(error.detail)
        is AppError.ProfileCreationNotAllowed -> WorkerError.ProfileCreationNotAllowed(error.detail)
        is AppError.AccountSuspended -> WorkerError.AccountSuspended(error.detail)
        is AppError.WorkerAccountRequired -> WorkerError.WorkerAccountRequired(error.detail)
        is AppError.SessionExpired -> WorkerError.SessionExpired(error.detail)
        is AppError.Unauthorized -> WorkerError.Unauthorized(error.detail)
        is AppError.Forbidden -> WorkerError.Forbidden(error.detail)
        is AppError.RateLimited -> WorkerError.RateLimited(error.retryAfterSeconds, error.detail)
        is AppError.BadRequest -> WorkerError.Validation(
            detail = error.detail,
            fieldErrors = error.fieldErrors.mapNotNull { (key, value) ->
                parseWorkerField(key)?.let { field -> field to value }
            }.toMap(),
        )
        is AppError.EmptyFile -> WorkerError.EmptyFile(error.detail)
        is AppError.FileTooLarge -> WorkerError.FileTooLarge(error.detail)
        is AppError.InvalidFileType -> WorkerError.InvalidFileType(error.detail)
        is AppError.FileReadError -> WorkerError.FileReadError(error.detail)
        is AppError.StorageError -> WorkerError.StorageError(error.detail)
        is AppError.AlreadyVerified -> WorkerError.AlreadyVerified(error.detail)
        is AppError.VerificationNotFound -> WorkerError.VerificationNotFound(error.detail)
        is AppError.DigiLockerNotAuthenticated -> WorkerError.DigiLockerNotAuthenticated(error.detail)
        is AppError.KycProviderError -> WorkerError.KycProviderError(error.detail)
        is AppError.Conflict -> WorkerError.ProfileAlreadyExists(error.detail)
        is AppError.ServerError -> WorkerError.Server(error.detail)
        is AppError.OtpInvalid -> WorkerError.Unknown(error.detail)
        is AppError.OtpExpired -> WorkerError.Unknown(error.detail)
        is AppError.OtpResendCooldown -> WorkerError.Unknown(error.detail)
        is AppError.RoleMismatch -> WorkerError.Unknown(error.detail)
        is AppError.TokenConflict -> WorkerError.Server(error.detail)
        is AppError.UserNotFound -> WorkerError.Unknown(error.detail)
        is AppError.Unknown -> WorkerError.Unknown(error.detail)
    }
