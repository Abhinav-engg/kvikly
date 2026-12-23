package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.DesignSystemConstants
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.presentation.onboarding.WorkerOnboardingStep

@Composable
internal fun WorkerStepProgressBar(
    currentStep: WorkerOnboardingStep,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val totalSteps = WorkerOnboardingStep.entries.size

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = stringResource(
                R.string.worker_onboarding_step_progress,
                currentStep.stepIndex + DesignSystemConstants.SINGLE_LINE,
                totalSteps,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.authSubtitle,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            repeat(totalSteps) { index ->
                val isReached = index <= currentStep.stepIndex
                Box(
                    modifier = Modifier
                        .weight(DesignSystemConstants.FULL_WEIGHT)
                        .height(spacing.workerStepBarHeight)
                        .clip(CircleShape)
                        .background(
                            if (isReached) colors.inputFocusedBorder else colors.onboardingDotInactive,
                        ),
                )
            }
        }
    }
}
