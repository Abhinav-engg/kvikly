package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResendCodeTimer(
    remainingSeconds: Long,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = remainingSeconds <= DesignSystemConstants.ZERO_SECONDS,
    isLoading: Boolean = false,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    val safeSeconds = remainingSeconds.coerceAtLeast(DesignSystemConstants.ZERO_SECONDS.toLong()).toInt()
    val canClick = enabled && !isLoading && safeSeconds == DesignSystemConstants.ZERO_SECONDS

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        KvicklyTextLink(
            text = stringResource(R.string.resend_code),
            onClick = onResendClick,
            enabled = canClick,
            color = colors.authTitle,
            disabledColor = colors.resendDisabled,
            style = MaterialTheme.typography.bodySmall,
        )
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.inlineSpinnerSize),
                color = colors.authIcon,
                strokeWidth = spacing.spinnerStrokeWidth,
            )
        } else if (safeSeconds > DesignSystemConstants.ZERO_SECONDS) {
            val timerText = stringResource(
                R.string.resend_code_timer_format,
                safeSeconds / DesignSystemConstants.SECONDS_PER_MINUTE,
                safeSeconds % DesignSystemConstants.SECONDS_PER_MINUTE,
            ).trimStart()
            Text(
                text = timerText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.authTitle,
            )
        }
    }
}
