package com.abhinav.kvickly.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors

@Composable
fun KvicklyTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.kvicklyColors.textLink,
    disabledColor: Color = MaterialTheme.kvicklyColors.resendDisabled,
    style: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val decoration = if (enabled) TextDecoration.Underline else TextDecoration.None

    Text(
        text = text,
        style = style.copy(textDecoration = decoration),
        color = if (enabled) color else disabledColor,
        modifier = modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    )
}
