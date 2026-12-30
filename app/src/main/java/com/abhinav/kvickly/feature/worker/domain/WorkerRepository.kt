package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.domain.models.CompleteVerificationInput
import com.abhinav.kvickly.feature.worker.domain.models.CreateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.InitiateVerificationResult
import com.abhinav.kvickly.feature.worker.domain.models.UpdateWorkerProfileInput
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt
import com.abhinav.kvickly.feature.worker.domain.models.WorkerProfile
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import okhttp3.MultipartBody

interface WorkerRepository {
    suspend fun getProfile(): WorkerResult<WorkerProfile>

    suspend fun createProfile(input: CreateWorkerProfileInput): WorkerResult<WorkerProfile>

    suspend fun updateProfile(input: UpdateWorkerProfileInput): WorkerResult<WorkerProfile>

    suspend fun uploadProfilePicture(filePart: MultipartBody.Part): WorkerResult<String>

    suspend fun updateUserName(name: String): WorkerResult<String>

    suspend fun initiateDigiLockerVerification(): WorkerResult<InitiateVerificationResult>

    suspend fun completeVerification(input: CompleteVerificationInput): WorkerResult<VerificationAttempt>

    suspend fun getLatestVerification(): WorkerResult<VerificationAttempt>
}
