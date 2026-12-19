package com.abhinav.kvickly.feature.worker.domain

import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult

interface ProfilePicturePreparer {
    suspend fun prepare(uriString: String): WorkerResult<PreparedProfilePicture>
}
