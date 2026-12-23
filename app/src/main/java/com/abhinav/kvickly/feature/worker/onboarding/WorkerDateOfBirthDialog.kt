package com.abhinav.kvickly.feature.worker.onboarding

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.abhinav.kvickly.R
import com.abhinav.kvickly.feature.worker.WorkerConstants
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WorkerDateOfBirthDialog(
    initialDateRaw: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxDate = remember { LocalDate.now().minusYears(WorkerConstants.MIN_AGE_YEARS.toLong()) }
    val maxDateMillis = remember(maxDate) {
        maxDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val initialMillis = remember(initialDateRaw, maxDateMillis) {
        runCatching { LocalDate.parse(initialDateRaw.trim()) }.getOrNull()
            ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
            ?: maxDateMillis
    }
    val selectableDates = remember(maxDateMillis) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= maxDateMillis

            override fun isSelectableYear(year: Int): Boolean = year <= maxDate.year
        }
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = selectableDates,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        onDateSelected(date.toString())
                    }
                    onDismiss()
                },
            ) {
                Text(text = stringResource(R.string.worker_dob_picker_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel_action))
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}
