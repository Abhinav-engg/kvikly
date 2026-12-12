package com.abhinav.kvickly.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhinav.kvickly.core.session.SessionManager
import com.abhinav.kvickly.feature.auth.domain.models.StartDestination
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.usecase.ResolveStartDestinationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface AppStartDestination {
    data class PostLogin(val destination: PostLoginDestination) : AppStartDestination

    data object OtpVerification : AppStartDestination

    data object Guest : AppStartDestination

    data class PhoneEntry(
        val prefilledPhone: String? = null,
        val prefilledCountryCode: String? = null,
        val prefilledRole: UserRole? = null,
        val noticeMessage: UiText? = null,
    ) : AppStartDestination
}

sealed interface AppStartUiState {
    data object Loading : AppStartUiState

    data class Ready(val destination: AppStartDestination) : AppStartUiState
}

@HiltViewModel
class AppStartViewModel @Inject constructor(
    private val resolveStartDestinationUseCase: ResolveStartDestinationUseCase,
    sessionManager: SessionManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow<AppStartUiState>(AppStartUiState.Loading)
    val uiState: StateFlow<AppStartUiState> = _uiState.asStateFlow()

    val forcedLogoutMessages: Flow<UiText> =
        sessionManager.forcedLogoutEvents.map(AuthErrorMessages::fromForcedLogout)

    val isSplashVisible: Boolean
        get() = _uiState.value is AppStartUiState.Loading

    init {
        resolveInitialDestination()
    }

    private fun resolveInitialDestination() {
        viewModelScope.launch {
            val destination = try {
                resolveStartDestinationUseCase()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                StartDestination.PhoneEntry()
            }
            _uiState.value = AppStartUiState.Ready(mapStartDestination(destination))
        }
    }
}
