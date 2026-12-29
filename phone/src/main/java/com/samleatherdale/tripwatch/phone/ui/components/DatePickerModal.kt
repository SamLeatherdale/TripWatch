package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (LocalDate?) -> Unit,
    onDismiss: () -> Unit,
    initialDate: LocalDate?,
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()
            ?.toEpochMilli(),
        selectableDates = AllowOneDayPrior(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                })
            }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            headline = { WrappingDatePickerHeadline(datePickerState) },
        )
    }
}

/**
 * Material 3 [DatePickerDefaults.DatePickerHeadline] is single-line, so longer
 * empty-state labels clip. Allow two lines while keeping the same strings,
 * padding, and polite live-region semantics.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WrappingDatePickerHeadline(state: DatePickerState) {
    val dateFormatter = remember { DatePickerDefaults.dateFormatter() }
    val locale = LocalConfiguration.current.locales[0]
    val formattedDate = dateFormatter.formatDate(
        dateMillis = state.selectedDateMillis,
        locale = locale,
    )
    val verboseDateDescription = dateFormatter.formatDate(
        dateMillis = state.selectedDateMillis,
        locale = locale,
        forContentDescription = true,
    )
    val isInputMode = state.displayMode == DisplayMode.Input
    val headlineText = formattedDate ?: stringResource(
        if (isInputMode) {
            androidx.compose.material3.R.string.m3c_date_input_headline
        } else {
            androidx.compose.material3.R.string.m3c_date_picker_headline
        }
    )
    val headlineDescription = stringResource(
        if (isInputMode) {
            androidx.compose.material3.R.string.m3c_date_input_headline_description
        } else {
            androidx.compose.material3.R.string.m3c_date_picker_headline_description
        }
    )
    val noSelectionDescription = stringResource(
        if (isInputMode) {
            androidx.compose.material3.R.string.m3c_date_input_no_input_description
        } else {
            androidx.compose.material3.R.string.m3c_date_picker_no_selection_description
        }
    )
    val contentDescription = "$headlineDescription, ${verboseDateDescription ?: noSelectionDescription}"

    Text(
        text = headlineText,
        modifier = Modifier
            .padding(start = 24.dp, end = 12.dp, bottom = 12.dp)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                this.contentDescription = contentDescription
            },
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
class AllowOneDayPrior : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        utcTimeMillis >= LocalDate.now()
            .minusDays(1)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

    override fun isSelectableYear(year: Int): Boolean = year >= LocalDate.now().year
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun DatePickerModalPreview() {
    TripWatchTheme(darkTheme = true) {
        DatePickerModal(
            onDateSelected = {},
            onDismiss = {},
            initialDate = null
        )
    }
}
