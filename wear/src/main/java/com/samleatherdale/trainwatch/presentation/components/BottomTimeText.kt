package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.*
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.curvedText
import com.samleatherdale.trainwatch.materialicons.ArriveLocation
import com.samleatherdale.trainwatch.materialicons.TripTime
import com.samleatherdale.trainwatch.presentation.getRelativeTimeString
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun BottomTimeText(depart: ZonedDateTime, arrive: ZonedDateTime) {
    val departString = getRelativeTimeString(arrive, depart, false)
    val arriveString = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(arrive)
    if (LocalContext.current.resources.configuration.isScreenRound) {
        BottomTimeTextCurved(
            duration = if (LocalConfiguration.current.screenHeightDp >= 200) departString else null,
            arrive = arriveString
        )
    } else {
        BottomTimeTextStraight(duration = departString, arrive = arriveString)
    }
}

@Composable
fun BottomTimeTextCurved(duration: String?, arrive: String) {
    val iconModifier = Modifier.size(14.dp)
    CurvedLayout(
        anchor = 90f,
        angularDirection = CurvedDirection.Angular.CounterClockwise,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        curvedRow {
            if (duration != null) {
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
                    text = duration,
                    fontSize = 12.sp,
                )
            }
            curvedComposable {
                Icon(
                    imageVector = ArriveLocation,
                    contentDescription = "Arrive",
                    modifier = iconModifier
                )
            }
            curvedText(
                text = arrive,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
fun BottomTimeTextStraight(duration: String, arrive: String) {
    val iconModifier = Modifier.size(14.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier.align(alignment = Alignment.BottomCenter),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row {
                Icon(
                    imageVector = TripTime,
                    contentDescription = "Trip time",
                    modifier = iconModifier
                )
                Text(
                    text = duration,
                    fontSize = 12.sp,
                )
            }
            Row {
                Icon(
                    imageVector = ArriveLocation,
                    contentDescription = "Arrive",
                    modifier = iconModifier
                )
                Text(
                    text = arrive,
                    fontSize = 12.sp,
                )
            }

        }
    }

}