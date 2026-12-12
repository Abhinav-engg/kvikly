package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.AuthConstants
import com.abhinav.kvickly.feature.auth.domain.models.UserRole

data class PhoneAuthUiState(
    val phoneNumber: String = "",
    val countryCode: String = AuthConstants.DEFAULT_COUNTRY_CODE,
    val selectedRole: UserRole? = null,
    val isPhoneValid: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSkipping: Boolean = false,
    val isOffline: Boolean = false,
    val fromGuestProfile: Boolean = false,
    val errorMessage: UiText? = null,
    val noticeMessage: UiText? = null,
) {
    val canSubmit: Boolean
        get() = isPhoneValid && !isSubmitting && !isSkipping
}
