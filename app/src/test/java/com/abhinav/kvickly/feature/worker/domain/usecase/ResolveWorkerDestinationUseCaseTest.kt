package com.abhinav.kvickly.feature.worker.domain.usecase

import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.CompleteVerificationInput
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.InitiateVerificationResult
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttemptStatus
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import okhttp3.MultipartBody
import org.junit.Assert.assertEquals
import org.junit.Test

class ResolveWorkerDestinationUseCaseTest {
    private val pendingWorker = User(
        id = "w1",
        phone = "9876543210",
        role = UserRole.WORKER,
        status = UserStatus.PENDING_VERIFICATION,
    )

    private val activeWorker = pendingWorker.copy(status = UserStatus.ACTIVE)

    private val customer = pendingWorker.copy(role = UserRole.CUSTOMER, status = UserStatus.ACTIVE)

    private fun profile(status: WorkerVerificationStatus) = WorkerProfile(
        name = "Worker",
        gender = WorkerGender.MALE,
        dateOfBirth = LocalDate.of(1995, 1, 1),
        profilePictureUrl = null,
        alternateMobileNumber = null,
        emailId = null,
        bio = null,
        address = "12 Road",
        pincode = "110001",
        state = "Delhi",
        city = "New Delhi",
        serviceArea = null,
        verificationStatus = status,
    )

    private fun verification(status: VerificationAttemptStatus) = VerificationAttempt(
        verificationId = "v1",
        provider = "SETU_DIGILOCKER",
        status = status,
        consentedScopes = "ADHAR",
        maskedAadhaar = "xxxx-xxxx-1234",
        rejectionReason = null,
        validUpto = null,
        completedAt = null,
        createdAt = null,
    )

    private class FakeWorkerRepository(
        private val result: WorkerResult<WorkerProfile>,
        private val verificationResult: WorkerResult<VerificationAttempt> =
            WorkerResult.Failure(WorkerError.VerificationNotFound()),
    ) : WorkerRepository {
        override suspend fun getProfile(): WorkerResult<WorkerProfile> = result

        override suspend fun createProfile(input: CreateWorkerProfileInput): WorkerResult<WorkerProfile> = result

        override suspend fun updateProfile(input: UpdateWorkerProfileInput): WorkerResult<WorkerProfile> = result

        override suspend fun uploadProfilePicture(filePart: MultipartBody.Part): WorkerResult<String> =
            WorkerResult.Success("")

        override suspend fun updateUserName(name: String): WorkerResult<String> = WorkerResult.Success(name)

        override suspend fun initiateDigiLockerVerification(): WorkerResult<InitiateVerificationResult> =
            WorkerResult.Success(InitiateVerificationResult("v1", "https://example.com", ""))

        override suspend fun completeVerification(input: CompleteVerificationInput): WorkerResult<VerificationAttempt> =
            verificationResult

        override suspend fun getLatestVerification(): WorkerResult<VerificationAttempt> = verificationResult
    }

    @Test
    fun customerAlwaysGoesHome() = runBlocking {
        val useCase = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Failure(WorkerError.ProfileNotFound())),
            getCachedHasProfile = { null },
            setCachedHasProfile = {},
        )
        assertEquals(WorkerRouteDestination.HOME, useCase(customer))
    }

    @Test
    fun workerWithoutProfileGoesToOnboardingAndCachesFalse() = runBlocking {
        var cached: Boolean? = null
        val useCase = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Failure(WorkerError.ProfileNotFound())),
            getCachedHasProfile = { cached },
            setCachedHasProfile = { cached = it },
        )
        assertEquals(WorkerRouteDestination.ONBOARDING, useCase(pendingWorker))
        assertEquals(false, cached)
    }

    @Test
    fun workerWithUnverifiedProfileGoesToVerificationStatus() = runBlocking {
        var cached: Boolean? = null
        val useCase = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Success(profile(WorkerVerificationStatus.PENDING))),
            getCachedHasProfile = { cached },
            setCachedHasProfile = { cached = it },
        )
        assertEquals(WorkerRouteDestination.VERIFICATION_STATUS, useCase(pendingWorker))
        assertEquals(true, cached)
    }

    @Test
    fun verifiedWorkerGoesHome() = runBlocking {
        val useCase = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(
                result = WorkerResult.Success(profile(WorkerVerificationStatus.VERIFIED)),
                verificationResult = WorkerResult.Success(verification(VerificationAttemptStatus.VERIFIED)),
            ),
            getCachedHasProfile = { null },
            setCachedHasProfile = {},
        )
        assertEquals(WorkerRouteDestination.HOME, useCase(activeWorker))
    }

    @Test
    fun workerWithManualReviewVerificationGoesToVerificationStatus() = runBlocking {
        val useCase = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(
                result = WorkerResult.Success(profile(WorkerVerificationStatus.PENDING)),
                verificationResult = WorkerResult.Success(verification(VerificationAttemptStatus.MANUAL_REVIEW)),
            ),
            getCachedHasProfile = { true },
            setCachedHasProfile = {},
        )
        assertEquals(WorkerRouteDestination.VERIFICATION_STATUS, useCase(activeWorker))
    }

    @Test
    fun offlineUnverifiedWorkerNeverGoesHome() = runBlocking {
        val onboardingFallback = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Failure(WorkerError.Network(isTimeout = false))),
            getCachedHasProfile = { false },
            setCachedHasProfile = {},
        )
        val statusFallback = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Failure(WorkerError.Network(isTimeout = false))),
            getCachedHasProfile = { true },
            setCachedHasProfile = {},
        )
        val unknownFallback = ResolveWorkerDestinationUseCase(
            workerRepository = FakeWorkerRepository(WorkerResult.Failure(WorkerError.Network(isTimeout = false))),
            getCachedHasProfile = { null },
            setCachedHasProfile = {},
        )
        assertEquals(WorkerRouteDestination.ONBOARDING, onboardingFallback(pendingWorker))
        assertEquals(WorkerRouteDestination.VERIFICATION_STATUS, statusFallback(pendingWorker))
        assertEquals(WorkerRouteDestination.ONBOARDING, unknownFallback(pendingWorker))
    }
}
