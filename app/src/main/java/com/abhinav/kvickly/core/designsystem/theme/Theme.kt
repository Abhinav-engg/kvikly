package com.abhinav.kvickly.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private const val LIGHT_LUMINANCE_THRESHOLD = 0.5f

val LocalKvicklyColors = staticCompositionLocalOf { LightKvicklyColors }
val MaterialTheme.kvicklyColors: KvicklyColors
    @Composable @ReadOnlyComposable get() = LocalKvicklyColors.current

@Composable
fun KvicklyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkKvicklyColours else LightKvicklyColors
    val isLightSystemBars = colorScheme.background.luminance() > LIGHT_LUMINANCE_THRESHOLD

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = isLightSystemBars
                isAppearanceLightNavigationBars = isLightSystemBars
            }
        }
    }

    CompositionLocalProvider(
        LocalKvicklyColors provides extraColors,
        LocalSpacing provides Spacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KvicklyTypography,
            shapes = KvicklyShapes,
            content = content,
        )
    }
}
