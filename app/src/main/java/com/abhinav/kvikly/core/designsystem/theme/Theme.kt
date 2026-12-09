package com.kvickly.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.abhinav.kvikly.core.designsystem.theme.DarkColorScheme
import com.abhinav.kvikly.core.designsystem.theme.LightColorScheme
import com.abhinav.kvikly.core.designsystem.theme.DarkKviklyColours
import com.abhinav.kvikly.core.designsystem.theme.KviklyColors
import com.abhinav.kvikly.core.designsystem.theme.KviklyTypography
import com.abhinav.kvikly.core.designsystem.theme.LightKviklyColors
import com.abhinav.kvikly.core.designsystem.theme.LocalSpacing
import com.abhinav.kvikly.core.designsystem.theme.Spacing

val LocalKviklyColors = staticCompositionLocalOf { LightKviklyColors }
val MaterialTheme.kviklyColors: KviklyColors
    @Composable @ReadOnlyComposable get() = LocalKviklyColors.current
@Composable
fun KviklyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkKviklyColours else LightKviklyColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalKviklyColors provides extraColors,
        LocalSpacing provides Spacing(),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KviklyTypography,
            shapes = KviklyShapes,
            content = content,
        )
    }
}