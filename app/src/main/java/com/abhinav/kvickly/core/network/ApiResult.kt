package com.abhinav.kvickly.core.network

sealed interface ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>

    data class ApiError(
        val statusCode: Int,
        val code: String?,
        val error: AppError,
        val detail: String? = null,
    ) : ApiResult<Nothing>

    data class NetworkError(
        val isTimeout: Boolean,
        val cause: Throwable,
    ) : ApiResult<Nothing>
}
