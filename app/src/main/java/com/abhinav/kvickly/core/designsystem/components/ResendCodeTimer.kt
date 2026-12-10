package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors

private const val SECONDS_PER_MINUTE = 60

@Composable
fun ResendCodeTimer(
    remainingSeconds: Int,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.kvicklyColors
    val safeSeconds = remainingSeconds.coerceAtLeast(0)
    val canResend = safeSeconds == 0
    val timerText = stringResource(
        R.string.resend_code_timer_format,
        safeSeconds / SECONDS_PER_MINUTE,
        safeSeconds % SECONDS_PER_MINUTE,
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KvicklyTextLink(
            text = stringResource(R.string.resend_code),
            onClick = onResendClick,
            enabled = canResend,
            color = colors.authTitle,
            disabledColor = colors.resendDisabled,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = timerText,
            style = MaterialTheme.typography.bodySmall,
            color = colors.authTitle,
        )
    }
}
