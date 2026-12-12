package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        try {
            withTimeoutOrNull(AuthConstants.LOGOUT_REMOTE_TIMEOUT_MS) {
                runCatching { authRepository.logoutRemote() }
                    .onFailure { throwable ->
                        if (throwable is CancellationException) throw throwable
                    }
            }
        } finally {
            withContext(NonCancellable) {
                authRepository.clearLocalAuthState()
            }
        }
    }
}
