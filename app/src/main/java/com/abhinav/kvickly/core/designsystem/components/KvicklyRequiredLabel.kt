package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors

@Composable
fun KvicklyRequiredLabel(
    label: String,
    isRequired: Boolean,
    modifier: Modifier = Modifier,
    optionalSuffix: String? = null,
) {
    val colors = MaterialTheme.kvicklyColors
    val requiredMarker = stringResource(R.string.worker_required_marker)

    Text(
        text = buildAnnotatedString {
            append(label)
            when {
                isRequired -> {
                    append(' ')
                    withStyle(SpanStyle(color = colors.requiredAsterisk)) {
                        append(requiredMarker)
                    }
                }
                optionalSuffix != null -> {
                    append(' ')
                    withStyle(SpanStyle(color = colors.authSubtitle, fontWeight = FontWeight.Normal)) {
                        append(optionalSuffix)
                    }
                }
            }
        },
        style = MaterialTheme.typography.labelLarge,
        color = colors.authTitle,
        modifier = modifier,
    )
}
