package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.animation.Animatable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.OtpDigitStyle
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class OtpState {
    Default,
    Loading,
    Success,
    Error,
}

private object OtpAnimationDefaults {
    const val DIGIT_DURATION_MS = 120
    const val DIGIT_INITIAL_SCALE = 0.75f
    const val FOCUS_DURATION_MS = 150
    const val WAVE_STAGGER_MS = 70L
    const val WAVE_COLOR_DURATION_MS = 200
    const val WAVE_SCALE_PEAK = 1.06f
    const val WAVE_SCALE_HALF_DURATION_MS = 100
    const val HELPER_FADE_DURATION_MS = 180
}

@Composable
fun OtpTextField(
    otp: String,
    onOtpChange: (String) -> Unit,
    state: OtpState,
    onOtpComplete: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = DesignSystemConstants.DEFAULT_OTP_LENGTH,
    enabled: Boolean = true,
    helperText: String? = null,
    refocusKey: Int = 0,
) {
    require(length > 0)

    val normalizedOtp = remember(otp, length) {
        otp.filter { it in '0'..'9' }.take(length)
    }
    val currentOtp by rememberUpdatedState(normalizedOtp)
    val currentOnOtpChange by rememberUpdatedState(onOtpChange)
    val currentOnOtpComplete by rememberUpdatedState(onOtpComplete)

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isInspectionMode = LocalInspectionMode.current

    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!isInspectionMode && enabled) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    LaunchedEffect(refocusKey) {
        if (refocusKey > 0 && !isInspectionMode && enabled) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    OtpTextFieldContent(
        otp = normalizedOtp,
        state = state,
        length = length,
        enabled = enabled,
        helperText = helperText,
        isFocused = isFocused,
        modifier = modifier,
        textFieldContainer = { isInputLocked, boxesContent ->
            val transparentSelectionColors = remember {
                TextSelectionColors(
                    handleColor = Color.Transparent,
                    backgroundColor = Color.Transparent,
                )
            }
            CompositionLocalProvider(LocalTextSelectionColors provides transparentSelectionColors) {
                BasicTextField(
                    value = TextFieldValue(
                        text = normalizedOtp,
                        selection = TextRange(normalizedOtp.length),
                    ),
                    onValueChange = { newValue ->
                        if (isInputLocked) return@BasicTextField
                        val filtered = extractOtpInput(currentOtp, newValue.text, length)
                        if (filtered != currentOtp) {
                            currentOnOtpChange(filtered)
                            if (filtered.length == length) {
                                currentOnOtpComplete(filtered)
                            }
                        }
                    },
                    enabled = enabled,
                    singleLine = true,
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        },
                    ),
                    textStyle = OtpDigitStyle.copy(color = Color.Transparent),
                    cursorBrush = SolidColor(Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                        },
                    decorationBox = { innerTextField ->
                        boxesContent {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(0f),
                            ) {
                                innerTextField()
                            }
                        }
                    },
                )
            }
        },
    )
}

@Composable
private fun OtpTextFieldContent(
    otp: String,
    state: OtpState,
    length: Int,
    enabled: Boolean,
    helperText: String?,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    textFieldContainer: @Composable (
        isInputLocked: Boolean,
        boxesContent: @Composable (overlay: @Composable BoxScope.() -> Unit) -> Unit,
    ) -> Unit,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val errorColor = MaterialTheme.colorScheme.error
    val isInspectionMode = LocalInspectionMode.current

    var helperVisible by remember { mutableStateOf(false) }

    val borderColorAnims = remember(length) {
        List(length) { Animatable(colors.otpBoxBorder) }
    }
    val scaleAnims = remember(length) {
        List(length) { Animatable(1f) }
    }

    LaunchedEffect(
        state,
        if (state == OtpState.Default) otp else null,
        if (state == OtpState.Default) isFocused else null,
        length,
    ) {
        if (isInspectionMode) return@LaunchedEffect

        when (state) {
            OtpState.Default, OtpState.Loading -> {
                helperVisible = false
                coroutineScope {
                    for (index in 0 until length) {
                        val targetColor = when {
                            state == OtpState.Loading -> colors.otpBoxFocusedBorder
                            isFocused && index == otp.length -> colors.otpBoxFocusedBorder
                            else -> colors.otpBoxBorder
                        }
                        launch {
                            scaleAnims[index].snapTo(1f)
                            borderColorAnims[index].animateTo(
                                targetValue = targetColor,
                                animationSpec = tween(durationMillis = OtpAnimationDefaults.FOCUS_DURATION_MS),
                            )
                        }
                    }
                }
            }

            OtpState.Success, OtpState.Error -> {
                helperVisible = true
                val targetColor = if (state == OtpState.Success) colors.success else errorColor
                coroutineScope {
                    for (index in 0 until length) {
                        launch {
                            delay(index * OtpAnimationDefaults.WAVE_STAGGER_MS)
                            launch {
                                borderColorAnims[index].animateTo(
                                    targetValue = targetColor,
                                    animationSpec = tween(durationMillis = OtpAnimationDefaults.WAVE_COLOR_DURATION_MS),
                                )
                            }
                            launch {
                                scaleAnims[index].animateTo(
                                    targetValue = OtpAnimationDefaults.WAVE_SCALE_PEAK,
                                    animationSpec = tween(durationMillis = OtpAnimationDefaults.WAVE_SCALE_HALF_DURATION_MS),
                                )
                                scaleAnims[index].animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = OtpAnimationDefaults.WAVE_SCALE_HALF_DURATION_MS),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val isInputLocked = !enabled || state == OtpState.Loading || state == OtpState.Success

    Column(modifier = modifier) {
        textFieldContainer(isInputLocked) { overlay ->
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val hasBoundedWidth = constraints.hasBoundedWidth
                val boxSize = if (hasBoundedWidth) {
                    val availableWidth = (maxWidth - spacing.xs * (length - 1)).coerceAtLeast(0.dp)
                    minOf(spacing.otpBoxSize, availableWidth / length)
                } else {
                    spacing.otpBoxSize
                }

                Row(
                    modifier = if (hasBoundedWidth) Modifier.fillMaxWidth() else Modifier,
                    horizontalArrangement = if (hasBoundedWidth) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.spacedBy(spacing.otpBoxGap)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (index in 0 until length) {
                        val isActive = state == OtpState.Loading ||
                            (state == OtpState.Default && isFocused && index == otp.length)
                        val boxBorderColor = if (isInspectionMode) {
                            when (state) {
                                OtpState.Default -> if (isActive) colors.otpBoxFocusedBorder else colors.otpBoxBorder
                                OtpState.Loading -> colors.otpBoxFocusedBorder
                                OtpState.Success -> colors.success
                                OtpState.Error -> errorColor
                            }
                        } else {
                            borderColorAnims[index].value
                        }
                        val boxScale = if (isInspectionMode) 1f else scaleAnims[index].value

                        OtpDigitBox(
                            digit = otp.getOrNull(index),
                            isActive = isActive,
                            borderColor = boxBorderColor,
                            scale = boxScale,
                            boxSize = boxSize,
                        )
                    }
                }

                overlay()
            }
        }

        val resolvedHelperText = when (state) {
            OtpState.Default, OtpState.Loading -> helperText.orEmpty()
            OtpState.Success -> helperText ?: stringResource(R.string.otp_verified)
            OtpState.Error -> helperText ?: stringResource(R.string.otp_incorrect)
        }
        val showHelper = resolvedHelperText.isNotEmpty() && when (state) {
            OtpState.Default, OtpState.Loading -> true
            OtpState.Success, OtpState.Error -> isInspectionMode || helperVisible
        }
        val helperAlpha by animateFloatAsState(
            targetValue = if (showHelper) 1f else 0f,
            animationSpec = tween(durationMillis = OtpAnimationDefaults.HELPER_FADE_DURATION_MS),
            label = "OtpHelperAlpha",
        )
        val helperColor = when (state) {
            OtpState.Default, OtpState.Loading -> colors.authSubtitle
            OtpState.Success -> colors.success
            OtpState.Error -> errorColor
        }

        Text(
            text = resolvedHelperText,
            style = MaterialTheme.typography.bodySmall,
            color = helperColor,
            modifier = Modifier
                .padding(top = spacing.sm)
                .graphicsLayer {
                    alpha = if (isInspectionMode) {
                        if (showHelper) 1f else 0f
                    } else {
                        helperAlpha
                    }
                }
                .then(
                    if (showHelper) Modifier else Modifier.clearAndSetSemantics {},
                ),
        )
    }
}

@Composable
private fun OtpDigitBox(
    digit: Char?,
    isActive: Boolean,
    borderColor: Color,
    scale: Float,
    boxSize: Dp,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val boxShape = MaterialTheme.shapes.small
    val borderWidth by animateDpAsState(
        targetValue = if (isActive) spacing.otpBoxFocusedBorderWidth else spacing.otpBoxBorderWidth,
        animationSpec = tween(durationMillis = OtpAnimationDefaults.FOCUS_DURATION_MS),
        label = "OtpBoxBorderWidth",
    )

    Box(
        modifier = Modifier
            .width(boxSize)
            .defaultMinSize(minHeight = boxSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(boxShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(borderWidth, borderColor, boxShape),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = digit,
            transitionSpec = {
                (fadeIn(tween(OtpAnimationDefaults.DIGIT_DURATION_MS)) +
                    scaleIn(
                        initialScale = OtpAnimationDefaults.DIGIT_INITIAL_SCALE,
                        animationSpec = tween(OtpAnimationDefaults.DIGIT_DURATION_MS),
                    )) togetherWith
                    fadeOut(tween(OtpAnimationDefaults.DIGIT_DURATION_MS))
            },
            label = "OtpDigit",
        ) { targetDigit ->
            if (targetDigit != null) {
                Text(
                    text = targetDigit.toString(),
                    style = OtpDigitStyle,
                    color = colors.otpDigit,
                )
            }
        }
    }
}
