package com.abhinav.kvickly.navigation

import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.presentation.PostLoginDestination

internal fun mapPostLoginToRoute(destination: PostLoginDestination): AppRoute =
    when (destination) {
        is PostLoginDestination.Blocked ->
            AppRoute.AccountStatus(status = AccountBlockReason.SUSPENDED.name)
        is PostLoginDestination.WorkerPending ->
            AppRoute.AccountStatus(status = AccountBlockReason.PENDING_VERIFICATION.name)
        is PostLoginDestination.WorkerOnboarding -> AppRoute.WorkerOnboarding
        is PostLoginDestination.WorkerVerificationStatus -> AppRoute.WorkerVerificationStatus
        is PostLoginDestination.RoleSelection ->
            AppRoute.RoleSelection(isPostLogin = true)
        is PostLoginDestination.Home -> AppRoute.Home
    }
