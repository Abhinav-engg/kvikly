package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.domain.models.StartDestination

internal fun mapStartDestination(startDestination: StartDestination): AppStartDestination =
    when (startDestination) {
        is StartDestination.Authenticated ->
            AppStartDestination.PostLogin(PostLoginRouter.route(startDestination.user))
        is StartDestination.WorkerOnboarding ->
            AppStartDestination.PostLogin(PostLoginDestination.WorkerOnboarding(startDestination.user))
        is StartDestination.WorkerVerificationStatus ->
            AppStartDestination.PostLogin(PostLoginDestination.WorkerVerificationStatus(startDestination.user))
        is StartDestination.Blocked ->
            AppStartDestination.PostLogin(PostLoginRouter.route(startDestination.reason, startDestination.user))
        is StartDestination.OtpVerification -> AppStartDestination.OtpVerification
        StartDestination.Guest -> AppStartDestination.Guest
        is StartDestination.PhoneEntry -> {
            val notice = when {
                startDestination.showOtpExpiredNotice -> UiText(R.string.otp_expired_request_new)
                startDestination.showSessionExpiredNotice -> UiText(R.string.auth_error_session_expired)
                else -> null
            }
            AppStartDestination.PhoneEntry(
                prefilledPhone = startDestination.prefilledPhone,
                prefilledCountryCode = startDestination.prefilledCountryCode,
                prefilledRole = startDestination.prefilledRole,
                noticeMessage = notice,
            )
        }
    }
