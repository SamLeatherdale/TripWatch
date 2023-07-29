package com.samleatherdale.tripwatch.wear.ui.icons

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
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
    AppIcon,
    ArriveLocation,
    ArrowDown,
    Icons.Default.Clear,
    Change,
    ChevronRight,
    CloudOff,
    Commute,
    CompareArrowsVert,
    Directions,
    DirectionsOff,
    Download,
    Error,
    Group,
    GroupOff,
    Groups,
    History,
    HourglassEmpty,
    Icons.Default.Info,
    LineEnd,
    LineStart,
    ListCheck,
    ListCross,
    ListGo,
    LocationOff,
    NoSignal,
    NotAccessible,
    Payments,
    Person,
    PinLocation,
    PlatformSign,
    Route,
    Schedule,
    Shop,
    Icons.Default.Star,
    OutlinedStar,
    Timelapse,
    Timer,
    Train,
    Transfer,
    TripTime,
    Visibility,
    VisibilityOff,
    Walk,
    Icons.Default.Warning,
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
