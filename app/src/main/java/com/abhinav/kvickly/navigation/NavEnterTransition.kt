package com.abhinav.kvickly.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally

internal fun navEnterTransition(): EnterTransition =
    slideInHorizontally(
        animationSpec = navTween(),
        initialOffsetX = { fullWidth -> fullWidth },
    ) + fadeIn(animationSpec = navTween())
