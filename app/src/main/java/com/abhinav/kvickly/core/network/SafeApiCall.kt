package com.abhinav.kvickly.core.network

import java.io.IOException
import java.io.InterruptedIOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

suspend fun <T> safeApiCall(
    errorParser: ApiErrorParser,
    call: suspend () -> T,
): ApiResult<T> =
    try {
        ApiResult.Success(call())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (httpException: HttpException) {
        val response = httpException.response()
        val errorBody = runCatching { response?.errorBody()?.string() }.getOrNull()
        val headers = response?.headers()
        errorParser.parse(
            statusCode = httpException.code(),
            errorBody = errorBody,
            retryAfterHeader = headers?.get(NetworkConstants.HEADER_RETRY_AFTER),
            dateHeader = headers?.get(NetworkConstants.HEADER_DATE),
        )
    } catch (ioException: IOException) {
        ApiResult.NetworkError(
            isTimeout = ioException is InterruptedIOException,
            cause = ioException,
        )
    } catch (serializationException: SerializationException) {
        ApiResult.ApiError(
            statusCode = NetworkConstants.HTTP_INVALID_RESPONSE,
            code = null,
            error = AppError.Unknown(
                statusCode = NetworkConstants.HTTP_INVALID_RESPONSE,
                detail = serializationException.message,
            ),
            detail = serializationException.message,
        )
    }
