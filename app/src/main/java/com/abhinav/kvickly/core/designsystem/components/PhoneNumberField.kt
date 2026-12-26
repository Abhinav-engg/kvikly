package com.abhinav.kvickly.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun PhoneNumberField(
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    countryCode: String = stringResource(R.string.default_country_code),
    onCountryCodeClick: () -> Unit = {},
    placeholder: String = stringResource(R.string.phone_number_placeholder),
    maxLength: Int = DesignSystemConstants.DEFAULT_PHONE_MAX_LENGTH,
    enabled: Boolean = true,
    isError: Boolean = false,
    onDone: () -> Unit = {},
    @DrawableRes leadingIconRes: Int? = null,
    onFocusLost: () -> Unit = {},
    isCountryPickerEnabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
) {
    require(maxLength > 0)

    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val shape = MaterialTheme.shapes.large
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }
    var wasFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> MaterialTheme.colorScheme.error
            isFocused -> colors.inputFocusedBorder
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = DesignSystemConstants.FOCUS_ANIMATION_DURATION_MS),
        label = "PhoneFieldBorderColor",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isError) {
            spacing.inputFocusedBorderWidth
        } else {
            spacing.inputBorderWidth
        },
        animationSpec = tween(durationMillis = DesignSystemConstants.FOCUS_ANIMATION_DURATION_MS),
        label = "PhoneFieldBorderWidth",
    )
    val normalizedNumber = remember(phoneNumber, countryCode, maxLength) {
        formatDisplayPhoneNumber(
            raw = phoneNumber,
            countryCode = countryCode,
            maxLength = maxLength,
        )
    }

    val countryBoxModifier = if (isCountryPickerEnabled) {
        Modifier
            .defaultMinSize(minWidth = spacing.countryCodeWidth)
            .fillMaxHeight()
            .clickable(enabled = enabled, role = Role.Button) {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                onCountryCodeClick()
            }
            .padding(horizontal = spacing.sm)
    } else {
        Modifier
            .defaultMinSize(minWidth = spacing.countryCodeWidth)
            .fillMaxHeight()
            .padding(horizontal = spacing.md)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .defaultMinSize(minHeight = spacing.inputFieldHeight)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(borderWidth, borderColor, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = countryBoxModifier,
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(id = leadingIconRes),
                    contentDescription = null,
                    tint = colors.phoneCodeText,
                    modifier = Modifier.size(spacing.workerFieldIconSize),
                )
                Spacer(modifier = Modifier.width(spacing.sm))
            }
            Text(
                text = countryCode,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.phoneCodeText,
                maxLines = DesignSystemConstants.SINGLE_LINE,
                softWrap = false,
            )
            if (isCountryPickerEnabled) {
                Spacer(modifier = Modifier.width(spacing.sm))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_down),
                    contentDescription = stringResource(R.string.select_country_code_content_description),
                    tint = colors.phoneCodeText,
                    modifier = Modifier.size(spacing.chevronSize),
                )
            }
        }

        VerticalDivider(
            modifier = Modifier.fillMaxHeight(),
            thickness = spacing.inputBorderWidth,
            color = borderColor,
        )

        BasicTextField(
            value = normalizedNumber,
            onValueChange = { updated ->
                if (updated != normalizedNumber) {
                    onPhoneNumberChange(updated)
                }
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = { onDone() },
                onDone = { onDone() },
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.authTitle),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(DesignSystemConstants.FULL_WEIGHT)
                .fillMaxHeight()
                .onFocusChanged { focusState ->
                    if (wasFocused && !focusState.isFocused) {
                        onFocusLost()
                    }
                    wasFocused = focusState.isFocused
                    isFocused = focusState.isFocused
                },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = spacing.md, vertical = spacing.sm),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (normalizedNumber.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
