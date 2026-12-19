package com.abhinav.kvickly.feature.worker.domain.usecase

import com.abhinav.kvickly.feature.worker.domain.ProfilePicturePreparer
import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import javax.inject.Inject

class UploadProfilePictureUseCase @Inject constructor(
    private val profilePicturePreparer: ProfilePicturePreparer,
    private val workerRepository: WorkerRepository,
) {
    suspend operator fun invoke(uriString: String): WorkerResult<String> =
        when (val prepared = profilePicturePreparer.prepare(uriString)) {
            is WorkerResult.Success -> workerRepository.uploadProfilePicture(prepared.data.filePart)
            is WorkerResult.Failure -> prepared
        }
}
