package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyButton
import com.abhinav.kvickly.core.designsystem.components.KvicklyOutlinedButton
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun VerificationConsentStep(
    consentAccepted: Boolean,
    enabled: Boolean,
    onConsentChanged: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        VerificationHeaderText(
            title = stringResource(R.string.worker_verify_consent_title),
            subtitle = stringResource(R.string.worker_verify_consent_subtitle),
            centered = false,
        )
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
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(
                        text = stringResource(R.string.worker_verify_consent_doc_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.authTitle,
                    )
                    Text(
                        text = stringResource(R.string.worker_verify_consent_doc_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.authTitle,
                    )
                    Text(
                        text = stringResource(R.string.worker_verify_consent_doc_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.authSubtitle,
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
            VerificationBulletRow(
                iconRes = R.drawable.ic_digilocker_shield,
                text = stringResource(R.string.worker_verify_consent_point_secure),
            )
            VerificationBulletRow(
                iconRes = R.drawable.ic_digilocker_lock,
                text = stringResource(R.string.worker_verify_consent_point_review),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled, role = Role.Checkbox) {
                        onConsentChanged(!consentAccepted)
                    },
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Checkbox(
                    checked = consentAccepted,
                    onCheckedChange = null,
                    enabled = enabled,
                    colors = CheckboxDefaults.colors(
                        checkedColor = colors.verificationVerifiedLabel,
                        uncheckedColor = colors.verificationVerifiedLabel,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.size(spacing.verificationCheckboxSize),
                )
                Text(
                    text = stringResource(R.string.worker_verify_consent_checkbox),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.authSubtitle,
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KvicklyOutlinedButton(
                text = stringResource(R.string.worker_verify_back_action),
                onClick = onBackClick,
                enabled = enabled,
                leadingIconRes = R.drawable.ic_worker_chevron_left,
                modifier = Modifier.width(spacing.verificationBackButtonWeight),
            )
            KvicklyButton(
                text = stringResource(R.string.worker_verify_consent_cta),
                onClick = onContinueClick,
                enabled = enabled && consentAccepted,
                modifier = Modifier.weight(DesignSystemConstants.FULL_WEIGHT),
            )
        }
    }
}
