package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripPlannerLeg
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.wear.ui.components.ClearTripChip
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.SelectTripChip
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.icons.*
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getLineColor
import com.samleatherdale.tripwatch.wear.ui.util.RelativeTimeInfo
import com.samleatherdale.tripwatch.wear.ui.util.getRelativeTimeInfo
import java.text.DecimalFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@Composable
fun TripDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    trip: TripPlannerJourney,
    onSelectTrip: (trip: TripPlannerJourney?) -> Unit,
    state: ScalingLazyListState
) {
    AppTheme {
        ScalingLazyColumnWithRotary(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background),
            verticalArrangement = Arrangement.spacedBy(
                4.dp,
                alignment = Alignment.CenterVertically
            ),
            state = state,
        ) {
            item {
                if (model.savedTrip != null) {
                    ClearTripChip {
                        onSelectTrip(null)
                    }
                } else {
                    SelectTripChip {
                        onSelectTrip(trip)
                    }
                }
            }
            item {
                Text(text = "Segments")
            }
            val legs = trip.getLegsWithChangeovers()
            items(legs.size) { idx ->
                val leg = legs[idx]
                if (leg.isChangeover) {
                    ChangeoverSegment(leg = leg)
                } else {
                    val isFirst = idx == 0
                    val isLast = idx == legs.lastIndex
                    TripSegment(model = model, leg = leg, isFirst = isFirst, isLast = isLast)
                }
            }
            item {
                Text(text = "Info")
            }
            val infoItems = mutableListOf(
                InfoItem(
                    title = "Trip duration",
                    body = getRelativeTimeString(
                        trip.getDepartureEst(),
                        trip.getArrivalEst(),
                        affix = false
                    ),
                    icon = TripTime
                )
            )
            val fare = trip.fare?.tickets?.firstOrNull()?.priceBrutto
            if (fare != null) {
                infoItems.add(
                    InfoItem(
                        title = "Fare",
                        body = DecimalFormat.getCurrencyInstance(Locale.US).format(fare),
                        icon = Payments
                    )
                )
            }
            items(infoItems.size) {
                val item = infoItems[it]
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.surface),
                    onClick = { },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.icon.name,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(text = item.title)
                    },
                    secondaryLabel = {
                        Text(text = item.body)
                    }
                )
            }
        }
    }
}

data class InfoItem(
    val title: String,
    val body: String,
    val icon: ImageVector,
)

@Composable
private fun ChangeoverSegment(leg: TripPlannerLeg) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = TransferWithinAStation,
            contentDescription = "Transfer",
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = getRelativeTimeString(
                leg.getDepartureEst(),
                leg.getArrivalEst(),
                affix = false
            )
        )
    }
}

@Composable
private fun TripSegment(
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    isFirst: Boolean,
    isLast: Boolean
) {
    val transport = leg.transportation
    val departTimeInfo =
        getRelativeTimeInfo(leg.getDepartureEst(), leg.getDeparturePlanned())

    val iconModifier = Modifier
        .padding(top = 4.dp, end = 2.dp)
        .size(14.dp)
    val bgColor = getLineColor(transport)
    AppCard(
        onClick = { },
        appImage = {
            TransportIcon(transport = transport)
        },
        appName = {
            Text(
                text = transport.operator?.name ?: transport.number
                ?: transport.resolveName()
            )
        },
        time = {},
        backgroundPainter = CardDefaults.cardBackgroundPainter(
            startBackgroundColor = bgColor,
        ),
        contentColor = Color.White,
        title = {
            Column {
                Row {
                    val icon = if (isFirst) LineStart else Change
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name,
                        modifier = iconModifier
                    )
                    Text(text = formatStationName(leg.getFromName()))
                }
                Row {
                    val icon = if (isLast) LineEnd else Change
                    Icon(
                        imageVector = icon,
                        contentDescription = icon.name,
                        modifier = iconModifier
                    )
                    Text(text = formatStationName(leg.getToName()))
                }
            }
        }
    ) {
        IconRow(model = model, leg = leg, departTimeInfo = departTimeInfo)
    }
}

@Composable
private fun IconRow(
    model: TripViewModelInterface,
    leg: TripPlannerLeg,
    departTimeInfo: RelativeTimeInfo
) {
    val iconModifier = Modifier.size(14.dp)
    val fontSize = 14.sp
    val dateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (model.isError == null) {
            Box(
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(8.dp)
                    .background(departTimeInfo.color.bg)
                    .border(
                        color = Color.White,
                        shape = RectangleShape,
                        width = 1.dp
                    )
            )
        }
        Text(
            text = "${dateTimeFormatter.format(leg.getDepartureEst())} - ${
                dateTimeFormatter.format(
                    leg.getArrivalEst()
                )
            }",
            fontSize = fontSize
        )
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun TripDetailsPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    TripDetailsScreen(
        model = model,
        trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible"),
        onSelectTrip = { },
        state = rememberScalingLazyListState()
    )
}