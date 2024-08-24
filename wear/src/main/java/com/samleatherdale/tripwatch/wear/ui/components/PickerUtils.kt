package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PickerScope
import androidx.wear.compose.material.Text

/**
 * Copied from [com.google.android.horologist.composables.TimePicker] to match style
 */
fun pickerTextOption(
    textStyle: TextStyle,
    indexToText: (Int) -> String,
    isValid: (Int) -> Boolean = { true },
): (@Composable PickerScope.(optionIndex: Int, pickerSelected: Boolean) -> Unit) =
    { value: Int, pickerSelected: Boolean ->
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = indexToText(value),
                maxLines = 1,
                style = textStyle,
                color = if (!isValid(value)) {
                    MaterialTheme.colors.error
                } else if (pickerSelected) {
                    MaterialTheme.colors.secondary
                } else {
                    MaterialTheme.colors.onBackground
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .wrapContentSize()
            )
        }
    }