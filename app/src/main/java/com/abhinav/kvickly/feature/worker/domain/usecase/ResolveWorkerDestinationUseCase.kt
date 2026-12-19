package com.abhinav.kvickly.feature.worker.domain.usecase

import com.abhinav.kvickly.core.session.SessionStore
import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.worker.domain.WorkerRepository
import com.abhinav.kvickly.feature.worker.domain.models.WorkerError
import com.abhinav.kvickly.feature.worker.domain.models.WorkerResult
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination
import com.abhinav.kvickly.feature.worker.domain.models.WorkerVerificationStatus
import javax.inject.Inject

class ResolveWorkerDestinationUseCase internal constructor(
    private val workerRepository: WorkerRepository,
    private val getCachedHasProfile: suspend () -> Boolean?,
    private val setCachedHasProfile: suspend (Boolean?) -> Unit,
) {
    @Inject
    constructor(
        workerRepository: WorkerRepository,
        sessionStore: SessionStore,
    ) : this(
        workerRepository = workerRepository,
        getCachedHasProfile = sessionStore::getWorkerHasProfile,
        setCachedHasProfile = sessionStore::setWorkerHasProfile,
    )

    suspend operator fun invoke(user: User): WorkerRouteDestination {
        if (user.role != UserRole.WORKER) return WorkerRouteDestination.HOME
        if (user.status == UserStatus.SUSPENDED) return WorkerRouteDestination.VERIFICATION_STATUS
        return when (val result = workerRepository.getProfile()) {
            is WorkerResult.Success -> {
                setCachedHasProfile(true)
                if (result.data.verificationStatus == WorkerVerificationStatus.VERIFIED) {
                    WorkerRouteDestination.HOME
                } else {
                    WorkerRouteDestination.VERIFICATION_STATUS
                }
            }
            is WorkerResult.Failure -> {
                if (result.error is WorkerError.ProfileNotFound) {
                    setCachedHasProfile(false)
                    WorkerRouteDestination.ONBOARDING
                } else {
                    resolveFallback(user.status, getCachedHasProfile())
                }
            }
        }
    }

    private fun resolveFallback(
        status: UserStatus,
        cachedHasProfile: Boolean?,
    ): WorkerRouteDestination =
        when (cachedHasProfile) {
            false -> WorkerRouteDestination.ONBOARDING
            true -> if (status == UserStatus.ACTIVE) {
                WorkerRouteDestination.HOME
            } else {
                WorkerRouteDestination.VERIFICATION_STATUS
            }
            null -> if (status == UserStatus.ACTIVE) {
                WorkerRouteDestination.HOME
            } else {
                WorkerRouteDestination.ONBOARDING
            }
        }
}
