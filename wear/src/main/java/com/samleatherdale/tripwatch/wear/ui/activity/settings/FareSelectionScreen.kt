package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.wear.R
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.FareType
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun FareSelectionScreen(
    state: ScalingLazyListState,
    fare: FareType,
    onChange: (fare: FareType) -> Unit,
) {
    TrackedScreen(name = "FareSelectionScreen")
    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = Alignment.CenterVertically
        ),
        state = state
    ) {
        item(key = "settings_fare_title") {
            Text(text = stringResource(R.string.fare_selection_title))
        }
        val fares = FareType.entries
        items(fares.size) {
            val fareType = fares[it]
            FareSelectionChip(
                fare = fareType,
                onChange = onChange,
                checked = fare == fareType
            )
        }
    }
}


@Composable
private fun FareSelectionChip(
    fare: FareType,
    checked: Boolean,
    onChange: (fare: FareType) -> Unit
) {
    val color = fare.color
    ToggleChip(
        modifier = Modifier.fillMaxWidth(),
        checked = checked,
        onCheckedChange = { onChange(fare) },
        colors = ToggleChipDefaults.toggleChipColors(
            checkedStartBackgroundColor = color,
            checkedEndBackgroundColor = color,
            uncheckedStartBackgroundColor = color,
            uncheckedEndBackgroundColor = color,
            checkedToggleControlColor = Color.White,
            checkedContentColor = Color.White,
            uncheckedContentColor = Color.White,
        ),
        label = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(fare.getLabel(LocalContext.current))
            }

        },
        toggleControl = {
            Icon(
                imageVector = ToggleChipDefaults.radioIcon(
                    checked = checked
                ),
                contentDescription = stringResource(
                    if (checked) R.string.cd_on else R.string.cd_off
                )
            )
        }
    )
}

@WearPreview
@Composable
private fun FareSelectionPreview() {
    AppTheme {
        FareSelectionScreen(
            state = rememberScalingLazyListState(),
            fare = FareType.ADULT,
            onChange = { }
        )
    }
}