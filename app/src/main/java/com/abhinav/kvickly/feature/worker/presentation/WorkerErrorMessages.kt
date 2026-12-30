package com.abhinav.kvickly.feature.worker.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.auth.presentation.formatRetryDuration
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError

object WorkerErrorMessages {
    fun fromError(error: WorkerError): UiText =
        when (error) {
            is WorkerError.Network -> if (error.isTimeout) {
                UiText(R.string.auth_error_timeout)
            } else {
                UiText(R.string.auth_error_offline)
            }
            is WorkerError.ProfileNotFound -> UiText(R.string.worker_error_profile_not_found)
            is WorkerError.ProfileAlreadyExists -> UiText(R.string.worker_error_profile_already_exists)
            is WorkerError.ProfileCreationNotAllowed -> UiText(R.string.worker_error_creation_not_allowed)
            is WorkerError.AccountSuspended -> UiText(R.string.auth_account_suspended)
            is WorkerError.WorkerAccountRequired -> UiText(R.string.worker_error_account_required)
            is WorkerError.SessionExpired -> UiText(R.string.auth_error_session_expired)
            is WorkerError.Unauthorized -> UiText(R.string.auth_error_unauthorized)
            is WorkerError.Forbidden -> UiText(R.string.auth_error_forbidden)
            is WorkerError.RateLimited -> if (error.retryAfterSeconds != null &&
                error.retryAfterSeconds > AuthConstants.ZERO_SECONDS
            ) {
                UiText(R.string.auth_rate_limited_with_time, formatRetryDuration(error.retryAfterSeconds))
            } else {
                UiText(R.string.auth_rate_limited)
            }
            is WorkerError.Validation -> UiText(R.string.auth_error_bad_request)
            is WorkerError.EmptyFile -> UiText(R.string.worker_error_empty_file)
            is WorkerError.FileTooLarge -> UiText(R.string.worker_error_file_too_large)
            is WorkerError.InvalidFileType -> UiText(R.string.worker_error_invalid_file_type)
            is WorkerError.FileReadError -> UiText(R.string.worker_error_file_read)
            is WorkerError.StorageError -> UiText(R.string.worker_error_storage)
            is WorkerError.AlreadyVerified -> UiText(R.string.worker_verify_error_already_verified)
            is WorkerError.VerificationNotFound -> UiText(R.string.worker_verify_error_not_found)
            is WorkerError.DigiLockerNotAuthenticated -> UiText(R.string.worker_verify_error_not_authenticated)
            is WorkerError.KycProviderError -> UiText(R.string.worker_verify_error_provider)
            is WorkerError.Server -> UiText(R.string.worker_error_server)
            is WorkerError.Unknown -> UiText(R.string.worker_error_unknown)
        }
}
