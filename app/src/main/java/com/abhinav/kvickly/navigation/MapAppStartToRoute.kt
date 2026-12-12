package com.abhinav.kvickly.navigation

import com.abhinav.kvickly.feature.auth.presentation.AppStartDestination

internal fun mapAppStartToRoute(startDestination: AppStartDestination): AppRoute =
    when (startDestination) {
        is AppStartDestination.PostLogin -> mapPostLoginToRoute(startDestination.destination)
        AppStartDestination.OtpVerification -> AppRoute.OtpVerification
        AppStartDestination.Guest -> AppRoute.Home
        is AppStartDestination.PhoneEntry -> {
            if (startDestination.prefilledPhone == null && startDestination.noticeMessage == null) {
                AppRoute.RoleSelection()
            } else {
                AppRoute.PhoneAuth(
                    roleName = startDestination.prefilledRole?.name,
                    prefilledPhone = startDestination.prefilledPhone,
                    prefilledCountryCode = startDestination.prefilledCountryCode,
                    noticeResId = startDestination.noticeMessage?.resId,
                )
            }
        }
    }
