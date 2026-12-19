package com.abhinav.kvickly.feature.auth.presentation

import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.RoleMismatch
import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.auth.domain.models.VerifiedSession
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination

sealed interface PostLoginDestination {
    val roleMismatch: RoleMismatch?
        get() = null

    data class Blocked(val user: User? = null) : PostLoginDestination

    data class WorkerPending(
        val user: User? = null,
        override val roleMismatch: RoleMismatch? = null,
    ) : PostLoginDestination

    data class WorkerOnboarding(
        val user: User? = null,
        override val roleMismatch: RoleMismatch? = null,
    ) : PostLoginDestination

    data class WorkerVerificationStatus(
        val user: User? = null,
        override val roleMismatch: RoleMismatch? = null,
    ) : PostLoginDestination

    data class RoleSelection(
        val user: User,
        override val roleMismatch: RoleMismatch? = null,
    ) : PostLoginDestination

    data class Home(
        val user: User,
        override val roleMismatch: RoleMismatch? = null,
    ) : PostLoginDestination
}

object PostLoginRouter {
    fun route(verifiedSession: VerifiedSession): PostLoginDestination =
        route(
            user = verifiedSession.session.user,
            roleMismatch = verifiedSession.roleMismatch,
        )

    fun route(
        user: User,
        roleMismatch: RoleMismatch? = null,
        resolvedRole: UserRole? = user.role,
    ): PostLoginDestination =
        when {
            user.status == UserStatus.SUSPENDED -> PostLoginDestination.Blocked(user)
            user.status == UserStatus.PENDING_VERIFICATION -> PostLoginDestination.WorkerPending(user, roleMismatch)
            resolvedRole == null -> PostLoginDestination.RoleSelection(user, roleMismatch)
            else -> PostLoginDestination.Home(user, roleMismatch)
        }

    fun routeForWorker(
        user: User,
        workerDestination: WorkerRouteDestination,
        roleMismatch: RoleMismatch? = null,
    ): PostLoginDestination =
        when {
            user.status == UserStatus.SUSPENDED -> PostLoginDestination.Blocked(user)
            workerDestination == WorkerRouteDestination.ONBOARDING ->
                PostLoginDestination.WorkerOnboarding(user, roleMismatch)
            workerDestination == WorkerRouteDestination.VERIFICATION_STATUS ->
                PostLoginDestination.WorkerVerificationStatus(user, roleMismatch)
            else -> PostLoginDestination.Home(user, roleMismatch)
        }

    fun route(
        reason: AccountBlockReason,
        user: User? = null,
    ): PostLoginDestination =
        when (reason) {
            AccountBlockReason.SUSPENDED -> PostLoginDestination.Blocked(user)
            AccountBlockReason.PENDING_VERIFICATION -> PostLoginDestination.WorkerPending(user)
        }
}
