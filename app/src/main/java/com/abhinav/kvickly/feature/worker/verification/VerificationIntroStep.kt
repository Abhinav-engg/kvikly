package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.layout.Arrangement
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
import com.abhinav.kvickly.core.designsystem.components.KvicklyTextLink
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.onboarding.presentation.OnboardingSvgImage

@Composable
internal fun VerificationIntroStep(
    onVerifyClick: () -> Unit,
    onSkipClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VerificationHeaderText(
            title = stringResource(R.string.worker_verify_intro_title),
            subtitle = stringResource(R.string.worker_verify_intro_subtitle),
            centered = false,
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        OnboardingSvgImage(
            rawRes = R.raw.verification_intro,
            contentDescription = stringResource(R.string.worker_verify_illustration_description),
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.verificationIllustrationMaxHeight),
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            VerificationBulletRow(
                iconRes = R.drawable.ic_digilocker_shield,
                text = stringResource(R.string.worker_verify_intro_point_fetch),
            )
            VerificationBulletRow(
                iconRes = R.drawable.ic_digilocker_lock,
                text = stringResource(R.string.worker_verify_intro_point_privacy),
            )
            VerificationBulletRow(
                iconRes = R.drawable.ic_digilocker_bolt,
                text = stringResource(R.string.worker_verify_intro_point_fast),
            )
        }
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyButton(
            text = stringResource(R.string.worker_verify_intro_cta),
            onClick = onVerifyClick,
            enabled = enabled,
        )
        Spacer(modifier = Modifier.height(spacing.sm))
        KvicklyTextLink(
            text = stringResource(R.string.worker_verify_skip_for_now),
            onClick = onSkipClick,
            enabled = enabled,
        )
    }
}
