package com.abhinav.kvickly.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhinav.kvickly.feature.auth.OtpVerificationScreen
import com.abhinav.kvickly.feature.auth.PhoneAuthScreen
import com.abhinav.kvickly.feature.home.HomePlaceholderScreen

@Composable
fun KvicklyNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.AuthGraph,
        modifier = modifier.background(MaterialTheme.colorScheme.background),
    ) {
        navigation<AppRoute.AuthGraph>(startDestination = AppRoute.PhoneAuth) {
            composable<AppRoute.PhoneAuth> { backStackEntry ->
                PhoneAuthScreen(
                    onContinueClick = { countryCode, phoneNumber ->
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            navController.navigate(
                                AppRoute.OtpVerification(
                                    countryCode = countryCode,
                                    phoneNumber = phoneNumber,
                                ),
                            ) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onSkipClick = {},
                )
            }

            composable<AppRoute.OtpVerification> { backStackEntry ->
                val route = backStackEntry.toRoute<AppRoute.OtpVerification>()
                OtpVerificationScreen(
                    countryCode = route.countryCode,
                    phoneNumber = route.phoneNumber,
                    onVerified = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            navController.navigate(AppRoute.Home) {
                                popUpTo<AppRoute.AuthGraph> { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBackClick = {
                        if (backStackEntry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                            navController.popBackStack()
                        }
                    },
                )
            }
        }

        composable<AppRoute.Home> {
            HomePlaceholderScreen()
        }
    }
}
