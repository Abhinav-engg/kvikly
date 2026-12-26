package com.abhinav.kvickly.core.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.abhinav.kvickly.R
import com.abhinav.kvickly.core.designsystem.theme.kvicklyColors
import com.abhinav.kvickly.core.designsystem.theme.spacing

@Composable
fun <T> KvicklyDropdownField(
    label: String,
    selectedOption: T?,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onOptionSelected: (T) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconRes: Int? = null,
    isRequired: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    onDismissWithoutSelection: () -> Unit = {},
) {
    val colors = MaterialTheme.kvicklyColors
    val spacing = MaterialTheme.spacing
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        KvicklyTextField(
            label = label,
            value = selectedOption?.let { optionLabel(it) }.orEmpty(),
            onValueChange = {},
            placeholder = placeholder,
            errorMessage = errorMessage,
            enabled = enabled,
            readOnly = true,
            leadingIconRes = leadingIconRes,
            trailingIconRes = R.drawable.ic_chevron_down,
            trailingIconSize = spacing.chevronSize,
            isRequired = isRequired,
            isHighlighted = expanded,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                onDismissWithoutSelection()
            },
            modifier = Modifier
                .widthIn(max = spacing.workerDropdownMaxWidth)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                DropdownMenuItem(
                    text = {
                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) colors.sectionIcon else colors.authTitle,
                        )
                    },
                    onClick = {
                        expanded = false
                        onOptionSelected(option)
                    },
                    modifier = if (isSelected) {
                        Modifier.background(colors.selectedSegment)
                    } else {
                        Modifier
                    },
                )
            }
        }
    }
}
