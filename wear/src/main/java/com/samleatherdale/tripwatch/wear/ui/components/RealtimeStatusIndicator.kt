package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Icon
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.myiconpack.Block
import com.samleatherdale.tripwatch.common.myiconpack.NoRealtime
import com.samleatherdale.tripwatch.common.myiconpack.NoSignal

@Composable
fun RealtimeStatusIndicator(
    color: Color,
    isError: Boolean,
    isRealtime: Boolean?,
    isCancelled: TripStatus,
    paddingValues: PaddingValues = PaddingValues(top = 2.dp, bottom = 2.dp)
) {
    val modifier = Modifier
        .padding(paddingValues)
        .size(8.dp)
    if (isError || isRealtime == false || isCancelled != TripStatus.None) {
        Icon(
            modifier = Modifier.size(12.dp),
            imageVector = if (isError) NoSignal else if (isCancelled != TripStatus.None) Block else NoRealtime,
            contentDescription = androidx.compose.ui.res.stringResource(
                com.samleatherdale.tripwatch.wear.R.string.cd_realtime_status
            )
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
    }
}
