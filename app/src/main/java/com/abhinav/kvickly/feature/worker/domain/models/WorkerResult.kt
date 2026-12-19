package com.abhinav.kvickly.feature.worker.domain.models

sealed interface WorkerResult<out T> {
    data class Success<out T>(val data: T) : WorkerResult<T>

    data class Failure(val error: WorkerError) : WorkerResult<Nothing>
}
