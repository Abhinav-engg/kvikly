package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.network.ForcedLogoutReason
import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.AuthError
import com.abhinav.kvickly.feature.auth.domain.models.RoleMismatch

object AuthErrorMessages {
    fun fromError(error: AuthError): UiText =
        when (error) {
            AuthError.InvalidPhone -> UiText(R.string.auth_error_invalid_phone)
            AuthError.InvalidOtpFormat -> UiText(R.string.auth_error_invalid_otp_format)
            is AuthError.OtpInvalid -> mapOtpInvalid(error.attemptsRemaining)
            is AuthError.OtpExpired -> UiText(R.string.otp_expired_request_new)
            is AuthError.ResendCooldown -> mapWithOptionalRetry(
                retryAfterSeconds = error.retryAfterSeconds,
                withTimeResId = R.string.otp_resend_cooldown_with_time,
                fallbackResId = R.string.otp_resend_cooldown,
            )
            is AuthError.RateLimited -> mapWithOptionalRetry(
                retryAfterSeconds = error.retryAfterSeconds,
                withTimeResId = R.string.auth_rate_limited_with_time,
                fallbackResId = R.string.auth_rate_limited,
            )
            is AuthError.LockedOut -> if (error.retryAfterSeconds > AuthConstants.ZERO_SECONDS) {
                UiText(R.string.auth_locked_with_time, formatRetryDuration(error.retryAfterSeconds))
            } else {
                UiText(R.string.otp_max_attempts_reached)
            }
            is AuthError.AccountSuspended -> UiText(R.string.auth_account_suspended)
            is AuthError.RoleMismatch -> if (error.expectedRole != null && error.actualRole != null) {
                UiText(
                    R.string.auth_error_role_mismatch_roles,
                    roleLabel(error.actualRole),
                    roleLabel(error.expectedRole),
                )
            } else {
                UiText(R.string.auth_error_role_mismatch)
            }
            is AuthError.SessionExpired -> UiText(R.string.auth_error_session_expired)
            is AuthError.UserNotFound -> UiText(R.string.auth_error_user_not_found)
            is AuthError.Unauthorized -> UiText(R.string.auth_error_unauthorized)
            is AuthError.Forbidden -> UiText(R.string.auth_error_forbidden)
            is AuthError.BadRequest -> UiText(R.string.auth_error_bad_request)
            is AuthError.Network -> if (error.isTimeout) {
                UiText(R.string.auth_error_timeout)
            } else {
                UiText(R.string.auth_error_offline)
            }
            is AuthError.Server, is AuthError.Unknown -> UiText(R.string.auth_error_neutral_retry)
        }

    fun fromForcedLogout(reason: ForcedLogoutReason): UiText =
        when (reason) {
            ForcedLogoutReason.SESSION_EXPIRED -> UiText(R.string.auth_error_session_expired)
            ForcedLogoutReason.ACCOUNT_SUSPENDED -> UiText(R.string.auth_account_suspended)
            ForcedLogoutReason.UNAUTHORIZED -> UiText(R.string.auth_error_unauthorized)
        }

    fun fromRoleMismatch(mismatch: RoleMismatch): UiText =
        UiText(
            R.string.auth_error_role_mismatch_roles,
            roleLabel(mismatch.actualRole),
            roleLabel(mismatch.expectedRole),
        )

    private fun mapOtpInvalid(attemptsRemaining: Int?): UiText =
        when {
            attemptsRemaining == null -> UiText(R.string.otp_incorrect)
            attemptsRemaining <= AuthConstants.ZERO_ATTEMPTS -> UiText(R.string.otp_max_attempts_reached)
            attemptsRemaining == AuthConstants.SINGLE_ATTEMPT -> UiText(R.string.otp_incorrect_one_attempt_left)
            else -> UiText(R.string.otp_incorrect_attempts_left, attemptsRemaining)
        }

    private fun mapWithOptionalRetry(
        retryAfterSeconds: Long?,
        withTimeResId: Int,
        fallbackResId: Int,
    ): UiText =
        if (retryAfterSeconds != null && retryAfterSeconds > AuthConstants.ZERO_SECONDS) {
            UiText(withTimeResId, formatRetryDuration(retryAfterSeconds))
        } else {
            UiText(fallbackResId)
        }
}
