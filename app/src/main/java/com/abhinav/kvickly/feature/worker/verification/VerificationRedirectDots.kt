package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.WorkerConstants
import kotlinx.coroutines.delay

@Composable
internal fun VerificationRedirectDots(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    var activeIndex by remember { mutableIntStateOf(WorkerConstants.VERIFICATION_SUCCESS_INITIAL_DOT) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(WorkerConstants.VERIFICATION_DOT_ANIMATION_MS.toLong())
            activeIndex = (activeIndex + WorkerConstants.VERIFICATION_SUCCESS_INITIAL_DOT) %
                WorkerConstants.VERIFICATION_REDIRECT_DOT_COUNT
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing.verificationDotGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(WorkerConstants.VERIFICATION_REDIRECT_DOT_COUNT) { index ->
            val dotColor = if (index == activeIndex) {
                colors.stepActive
            } else {
                colors.verificationDotInactive
            }
            Box(
                modifier = Modifier
                    .size(spacing.verificationDotSize)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
    }
}
