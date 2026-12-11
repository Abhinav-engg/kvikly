package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.domain.models.UserRole

sealed interface OtpEvent {
    data class NavigateAfterLogin(
        val destination: PostLoginDestination,
        val roleMismatchMessage: UiText? = null,
    ) : OtpEvent

    data class NavigateBackToPhone(
        val phoneNumber: String,
        val countryCode: String,
        val role: UserRole?,
        val expiredNotice: Boolean = false,
    ) : OtpEvent

    data object RefocusOtpInput : OtpEvent
}
