package com.abhinav.kvickly.feature.worker.verification

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
internal fun VerificationRedirectingStep(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(spacing.xl))
        Image(
            painter = painterResource(id = R.drawable.verification_redirecting),
            contentDescription = stringResource(R.string.worker_verify_illustration_description),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(spacing.verificationIllustrationMaxHeight),
        )
        Spacer(modifier = Modifier.height(spacing.lg))
        VerificationHeaderText(
            title = stringResource(R.string.worker_verify_redirecting_title),
            subtitle = stringResource(R.string.worker_verify_redirecting_subtitle),
            centered = true,
        )
        Spacer(modifier = Modifier.height(spacing.xl))
        VerificationRedirectDots()
    }
}
