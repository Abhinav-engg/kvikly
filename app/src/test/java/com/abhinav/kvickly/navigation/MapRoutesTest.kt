package com.abhinav.kvickly.navigation

import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.StartDestination
import com.abhinav.kvickly.feature.auth.domain.models.User
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.domain.models.UserStatus
import com.abhinav.kvickly.feature.auth.presentation.AppStartDestination
import com.abhinav.kvickly.feature.auth.presentation.PostLoginDestination
import com.abhinav.kvickly.feature.auth.presentation.PostLoginRouter
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.auth.presentation.mapStartDestination
import com.abhinav.kvickly.feature.worker.domain.models.WorkerRouteDestination
import org.junit.Assert.assertEquals
import org.junit.Test

class MapRoutesTest {
    private val sampleUser = User(
        id = "1",
        phone = "9876543210",
        role = UserRole.CUSTOMER,
        status = UserStatus.ACTIVE,
    )

    @Test
    fun mapsFreshPhoneEntryToOnboarding() {
        val route = mapAppStartToRoute(AppStartDestination.PhoneEntry())
        assertEquals(AppRoute.Onboarding, route)
    }

    @Test
    fun mapsExpiredOtpPhoneEntryToPrefilledPhoneAuth() {
        val route = mapAppStartToRoute(
            AppStartDestination.PhoneEntry(
                prefilledPhone = "9876543210",
                prefilledCountryCode = "+91",
                prefilledRole = UserRole.WORKER,
                noticeMessage = UiText(R.string.otp_expired_request_new),
            ),
        )
        assertEquals(
            AppRoute.PhoneAuth(
                roleName = UserRole.WORKER.name,
                prefilledPhone = "9876543210",
                prefilledCountryCode = "+91",
                noticeResId = R.string.otp_expired_request_new,
            ),
            route,
        )
    }

    @Test
    fun mapsOtpVerificationStartDestinationToNoArgRoute() {
        assertEquals(AppRoute.OtpVerification, mapAppStartToRoute(AppStartDestination.OtpVerification))
    }

    @Test
    fun mapsGuestStartDestinationToHome() {
        val appStartDestination = mapStartDestination(StartDestination.Guest)
        assertEquals(AppStartDestination.Guest, appStartDestination)
        assertEquals(AppRoute.Home, mapAppStartToRoute(appStartDestination))
    }

    @Test
    fun mapsAllPostLoginDestinations() {
        assertEquals(
            AppRoute.AccountStatus(AccountBlockReason.SUSPENDED.name),
            mapPostLoginToRoute(PostLoginDestination.Blocked(sampleUser)),
        )
        assertEquals(
            AppRoute.AccountStatus(AccountBlockReason.PENDING_VERIFICATION.name),
            mapPostLoginToRoute(PostLoginDestination.WorkerPending(sampleUser)),
        )
        assertEquals(
            AppRoute.RoleSelection(isPostLogin = true),
            mapPostLoginToRoute(PostLoginDestination.RoleSelection(sampleUser)),
        )
        assertEquals(
            AppRoute.Home,
            mapPostLoginToRoute(PostLoginDestination.Home(sampleUser)),
        )
        assertEquals(
            AppRoute.WorkerOnboarding,
            mapPostLoginToRoute(PostLoginDestination.WorkerOnboarding(sampleUser)),
        )
        assertEquals(
            AppRoute.WorkerVerificationStatus,
            mapPostLoginToRoute(PostLoginDestination.WorkerVerificationStatus(sampleUser)),
        )
    }

    @Test
    fun mapsWorkerStartDestinationsAndRouter() {
        val worker = sampleUser.copy(role = UserRole.WORKER, status = UserStatus.PENDING_VERIFICATION)
        val onboardingRoute = mapAppStartToRoute(mapStartDestination(StartDestination.WorkerOnboarding(worker)))
        val statusRoute = mapAppStartToRoute(mapStartDestination(StartDestination.WorkerVerificationStatus(worker)))
        assertEquals(AppRoute.WorkerOnboarding, onboardingRoute)
        assertEquals(AppRoute.WorkerVerificationStatus, statusRoute)
        assertEquals(
            PostLoginDestination.WorkerOnboarding(worker),
            PostLoginRouter.routeForWorker(worker, WorkerRouteDestination.ONBOARDING),
        )
        assertEquals(
            PostLoginDestination.WorkerVerificationStatus(worker),
            PostLoginRouter.routeForWorker(worker, WorkerRouteDestination.VERIFICATION_STATUS),
        )
        assertEquals(
            PostLoginDestination.Home(worker),
            PostLoginRouter.routeForWorker(worker, WorkerRouteDestination.HOME),
        )
    }
}
