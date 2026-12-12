package com.abhinav.kvickly.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally

internal fun navPopEnterTransition(): EnterTransition =
    slideInHorizontally(
        animationSpec = navTween(),
        initialOffsetX = { fullWidth -> -fullWidth / NavigationConstants.PARALLAX_OFFSET_DIVISOR },
    ) + fadeIn(animationSpec = navTween())
