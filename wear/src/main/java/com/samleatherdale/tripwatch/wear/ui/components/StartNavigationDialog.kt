package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import androidx.wear.compose.material.dialog.Alert
import com.samleatherdale.tripwatch.common.icons.Directions
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.success

@Composable
fun StartNavigationDialog(
    journey: TripPlannerJourney,
    onClose: (result: Boolean) -> Unit
) {
    val time = formatUserTime(LocalContext.current, journey.getDepartureEst(), true)
    Alert(
        contentPadding =
        PaddingValues(start = 10.dp, end = 10.dp, top = 24.dp, bottom = 52.dp),
        icon = {
            Icon(
                imageVector = Directions,
                contentDescription = "airplane",
                modifier = Modifier.size(24.dp)
            )
        },
        title = { Text(text = "Did you board the $time service?", textAlign = TextAlign.Center) },
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                Button(
                    onClick = { onClose(false) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colors.error),
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "No")
                }
                Button(
                    onClick = { onClose(true) },
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colors.success),
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Yes")
                }
            }
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingPreview() {
    AppTheme {
        StartNavigationDialog(journey = getParraTrip(), onClose = {})
    }
}