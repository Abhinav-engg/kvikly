package com.abhinav.kvickly.feature.worker.domain.usecase

import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import javax.inject.Inject

class UpdateUserNameUseCase @Inject constructor(
    private val workerRepository: WorkerRepository,
) {
    suspend operator fun invoke(name: String): WorkerResult<String> =
        workerRepository.updateUserName(name.trim())
}
