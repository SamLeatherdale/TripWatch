package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.icons.Group
import com.samleatherdale.tripwatch.common.icons.GroupOff
import com.samleatherdale.tripwatch.common.theme.*

@Composable
fun OccupancyIndicatorRow(
    cars: List<OccupancyStatus>
) {
    Row(
        modifier = Modifier.padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        cars.asReversed().mapIndexed { index, occupancyStatus ->
            OccupancyIndicator(
                status = occupancyStatus,
                clip = index == cars.lastIndex
            )
        }
    }
}

@Composable
fun OccupancyIndicator(
    status: OccupancyStatus,
    clip: Boolean
) {
    val color = when (status) {
        OccupancyStatus.EMPTY -> {
            Green500
        }
        OccupancyStatus.MANY_SEATS_AVAILABLE -> {
            Green500
        }
        OccupancyStatus.FEW_SEATS_AVAILABLE -> {
            Yellow400
        }
        OccupancyStatus.STANDING_ROOM_ONLY -> {
            Orange600
        }
        OccupancyStatus.CRUSHED_STANDING_ROOM_ONLY -> {
            Red500
        }
        OccupancyStatus.FULL -> {
            Red500
        }
    }
    Box(
        modifier = Modifier
            .size(height = 8.dp, width = 10.dp)
            .clip(if (clip) RoundedCornerShape(topEnd = 16.dp) else RectangleShape)
            .background(color)
    )
}

@Composable
fun OccupancyIndicatorSingle(
    modifier: Modifier = Modifier,
    status: StopTimeUpdate.OccupancyStatus
) {
    val color = when (status) {
        StopTimeUpdate.OccupancyStatus.EMPTY -> {
            Green500
        }
        StopTimeUpdate.OccupancyStatus.MANY_SEATS_AVAILABLE -> {
            Green500
        }
        StopTimeUpdate.OccupancyStatus.FEW_SEATS_AVAILABLE -> {
            Yellow400
        }
        StopTimeUpdate.OccupancyStatus.STANDING_ROOM_ONLY -> {
            Orange600
        }
        StopTimeUpdate.OccupancyStatus.CRUSHED_STANDING_ROOM_ONLY -> {
            Red500
        }
        StopTimeUpdate.OccupancyStatus.FULL -> {
            Red500
        }
        StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS -> {
            Red500
        }
    }
    Icon(
        modifier = modifier.size(18.dp),
        imageVector = if (status == StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS) {
            GroupOff
        } else Group,
        contentDescription = "Occupancy",
        tint = color
    )
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun OccupancyIndicatorStates() {
    CenterColumn {
        OccupancyIndicatorRow(cars = OccupancyStatus.values().toList())
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun OccupancyIndicatorSingleStates() {
    CenterColumn {
        StopTimeUpdate.OccupancyStatus.values().toList().forEach {
            OccupancyIndicatorSingle(status = it)
        }
    }
}