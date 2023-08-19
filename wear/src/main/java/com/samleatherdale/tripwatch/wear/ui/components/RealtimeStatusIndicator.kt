package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import com.samleatherdale.tripwatch.common.icons.Block
import com.samleatherdale.tripwatch.common.icons.NoRealtime
import com.samleatherdale.tripwatch.common.icons.NoSignal
import com.samleatherdale.tripwatch.common.model.TripStatus

@Composable
fun RealtimeStatusIndicator(
    color: Color,
    isError: Boolean,
    isRealtime: Boolean?,
    isCancelled: TripStatus
) {
    val modifier = Modifier
        .padding(end = 4.dp)
        .size(8.dp)
    if (isError || isRealtime == false || isCancelled != TripStatus.None) {
        Icon(
            modifier = Modifier
                .padding(top = 2.dp, end = 2.dp)
                .size(14.dp),
            imageVector = if (isError) NoSignal else if (isCancelled != TripStatus.None) Block else NoRealtime,
            contentDescription = "Realtime status indicator"
        )
    } else if (isRealtime == true) {
        Box(
            modifier = modifier
                .background(color)
                .border(
                    color = Color.Black,
                    shape = RectangleShape,
                    width = 0.5.dp
                )
        )
    } else {
        CircularProgressIndicator(modifier = Modifier.padding(end = 2.dp).size(14.dp), strokeWidth = 2.dp)
    }
}