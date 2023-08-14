package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

/**
 * Adapted from [com.google.android.horologist.composables.TimePicker] to support single picker
 */
@Composable
fun <T> SingleColumnPicker(
    title: String,
    value: T,
    items: List<T>,
    onSelect: (T) -> Unit,
) {
    val indexOfSelected = items.indexOfFirst { it == value }
    val state = rememberPickerState(
        initialNumberOfOptions = items.size,
        initiallySelectedOption = if (indexOfSelected == -1) 0 else indexOfSelected,
    )
    val textStyle = MaterialTheme.typography.display3
    val optionColor = MaterialTheme.colors.secondary
    val pickerOption = pickerTextOption(textStyle) { "%02d".format(items[it]) }
    val pickerItem = pickerGroupItemWithRSB(
        pickerState = state,
        modifier = Modifier.size(40.dp, 100.dp),
        contentDescription = title,
        onSelect = { },
        option = pickerOption
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            color = optionColor,
            style = MaterialTheme.typography.button,
            maxLines = 1
        )
        val weightsToCenterVertically = 0.5f
        Spacer(
            Modifier
                .fillMaxWidth()
                .weight(weightsToCenterVertically)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            PickerGroup(
                pickerItem,
            )
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .weight(weightsToCenterVertically)
        )
        Button(
            onClick = {
                onSelect(items[state.selectedOption])
            }
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Confirm",
                modifier = Modifier
                    .size(24.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun PickerPreview() {
    AppTheme {
        SingleColumnPicker(
            title = "Minutes",
            onSelect = { },
            value = 5,
            items = (0..59).toList()
        )
    }
}