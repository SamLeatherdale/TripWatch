package com.samleatherdale.tripwatch.wear.ui.icons

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.icons.*

private val allIcons = listOf(
    Accessible,
    Alarm,
    AlarmOff,
    ArriveLocation,
    ArrowDown,
    Change,
    ChevronRight,
    CloudOff,
    Commute,
    CompareArrowsVert,
    Directions,
    DirectionsOff,
    Download,
    Groups,
    History,
    HourglassEmpty,
    LineEnd,
    LineStart,
    ListCheck,
    ListCross,
    ListGo,
    LocationOff,
    NotAccessible,
    Payments,
    PlatformSign,
    Schedule,
    Shop,
    Timelapse,
    Timer,
    Train,
    TransferWithinAStation,
    TripTime,
    Walk,
    Watch,
    WatchOff
)

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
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
            Column {
                Icon(
                    imageVector = icon,
                    contentDescription = icon.name,
                    modifier = modifier
                )
                Text(text = icon.name, fontSize = 4.sp, maxLines = 1)
            }
        }
    }
}
