package com.abhinav.kvickly.feature.profile

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.kvicklyColors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.logout_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.authTitle,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.logout_dialog_message),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.authSubtitle,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.logout_action),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.cancel_action),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.authTitle,
                )
            }
        },
    )
}
