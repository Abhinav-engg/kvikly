package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyOutlinedButton
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.onboarding.presentation.OnboardingSvgImage

@Composable
internal fun VerificationFailedStep(
    title: String,
    subtitle: String,
    reason: String,
    onRetryClick: () -> Unit,
    onContactSupportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))
        OnboardingSvgImage(
            rawRes = R.raw.verification_unsuccessful,
            contentDescription = stringResource(R.string.worker_verify_illustration_description),
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.verificationStatusIllustrationHeight),
        )
        Spacer(modifier = Modifier.height(spacing.md))
        VerificationHeaderText(
            title = title,
            subtitle = subtitle,
            centered = true,
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        VerificationErrorBox(message = reason)
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyButton(
            text = stringResource(R.string.worker_verify_retry_cta),
            onClick = onRetryClick,
        )
        Spacer(modifier = Modifier.height(spacing.md))
        KvicklyOutlinedButton(
            text = stringResource(R.string.contact_support_action),
            onClick = onContactSupportClick,
            leadingIconRes = R.drawable.ic_digilocker_support,
        )
    }
}
