package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.wear.compose.material.*
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.rotaryinput.onRotaryInputAccumulated
import com.google.android.horologist.compose.rotaryinput.rememberRotaryHapticHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.sign

/**
 * Copied from [com.google.android.horologist.composables.TimePicker] to match style
 */
fun pickerTextOption(textStyle: TextStyle, indexToText: (Int) -> String):
        (@Composable PickerScope.(optionIndex: Int, pickerSelected: Boolean) -> Unit) =
    { value: Int, pickerSelected: Boolean ->
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = indexToText(value),
                maxLines = 1,
                style = textStyle,
                color = if (pickerSelected) MaterialTheme.colors.secondary
                else MaterialTheme.colors.onBackground,
                modifier = Modifier
                    .align(Alignment.Center)
                    .wrapContentSize()
            )
        }
    }

/**
 * Copied from [com.google.android.horologist.composables.TimePicker] to support Rotary
 */
@OptIn(ExperimentalHorologistApi::class)
@Composable
fun pickerGroupItemWithRSB(
    pickerState: PickerState,
    modifier: Modifier,
    contentDescription: String?,
    onSelect: () -> Unit = {},
    option: @Composable PickerScope.(optionIndex: Int, pickerSelected: Boolean) -> Unit
): PickerGroupItem {
    val coroutineScope = rememberCoroutineScope()
    val haptics = rememberRotaryHapticHandler(
        scrollableState = pickerState,
        throttleThresholdMs = 10
    )
    var animationScrollTarget: Int by remember { mutableIntStateOf(pickerState.selectedOption) }
    var activeJob: Job? by remember { mutableStateOf(null) }

    return PickerGroupItem(
        pickerState = pickerState,
        modifier = modifier.onRotaryInputAccumulated(rateLimitCoolDownMs = 5L) { change ->

            val diff = sign(change)

            if (activeJob == null || activeJob?.isActive == false) {
                animationScrollTarget = pickerState.selectedOption
            }
            animationScrollTarget += diff.toInt()

            if (!pickerState.repeatItems) {
                animationScrollTarget =
                    animationScrollTarget.coerceIn(0, pickerState.numberOfOptions)
            }

            activeJob = coroutineScope.launch {
                haptics.handleSnapHaptic(diff)
                pickerState.animateScrollToOption(animationScrollTarget)
            }
        },
        contentDescription = contentDescription,
        onSelected = onSelect,
        option = option
    )
}