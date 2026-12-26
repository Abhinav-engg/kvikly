package com.abhinav.kvickly.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun AuthHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing

    Column(modifier = modifier.fillMaxWidth()) {
        KvicklyLogo()
        Spacer(modifier = Modifier.height(spacing.lg))
        if (iconRes != null) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = colors.authIcon,
                modifier = Modifier.size(spacing.authIconSize),
            )
            Spacer(modifier = Modifier.height(spacing.sm))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = colors.authTitle,
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.authSubtitle,
        )
    }
}
