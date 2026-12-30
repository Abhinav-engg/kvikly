package com.abhinav.kvickly.feature.worker.domain.models

sealed interface WorkerError {
    data class Network(val isTimeout: Boolean) : WorkerError

    data class ProfileNotFound(val detail: String? = null) : WorkerError

    data class ProfileAlreadyExists(val detail: String? = null) : WorkerError

    data class ProfileCreationNotAllowed(val detail: String? = null) : WorkerError

    data class AccountSuspended(val detail: String? = null) : WorkerError

    data class WorkerAccountRequired(val detail: String? = null) : WorkerError

    data class SessionExpired(val detail: String? = null) : WorkerError

    data class Unauthorized(val detail: String? = null) : WorkerError

    data class Forbidden(val detail: String? = null) : WorkerError

    data class RateLimited(
        val retryAfterSeconds: Long? = null,
        val detail: String? = null,
    ) : WorkerError

    data class Validation(
        val detail: String? = null,
        val fieldErrors: Map<WorkerField, String> = emptyMap(),
    ) : WorkerError

    data class EmptyFile(val detail: String? = null) : WorkerError

    data class FileTooLarge(val detail: String? = null) : WorkerError

    data class InvalidFileType(val detail: String? = null) : WorkerError

    data class FileReadError(val detail: String? = null) : WorkerError

    data class StorageError(val detail: String? = null) : WorkerError

    data class AlreadyVerified(val detail: String? = null) : WorkerError

    data class VerificationNotFound(val detail: String? = null) : WorkerError

    data class DigiLockerNotAuthenticated(val detail: String? = null) : WorkerError

    data class KycProviderError(val detail: String? = null) : WorkerError

    data class Server(val detail: String? = null) : WorkerError

    data class Unknown(val detail: String? = null) : WorkerError
}
