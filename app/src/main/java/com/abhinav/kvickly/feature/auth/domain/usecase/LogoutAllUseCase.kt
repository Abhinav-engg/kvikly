package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.AuthResult
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LogoutAllUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): AuthResult<Unit> {
        val result = withTimeoutOrNull(AuthConstants.LOGOUT_REMOTE_TIMEOUT_MS) {
            authRepository.logoutAllRemote()
        } ?: return AuthResult.Failure(AuthError.Network(isTimeout = true))

        val shouldClearLocalState = result is AuthResult.Success ||
            (result is AuthResult.Failure &&
                (result.error is AuthError.SessionExpired || result.error is AuthError.Unauthorized))
        if (shouldClearLocalState) {
            withContext(NonCancellable) {
                authRepository.clearLocalAuthState()
            }
            return AuthResult.Success(Unit)
        }
        return result
    }
}
