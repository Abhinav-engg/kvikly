package com.abhinav.kvickly.navigation

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutHorizontally

internal fun navPopExitTransition(): ExitTransition =
    slideOutHorizontally(
        animationSpec = navTween(),
        targetOffsetX = { fullWidth -> fullWidth },
    ) + fadeOut(animationSpec = navTween())
