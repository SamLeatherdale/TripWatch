package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.google.transit.realtime.GtfsRealtimeTrains.CarriageDescriptor.OccupancyStatus
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.theme.Red500
import com.samleatherdale.tripwatch.common.theme.Yellow400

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
            Yellow400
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
            .size(8.dp)
            .clip(if (clip) ForwardTriangleShape else RectangleShape)
            .background(color)
    )
}