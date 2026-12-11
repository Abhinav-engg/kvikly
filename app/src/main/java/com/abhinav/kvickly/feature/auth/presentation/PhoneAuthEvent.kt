package com.abhinav.kvickly.feature.auth.presentation

sealed interface PhoneAuthEvent {
    data object NavigateToOtp : PhoneAuthEvent

    data object NavigateToGuestHome : PhoneAuthEvent
}
