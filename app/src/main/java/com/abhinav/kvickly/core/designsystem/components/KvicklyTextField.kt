package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun KvicklyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minHeight: Dp? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    onFocusLost: () -> Unit = {},
    onClick: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val shape = MaterialTheme.shapes.large
    var isFocused by remember { mutableStateOf(false) }
    var wasFocused by remember { mutableStateOf(false) }
    val isError = errorMessage != null

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.error
            isFocused -> colors.inputFocusedBorder
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = DesignSystemConstants.FOCUS_ANIMATION_DURATION_MS),
        label = label,
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isError) {
            spacing.inputFocusedBorderWidth
        } else {
            spacing.inputBorderWidth
        },
        animationSpec = tween(durationMillis = DesignSystemConstants.FOCUS_ANIMATION_DURATION_MS),
        label = label,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.authTitle,
        )
        val fieldBoxModifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = minHeight ?: spacing.inputFieldHeight)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(borderWidth, borderColor, shape)
        if (onClick != null) {
            Box(
                modifier = fieldBoxModifier
                    .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    .padding(horizontal = spacing.md, vertical = spacing.sm),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = value.ifEmpty { placeholder },
                    style = if (value.isEmpty()) {
                        MaterialTheme.typography.bodySmall
                    } else {
                        MaterialTheme.typography.bodyMedium
                    },
                    color = when {
                        !enabled -> colors.onButtonDisabled
                        value.isEmpty() -> MaterialTheme.colorScheme.outline
                        else -> colors.authTitle
                    },
                    maxLines = DesignSystemConstants.SINGLE_LINE,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                minLines = if (singleLine) {
                    DesignSystemConstants.SINGLE_LINE
                } else {
                    DesignSystemConstants.MULTILINE_MIN_LINES
                },
                maxLines = if (singleLine) {
                    DesignSystemConstants.SINGLE_LINE
                } else {
                    DesignSystemConstants.MULTILINE_MAX_LINES
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    capitalization = capitalization,
                    imeAction = imeAction,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { onImeAction() },
                    onDone = { onImeAction() },
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = if (enabled) colors.authTitle else colors.onButtonDisabled,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (wasFocused && !focusState.isFocused) {
                            onFocusLost()
                        }
                        wasFocused = focusState.isFocused
                        isFocused = focusState.isFocused
                    },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = fieldBoxModifier
                            .padding(horizontal = spacing.md, vertical = spacing.sm),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = if (singleLine) {
                                    DesignSystemConstants.SINGLE_LINE
                                } else {
                                    DesignSystemConstants.MULTILINE_MIN_LINES
                                },
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
        if (errorMessage != null || supportingText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
                )
                if (supportingText != null) {
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.authSubtitle,
                    )
                }
            }
        }
    }
}
