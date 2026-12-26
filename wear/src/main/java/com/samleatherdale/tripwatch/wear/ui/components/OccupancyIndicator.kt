package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import com.google.transit.realtime.GtfsRealtimeTrains.TripUpdate.StopTimeUpdate
import com.samleatherdale.tripwatch.common.myiconpack.Group
import com.samleatherdale.tripwatch.common.myiconpack.GroupOff
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.theme.Orange600
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.theme.lightRailColor
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

@Composable
fun OccupancyIndicatorRow(
    cars: List<OccupancyStatus>
) {
    Row(
        modifier = Modifier.padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        cars.asReversed().forEachIndexed { index, occupancyStatus ->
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
            Orange600
        }

        OccupancyStatus.STANDING_ROOM_ONLY -> {
            Red500
        }

        OccupancyStatus.CRUSHED_STANDING_ROOM_ONLY -> {
            Red500
        }

        OccupancyStatus.FULL -> {
            lightRailColor
        }
    }
    Box(
        modifier = Modifier
            .size(height = 8.dp, width = 10.dp)
            .clip(if (clip) RoundedCornerShape(topEnd = 16.dp) else RectangleShape)
            .background(color)
    ) {
        if (status == OccupancyStatus.FULL) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
                    .background(Color.Black, crossShape(2f))
            )
        }
    }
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
            Orange600
        }

        StopTimeUpdate.OccupancyStatus.STANDING_ROOM_ONLY -> {
            Red500
        }

        StopTimeUpdate.OccupancyStatus.CRUSHED_STANDING_ROOM_ONLY -> {
            Red500
        }

        StopTimeUpdate.OccupancyStatus.FULL -> {
            lightRailColor
        }

        StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS -> {
            lightRailColor
        }
    }
    Icon(
        modifier = modifier.size(18.dp),
        imageVector = if (status == StopTimeUpdate.OccupancyStatus.NOT_ACCEPTING_PASSENGERS) {
            GroupOff
        } else Group,
        contentDescription = androidx.compose.ui.res.stringResource(
            com.samleatherdale.tripwatch.wear.R.string.cd_occupancy
        ),
        tint = color
    )
}

@WearPreview
@Composable
private fun OccupancyIndicatorStates() {
    CenterColumn {
        OccupancyIndicatorRow(cars = OccupancyStatus.entries)
    }
}

@WearPreview
@Composable
private fun OccupancyIndicatorSingleStates() {
    CenterColumn {
        StopTimeUpdate.OccupancyStatus.entries.forEach {
            OccupancyIndicatorSingle(status = it)
        }
    }
}
