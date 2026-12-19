package com.abhinav.kvickly.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object Onboarding : AppRoute

    @Serializable
    data class RoleSelection(
        val isPostLogin: Boolean = false,
        val fromGuestProfile: Boolean = false,
    ) : AppRoute

    @Serializable
    data class PhoneAuth(
        val roleName: String? = null,
        val prefilledPhone: String? = null,
        val prefilledCountryCode: String? = null,
        val noticeResId: Int? = null,
        val fromGuestProfile: Boolean = false,
    ) : AppRoute

    @Serializable
    data object OtpVerification : AppRoute

    @Serializable
    data class AccountStatus(
        val status: String,
    ) : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Profile : AppRoute

    @Serializable
    data object WorkerOnboarding : AppRoute

    @Serializable
    data object WorkerVerificationStatus : AppRoute

    @Serializable
    data object LanguageSelection : AppRoute
}
