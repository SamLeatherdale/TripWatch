package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.*
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.curvedText
import com.samleatherdale.trainwatch.materialicons.ArriveLocation
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.presentation.getRelativeTimeString
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun BottomTimeText(depart: ZonedDateTime, arrive: ZonedDateTime) {
    val iconModifier = Modifier.size(14.dp)
    CurvedLayout(
        anchor = 90f,
        angularDirection = CurvedDirection.Angular.CounterClockwise,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        curvedRow {
            curvedComposable(
                modifier = CurvedModifier.padding(
                    outer = 0.dp,
                    inner = 0.dp,
                    before = 0.dp,
                    after = 4.dp
                )
            ) {
                Icon(
                    imageVector = TripTime,
                    contentDescription = "Trip time",
                    modifier = iconModifier
                )
            }
            curvedText(
                text = getRelativeTimeString(arrive, depart, false),
                fontSize = 12.sp,
            )
            curvedComposable {
                Icon(
                    imageVector = ArriveLocation,
                    contentDescription = "Arrive",
                    modifier = iconModifier
                )
            }
            curvedText(
                text = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(arrive),
                fontSize = 12.sp,
            )
        }
    }

}