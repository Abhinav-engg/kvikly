package com.abhinav.kvickly.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun KvicklyOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    shape: Shape = MaterialTheme.shapes.large,
    @DrawableRes leadingIconRes: Int? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val contentColor = if (enabled) colors.authTitle else colors.onButtonDisabled

    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = shape,
        border = BorderStroke(spacing.inputBorderWidth, MaterialTheme.colorScheme.outline),
        contentPadding = contentPadding,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = spacing.buttonHeight),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.buttonSpinnerSize),
                color = colors.authTitle,
                strokeWidth = spacing.spinnerStrokeWidth,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                if (leadingIconRes != null) {
                    Icon(
                        painter = painterResource(id = leadingIconRes),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(spacing.workerBackIconSize),
                    )
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = DesignSystemConstants.SINGLE_LINE,
                    modifier = Modifier.padding(vertical = spacing.xxs),
                )
            }
        }
    }
}
