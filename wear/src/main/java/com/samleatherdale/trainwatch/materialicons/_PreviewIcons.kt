package com.samleatherdale.trainwatch.materialicons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon

val allIcons = listOf(
    ArriveLocation,
    CloudOff,
    CompareArrowsVert,
    History,
    ListCheck,
    ListCross,
    ListGo,
    LocationOff,
    PlatformSign,
    Schedule,
    Timelapse,
    Timer,
    TransferWithinAStation,
    TripTime
)

@Preview(device = Devices.WEAR_OS_LARGE_ROUND, showSystemUi = true)
@Composable
fun Icons() {
    val modifier = Modifier.size(12.dp)
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (icon in allIcons) {
            Icon(
                imageVector = icon,
                contentDescription = icon.name,
                modifier = modifier
            )
        }
    }

}
