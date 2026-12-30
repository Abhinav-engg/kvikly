package com.abhinav.kvickly.feature.worker.domain.usecase

import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.VerificationAttempt
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import javax.inject.Inject

class GetLatestVerificationUseCase @Inject constructor(
    private val workerRepository: WorkerRepository,
) {
    suspend operator fun invoke(): WorkerResult<VerificationAttempt> =
        workerRepository.getLatestVerification()
}
