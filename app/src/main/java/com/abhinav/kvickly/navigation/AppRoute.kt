package com.abhinav.kvickly.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object AuthGraph : AppRoute

    @Serializable
    data object PhoneAuth : AppRoute

    @Serializable
    data class OtpVerification(
        val countryCode: String,
        val phoneNumber: String,
    ) : AppRoute

    @Serializable
    data object Home : AppRoute
}
