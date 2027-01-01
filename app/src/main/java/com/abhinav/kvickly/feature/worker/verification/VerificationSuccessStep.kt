package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun VerificationSuccessStep(
    maskedAadhaar: String?,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(spacing.xl))
        Image(
            painter = painterResource(id = R.drawable.verification_success),
            contentDescription = stringResource(R.string.worker_verify_illustration_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.verificationStatusIllustrationHeight),
        )
        Spacer(modifier = Modifier.height(spacing.md))
        VerificationHeaderText(
            title = stringResource(R.string.worker_verify_success_title),
            subtitle = stringResource(R.string.worker_verify_success_subtitle),
            centered = true,
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        VerificationInfoCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_digilocker_document),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(spacing.verificationDocIconSize),
                )
                Column(
                    modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Text(
                        text = stringResource(R.string.worker_verify_success_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.authTitle,
                    )
                    Text(
                        text = maskedAadhaar?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.worker_verify_consent_doc_name),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.authSubtitle,
                    )
                    Text(
                        text = stringResource(R.string.worker_verify_success_card_status),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.verificationVerifiedLabel,
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_account_verified),
                    contentDescription = null,
                    tint = colors.verificationVerifiedLabel,
                    modifier = Modifier.size(spacing.verificationCheckBadgeSize),
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.xl))
        KvicklyButton(
            text = stringResource(R.string.worker_verify_success_cta),
            onClick = onContinueClick,
        )
    }
}
