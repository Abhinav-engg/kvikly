package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus

internal fun statusLabel(status: UserStatus): UiText =
    when (status) {
        UserStatus.ACTIVE -> UiText(R.string.account_status_active)
        UserStatus.PENDING_VERIFICATION -> UiText(R.string.account_status_pending)
        UserStatus.SUSPENDED -> UiText(R.string.account_status_suspended)
    }
