package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun KvicklyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val shape = MaterialTheme.shapes.large
    val isClickable = enabled && !isLoading
    val showActiveStyle = enabled || isLoading
    var lastClickMillis by remember { mutableLongStateOf(DesignSystemConstants.ZERO_MILLIS) }

    val backgroundModifier = if (showActiveStyle) {
        Modifier.background(colors.buttonGradient)
    } else {
        Modifier.background(colors.buttonDisabled)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = spacing.buttonHeight)
            .clip(shape)
            .then(backgroundModifier)
            .clickable(enabled = isClickable, role = Role.Button) {
                val nowMillis = System.nanoTime() / DesignSystemConstants.NANOS_PER_MILLI
                if (lastClickMillis == DesignSystemConstants.ZERO_MILLIS ||
                    nowMillis - lastClickMillis >= DesignSystemConstants.BUTTON_CLICK_DEBOUNCE_MS
                ) {
                    lastClickMillis = nowMillis
                    onClick()
                }
            }
            .padding(
                horizontal = spacing.buttonHorizontalPadding,
                vertical = spacing.buttonVerticalPadding,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.buttonSpinnerSize),
                color = colors.onButton,
                strokeWidth = spacing.spinnerStrokeWidth,
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) colors.onButton else colors.onButtonDisabled,
                textAlign = TextAlign.Center,
            )
        }
    }
}
