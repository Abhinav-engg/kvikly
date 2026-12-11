package com.abhinav.kvickly.feature.auth.domain.usecase

import com.abhinav.kvickly.feature.auth.domain.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        try {
            runCatching { authRepository.logoutRemote() }
                .onFailure { throwable ->
                    if (throwable is CancellationException) throw throwable
                }
        } finally {
            withContext(NonCancellable) {
                authRepository.clearLocalAuthState()
            }
        }
    }
}
