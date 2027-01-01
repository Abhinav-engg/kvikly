package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing
import com.abhinav.kvickly.feature.worker.WorkerConstants

@Composable
internal fun VerificationSpinner(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    val colors = MaterialTheme.kvicklyColors
    val transition = rememberInfiniteTransition(label = WorkerConstants.VERIFICATION_SPINNER_LABEL)
    val rotation by transition.animateFloat(
        initialValue = WorkerConstants.VERIFICATION_PROGRESS_ZERO_ANGLE,
        targetValue = WorkerConstants.VERIFICATION_PROGRESS_ROTATION_DEG,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = WorkerConstants.VERIFICATION_PROGRESS_DURATION_MS,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = WorkerConstants.VERIFICATION_ROTATION_LABEL,
    )

    Canvas(
        modifier = modifier
            .size(spacing.verificationProgressSize)
            .graphicsLayer { rotationZ = rotation },
    ) {
        val stroke = Stroke(width = spacing.verificationProgressStroke.toPx(), cap = StrokeCap.Round)
        drawCircle(color = colors.stepInactive, style = stroke)
        drawArc(
            color = colors.sectionIcon,
            startAngle = WorkerConstants.VERIFICATION_PROGRESS_START_ANGLE,
            sweepAngle = WorkerConstants.VERIFICATION_PROGRESS_FULL_SWEEP,
            useCenter = false,
            style = stroke,
        )
    }
}
