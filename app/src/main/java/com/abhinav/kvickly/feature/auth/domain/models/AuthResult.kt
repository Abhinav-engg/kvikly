package com.abhinav.kvickly.feature.auth.domain.models

sealed interface AuthResult<out T> {
    data class Success<out T>(val data: T) : AuthResult<T>

    data class Failure(val error: AuthError) : AuthResult<Nothing>
}
