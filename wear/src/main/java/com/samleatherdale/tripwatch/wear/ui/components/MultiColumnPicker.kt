package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.focused
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

data class PickerColumn(
    val description: String,
    val modifier: Modifier,
    val selectedItem: Int,
    val count: (List<Int>) -> Int,
    val formatItem: (Int) -> String,
)

/**
 * Adapted from [com.google.android.horologist.composables.TimePicker] to support multi picker
 */
@Composable
fun MultiColumnPicker(
    title: String,
    columns: List<PickerColumn>,
    onSelect: (List<Int>) -> Unit,
) {
    val pickerGroupState = rememberPickerGroupState()
    val textStyle = MaterialTheme.typography.display3
    val focusRequesterConfirmButton = remember { FocusRequester() }
    val optionColor = MaterialTheme.colors.secondary

    val pickerGroupItems = columns.map {
        PickerGroupItem(
            pickerState = rememberPickerState(
                initialNumberOfOptions = it.count(columns.map { column -> column.selectedItem }),
                initiallySelectedOption = it.selectedItem,
            ),
            modifier = it.modifier.height(100.dp),
            contentDescription = it.description,
            option = pickerTextOption(textStyle, it.formatItem)
        )
    }
    LaunchedEffect(*pickerGroupItems.map { it.pickerState.selectedOption }.toTypedArray()) {
        pickerGroupItems.forEachIndexed { index, pickerGroupItem ->
            val selections = pickerGroupItems.map { it.pickerState.selectedOption }
            val count = columns[index].count(selections)
            if (count != pickerGroupItem.pickerState.numberOfOptions) {
                pickerGroupItem.pickerState.numberOfOptions = count
            }
        }
    }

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
                *pickerGroupItems.toTypedArray(),
                pickerGroupState = pickerGroupState,
            )
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .weight(weightsToCenterVertically)
        )
        Button(
            onClick = {
                onSelect(pickerGroupItems.map { it.pickerState.selectedOption })
            },
            modifier = Modifier
                .semantics {
                    focused = pickerGroupState.selectedIndex == pickerGroupItems.lastIndex
                }
                .focusRequester(focusRequesterConfirmButton)
                .focusable()
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = androidx.compose.ui.res.stringResource(
                    com.samleatherdale.tripwatch.wear.R.string.cd_confirm
                ),
                modifier = Modifier
                    .size(24.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@WearPreview
@Composable
private fun PickerPreview() {
    AppTheme {
        MultiColumnPicker(
            title = "Minutes",
            onSelect = { },
            columns = listOf(
                PickerColumn(
                    description = "Words",
                    modifier = Modifier,
                    selectedItem = 0,
                    count = { 3 },
                    formatItem = { "abc" }
                ),
                PickerColumn(
                    description = "Minutes",
                    modifier = Modifier,
                    selectedItem = 0,
                    count = { 60 },
                    formatItem = { it.toString() }
                ),
            )
        )
    }
}