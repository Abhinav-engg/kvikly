package com.abhinav.kvickly.navigation

import androidx.navigation.NavHostController

internal fun NavHostController.navigateClearingBackStack(route: AppRoute) {
    navigate(route) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}
