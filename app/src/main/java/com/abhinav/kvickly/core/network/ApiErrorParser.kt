package com.abhinav.kvickly.core.network

import com.abhinav.kvickly.core.network.dto.ErrorDto
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class ApiErrorParser @Inject constructor(
    private val json: Json,
) {
    fun parse(
        statusCode: Int,
        errorBody: String?,
        retryAfterHeader: String?,
        dateHeader: String? = null,
        nowEpochSeconds: Long = Instant.now().epochSecond,
    ): ApiResult.ApiError {
        val errorDto = errorBody
            ?.takeIf { it.isNotBlank() }
            ?.let { body -> runCatching { json.decodeFromString<ErrorDto>(body) }.getOrNull() }
        val referenceEpochSeconds = parseHttpDateEpochSeconds(dateHeader) ?: nowEpochSeconds
        val retryAfterSeconds = (
            parseRetryAfterSeconds(retryAfterHeader, referenceEpochSeconds)
                ?: errorDto?.retryAfterSeconds
                ?: errorDto?.retryAfter
            )?.coerceAtLeast(NetworkConstants.MIN_RETRY_AFTER_SECONDS)
        val appError = mapApiError(
            statusCode = statusCode,
            errorDto = errorDto,
            retryAfterSeconds = retryAfterSeconds,
        )
        val normalizedCode = errorDto?.code?.trim()?.takeIf { it.isNotEmpty() }
        return ApiResult.ApiError(
            statusCode = statusCode,
            code = normalizedCode,
            error = appError,
            detail = errorDto?.detail,
        )
    }
}
