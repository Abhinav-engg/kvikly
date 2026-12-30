package com.abhinav.kvickly.feature.worker.data

import com.abhinav.kvickly.core.network.ApiErrorParser
import com.abhinav.kvickly.core.network.ApiResult
import com.abhinav.kvickly.core.network.UserApi
import com.abhinav.kvickly.core.network.WorkerApi
import com.abhinav.kvickly.core.network.dto.UpdateNameRequestDto
import com.abhinav.kvickly.core.network.safeApiCall
import com.abhinav.kvickly.core.session.AuthState
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.core.session.SessionUserStatus
import com.abhinav.kvickly.feature.worker.data.mapper.toCompleteVerificationDto
import com.abhinav.kvickly.feature.worker.data.mapper.toCreateWorkerProfileDto
import com.abhinav.kvickly.feature.worker.data.mapper.toDomainInitiateVerification
import com.abhinav.kvickly.feature.worker.data.mapper.toDomainVerificationAttempt
import com.abhinav.kvickly.feature.worker.data.mapper.toDomainWorkerProfile
import com.abhinav.kvickly.feature.worker.data.mapper.toUpdateWorkerProfileDto
import com.abhinav.kvickly.feature.worker.data.mapper.toWorkerError
import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.CompleteVerificationInput
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.InitiateVerificationResult
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.MultipartBody

@Singleton
class WorkerRepositoryImpl @Inject constructor(
    private val workerApi: WorkerApi,
    private val userApi: UserApi,
    private val apiErrorParser: ApiErrorParser,
    private val sessionManager: SessionManager,
) : WorkerRepository {
    override suspend fun getProfile(): WorkerResult<WorkerProfile> =
        executeWorkerCall(
            call = { workerApi.getProfile() },
            transform = { dto -> toDomainWorkerProfile(dto, currentUserStatus()) },
        )

    override suspend fun createProfile(input: CreateWorkerProfileInput): WorkerResult<WorkerProfile> =
        executeWorkerCall(
            call = { workerApi.createProfile(toCreateWorkerProfileDto(input)) },
            transform = { dto -> toDomainWorkerProfile(dto, currentUserStatus()) },
        )

    override suspend fun updateProfile(input: UpdateWorkerProfileInput): WorkerResult<WorkerProfile> =
        executeWorkerCall(
            call = { workerApi.updateProfile(toUpdateWorkerProfileDto(input)) },
            transform = { dto -> toDomainWorkerProfile(dto, currentUserStatus()) },
        )

    override suspend fun uploadProfilePicture(filePart: MultipartBody.Part): WorkerResult<String> =
        executeWorkerCall(
            call = { workerApi.uploadProfilePicture(filePart) },
            transform = { dto -> dto.profilePictureUrl?.trim()?.takeIf { it.isNotEmpty() } },
        )

    override suspend fun updateUserName(name: String): WorkerResult<String> =
        executeWorkerCall(
            call = { userApi.updateName(UpdateNameRequestDto(name = name.trim())) },
            transform = { dto -> dto.name?.trim()?.takeIf { it.isNotEmpty() } },
        )

    override suspend fun initiateDigiLockerVerification(): WorkerResult<InitiateVerificationResult> =
        executeWorkerCall(
            call = { workerApi.initiateDigiLockerVerification() },
            transform = ::toDomainInitiateVerification,
        )

    override suspend fun completeVerification(input: CompleteVerificationInput): WorkerResult<VerificationAttempt> =
        executeWorkerCall(
            call = {
                workerApi.completeVerification(
                    verificationId = input.verificationId,
                    request = toCompleteVerificationDto(input),
                )
            },
            transform = ::toDomainVerificationAttempt,
        )

    override suspend fun getLatestVerification(): WorkerResult<VerificationAttempt> =
        executeWorkerCall(
            call = { workerApi.getLatestVerification() },
            transform = ::toDomainVerificationAttempt,
        )

    private suspend fun <T, R> executeWorkerCall(
        call: suspend () -> T,
        transform: (T) -> R?,
    ): WorkerResult<R> =
        when (val result = safeApiCall(apiErrorParser, call)) {
            is ApiResult.Success -> {
                val mapped = transform(result.data)
                if (mapped != null) WorkerResult.Success(mapped) else WorkerResult.Failure(WorkerError.Unknown())
            }
            is ApiResult.ApiError -> WorkerResult.Failure(toWorkerError(result.error))
            is ApiResult.NetworkError -> WorkerResult.Failure(WorkerError.Network(result.isTimeout))
        }

    private fun currentUserStatus(): SessionUserStatus? =
        when (val state = sessionManager.authState.value) {
            is AuthState.Authenticated -> state.user.status
            is AuthState.Blocked -> state.user?.status
            AuthState.Guest, AuthState.Loading, AuthState.OtpPending -> null
        }
}
