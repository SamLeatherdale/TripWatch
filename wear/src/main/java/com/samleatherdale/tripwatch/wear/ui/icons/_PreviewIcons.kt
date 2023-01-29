package com.samleatherdale.tripwatch.wear.ui.icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon

private val allIcons = listOf(
    ArriveLocation,
    CloudOff,
    Change,
    CompareArrowsVert,
    Directions,
    DirectionsOff,
    History,
    LineEnd,
    LineStart,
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
private fun Icons() {
    val size = 12
    val modifier = Modifier.size(size.dp)
    LazyVerticalGrid(
        columns = GridCells.Fixed(12),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalArrangement = Arrangement.Center,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(allIcons.size) {
            val icon = allIcons[it]
            Icon(
                imageVector = icon,
                contentDescription = icon.name,
                modifier = modifier
            )
        }
    }
}
