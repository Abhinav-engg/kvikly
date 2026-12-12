package com.abhinav.kvickly.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

internal fun <T> navTween(): FiniteAnimationSpec<T> = tween(
    durationMillis = NavigationConstants.TRANSITION_DURATION_MS,
    easing = FastOutSlowInEasing,
)
