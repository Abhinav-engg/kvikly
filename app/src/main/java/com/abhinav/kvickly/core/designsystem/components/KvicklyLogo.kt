package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun KvicklyLogo(modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing

    Image(
        painter = painterResource(id = R.drawable.ic_kvickly_logo),
        contentDescription = stringResource(R.string.kvickly_logo_content_description),
        modifier = modifier.size(width = spacing.logoWidth, height = spacing.logoHeight),
    )
}
