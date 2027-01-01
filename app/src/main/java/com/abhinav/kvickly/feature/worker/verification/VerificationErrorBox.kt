package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun VerificationErrorBox(
    message: String,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val shape = MaterialTheme.shapes.large

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.verificationErrorBackground)
            .border(spacing.inputBorderWidth, colors.verificationErrorBorder, shape)
            .padding(spacing.md),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_digilocker_error_info),
            contentDescription = null,
            tint = colors.verificationErrorText,
            modifier = Modifier.size(spacing.verificationFeatureIconSize),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.authSubtitle,
        )
    }
}
