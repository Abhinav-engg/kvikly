package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing

    Text(
        text = stringResource(R.string.auth_offline_banner),
        style = MaterialTheme.typography.labelLarge,
        color = colors.onOfflineBanner,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.offlineBannerBackground)
            .padding(
                horizontal = spacing.bannerHorizontalPadding,
                vertical = spacing.bannerVerticalPadding,
            ),
    )
}
