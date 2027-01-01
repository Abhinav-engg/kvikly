package com.abhinav.kvickly.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.auth.AccountStatusScreen
import com.abhinav.kvickly.feature.auth.OtpVerificationScreen
import com.abhinav.kvickly.feature.auth.PhoneAuthScreen
import com.abhinav.kvickly.feature.auth.RoleSelectionScreen
import com.abhinav.kvickly.feature.auth.domain.models.AccountBlockReason
import com.abhinav.kvickly.feature.auth.domain.models.UserRole
import com.abhinav.kvickly.feature.auth.presentation.AppStartDestination
import com.abhinav.kvickly.feature.auth.presentation.UiText
import com.abhinav.kvickly.feature.home.HomeScreen
import com.abhinav.kvickly.feature.onboarding.presentation.OnboardingScreen
import com.abhinav.kvickly.feature.profile.ProfileScreen
import com.abhinav.kvickly.feature.worker.domain.models.VerificationCallbackPayload
import com.abhinav.kvickly.feature.worker.onboarding.WorkerOnboardingScreen
import com.abhinav.kvickly.feature.worker.verification.WorkerVerificationScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

@Composable
fun KvicklyNavHost(
    startDestination: AppStartDestination,
    forcedLogoutMessages: Flow<UiText>,
    modifier: Modifier = Modifier,
    pendingVerificationCallbacks: StateFlow<VerificationCallbackPayload?> = MutableStateFlow(null),
    navController: NavHostController = rememberNavController(),
) {
    val initialRoute = remember(startDestination) { mapAppStartToRoute(startDestination) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    LaunchedEffect(forcedLogoutMessages, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            forcedLogoutMessages.collect { message ->
                navController.navigateClearingBackStack(AppRoute.PhoneAuth(noticeResId = message.resId))
            }
        }
    }

    LaunchedEffect(pendingVerificationCallbacks, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            pendingVerificationCallbacks.filterNotNull().collect {
                val isAlreadyOnVerification = navController.currentBackStackEntry
                    ?.destination
                    ?.hasRoute<AppRoute.WorkerVerificationStatus>() == true
                if (!isAlreadyOnVerification) {
                    navController.navigate(AppRoute.WorkerVerificationStatus) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        NavHost(
            navController = navController,
            startDestination = initialRoute,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { navEnterTransition() },
            exitTransition = { navExitTransition() },
            popEnterTransition = { navPopEnterTransition() },
            popExitTransition = { navPopExitTransition() },
            predictivePopEnterTransition = { navPopEnterTransition() },
            predictivePopExitTransition = { navPopExitTransition() },
        ) {
            composable<AppRoute.Onboarding> { backStackEntry ->
                OnboardingScreen(
                    onGetStartedClick = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.navigate(AppRoute.RoleSelection()) {
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }

            composable<AppRoute.RoleSelection> { backStackEntry ->
                val route = backStackEntry.toRoute<AppRoute.RoleSelection>()
                RoleSelectionScreen(
                    isPostLogin = route.isPostLogin,
                    fromGuestProfile = route.fromGuestProfile,
                    onContinueToPhone = { role ->
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.navigate(
                                AppRoute.PhoneAuth(
                                    roleName = role.name,
                                    fromGuestProfile = route.fromGuestProfile,
                                ),
                            ) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onContinuePostLogin = {
                        navController.navigateClearingBackStack(AppRoute.Home)
                    },
                    onSkipClick = {
                        navController.navigateClearingBackStack(AppRoute.Home)
                    },
                )
            }

            composable<AppRoute.PhoneAuth> { backStackEntry ->
                val route = backStackEntry.toRoute<AppRoute.PhoneAuth>()
                val initialRole = route.roleName?.let { raw ->
                    UserRole.entries.firstOrNull { it.name == raw }
                }
                val noticeMessage = route.noticeResId?.let(::UiText)
                PhoneAuthScreen(
                    initialRole = initialRole,
                    prefilledPhone = route.prefilledPhone,
                    prefilledCountryCode = route.prefilledCountryCode,
                    noticeMessage = noticeMessage,
                    fromGuestProfile = route.fromGuestProfile,
                    onNavigateToOtp = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.navigate(AppRoute.OtpVerification) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onSkipClick = {
                        navController.navigateClearingBackStack(AppRoute.Home)
                    },
                )
            }

            composable<AppRoute.OtpVerification> { backStackEntry ->
                OtpVerificationScreen(
                    onNavigateAfterLogin = { destination, roleMismatchMessage ->
                        if (roleMismatchMessage != null) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(roleMismatchMessage.resolve(context))
                            }
                        }
                        navController.navigateClearingBackStack(mapPostLoginToRoute(destination))
                    },
                    onNavigateBackToPhone = { event ->
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            val previousPhoneEntry = navController.previousBackStackEntry
                                ?.takeIf { it.destination.hasRoute<AppRoute.PhoneAuth>() }
                            val hasPreviousPhone = previousPhoneEntry != null
                            val previousFromGuestProfile = previousPhoneEntry
                                ?.toRoute<AppRoute.PhoneAuth>()
                                ?.fromGuestProfile == true
                            if (hasPreviousPhone && !event.expiredNotice) {
                                navController.popBackStack()
                            } else {
                                val targetRoute = AppRoute.PhoneAuth(
                                    roleName = event.role?.name,
                                    prefilledPhone = event.phoneNumber.takeIf { it.isNotBlank() },
                                    prefilledCountryCode = event.countryCode.takeIf { it.isNotBlank() },
                                    noticeResId = if (event.expiredNotice) {
                                        R.string.otp_expired_request_new
                                    } else {
                                        null
                                    },
                                    fromGuestProfile = previousFromGuestProfile,
                                )
                                navController.navigate(targetRoute) {
                                    if (hasPreviousPhone) {
                                        popUpTo<AppRoute.PhoneAuth> { inclusive = true }
                                    } else {
                                        popUpTo<AppRoute.OtpVerification> { inclusive = true }
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                )
            }

            composable<AppRoute.AccountStatus> { backStackEntry ->
                val route = backStackEntry.toRoute<AppRoute.AccountStatus>()
                val reason = AccountBlockReason.entries.firstOrNull { it.name == route.status }
                    ?: AccountBlockReason.PENDING_VERIFICATION
                AccountStatusScreen(
                    blockReason = reason,
                    onLoggedOut = {
                        navController.navigateClearingBackStack(mapLogoutToRoute())
                    },
                    onStatusResolved = { destination ->
                        navController.navigateClearingBackStack(mapPostLoginToRoute(destination))
                    },
                )
            }

            composable<AppRoute.Home> { backStackEntry ->
                HomeScreen(
                    onProfileClick = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.navigate(AppRoute.Profile) {
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }

            composable<AppRoute.Profile> { backStackEntry ->
                ProfileScreen(
                    onBackClick = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.popBackStack()
                        }
                    },
                    onLoginClick = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                            navController.navigate(AppRoute.RoleSelection(fromGuestProfile = true)) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onLoggedOut = {
                        navController.navigateClearingBackStack(mapLogoutToRoute())
                    },
                )
            }

            composable<AppRoute.WorkerOnboarding> {
                WorkerOnboardingScreen(
                    onNavigateToVerificationStatus = {
                        navController.navigateClearingBackStack(AppRoute.WorkerVerificationStatus)
                    },
                    onNavigateToHome = {
                        navController.navigateClearingBackStack(AppRoute.Home)
                    },
                    onNavigateToAuth = {
                        navController.navigateClearingBackStack(mapLogoutToRoute())
                    },
                    onShowMessage = { message ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                )
            }

            composable<AppRoute.WorkerVerificationStatus> {
                WorkerVerificationScreen(
                    onNavigateToOnboarding = {
                        navController.navigateClearingBackStack(AppRoute.WorkerOnboarding)
                    },
                    onNavigateToHome = {
                        navController.navigateClearingBackStack(AppRoute.Home)
                    },
                    onNavigateToAuth = {
                        navController.navigateClearingBackStack(mapLogoutToRoute())
                    },
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        )
    }
}
