package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.domain.models.UserRole

internal fun roleLabel(role: UserRole): UiText =
    when (role) {
        UserRole.CUSTOMER -> UiText(R.string.role_customer)
        UserRole.WORKER -> UiText(R.string.role_worker)
        UserRole.ADMIN -> UiText(R.string.role_admin)
    }
