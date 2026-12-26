package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.components.KvicklyRequiredLabel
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
    val outerShape = MaterialTheme.shapes.large
    val innerShape = RoundedCornerShape(spacing.workerSegmentInnerCorner)
    val borderColor = if (errorMessage != null) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.outline
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        KvicklyRequiredLabel(
            label = stringResource(R.string.worker_field_gender_label),
            isRequired = true,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .defaultMinSize(minHeight = spacing.workerGenderChipMinHeight)
                .clip(outerShape)
                .background(colors.roleCardUnselectedBackground)
                .border(spacing.inputBorderWidth, borderColor, outerShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WorkerGender.entries.forEachIndexed { index, gender ->
                val selected = gender == selectedGender
                if (index > DesignSystemConstants.EMPTY_COUNT) {
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        thickness = spacing.inputBorderWidth,
                        color = colors.segmentDivider,
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(DesignSystemConstants.FULL_WEIGHT)
                        .fillMaxHeight()
                        .clip(innerShape)
                        .background(
                            if (selected) colors.selectedSegment else colors.roleCardUnselectedBackground,
                        )
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { onGenderSelected(gender) },
                        )
                        .padding(horizontal = spacing.sm, vertical = spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs, Alignment.CenterHorizontally),
                ) {
                    Box(
                        modifier = Modifier
                            .size(spacing.workerRadioSize)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = if (selected) {
                                    spacing.workerRadioSelectedStrokeWidth
                                } else {
                                    spacing.workerRadioStrokeWidth
                                },
                                color = if (selected) colors.sectionIcon else colors.phoneCodeText,
                                shape = CircleShape,
                            ),
                    )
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
