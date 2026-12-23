package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.domain.models.WorkerGender

@Composable
internal fun WorkerGenderSelector(
    selectedGender: WorkerGender?,
    onGenderSelected: (WorkerGender) -> Unit,
    errorMessage: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val shape = MaterialTheme.shapes.large

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = stringResource(R.string.worker_field_gender_label),
            style = MaterialTheme.typography.labelLarge,
            color = colors.authTitle,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            WorkerGender.entries.forEach { gender ->
                val selected = gender == selectedGender
                val borderColor = when {
                    errorMessage != null -> MaterialTheme.colorScheme.error
                    selected -> colors.inputFocusedBorder
                    else -> MaterialTheme.colorScheme.outline
                }
                val borderWidth = if (selected) {
                    spacing.inputFocusedBorderWidth
                } else {
                    spacing.inputBorderWidth
                }
                Box(
                    modifier = Modifier
                        .weight(DesignSystemConstants.FULL_WEIGHT)
                        .defaultMinSize(minHeight = spacing.workerGenderChipMinHeight)
                        .clip(shape)
                        .background(
                            if (selected) {
                                colors.roleCardSelectedBackground
                            } else {
                                colors.roleCardUnselectedBackground
                            },
                        )
                        .border(borderWidth, borderColor, shape)
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { onGenderSelected(gender) },
                        )
                        .padding(horizontal = spacing.sm, vertical = spacing.xs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(workerGenderLabel(gender)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (enabled) colors.authTitle else colors.onButtonDisabled,
                        maxLines = DesignSystemConstants.SINGLE_LINE,
                    )
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
