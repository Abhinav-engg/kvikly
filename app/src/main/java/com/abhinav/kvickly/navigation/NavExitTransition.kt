package com.abhinav.kvickly.navigation

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutHorizontally

internal fun navExitTransition(): ExitTransition =
    slideOutHorizontally(
        animationSpec = navTween(),
        targetOffsetX = { fullWidth -> -fullWidth / NavigationConstants.PARALLAX_OFFSET_DIVISOR },
    ) + fadeOut(animationSpec = navTween())
