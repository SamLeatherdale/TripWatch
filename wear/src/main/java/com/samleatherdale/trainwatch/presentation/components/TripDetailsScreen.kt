package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.navigation.NavHostController
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.samleatherdale.trainwatch.materialicons.*
import com.samleatherdale.trainwatch.model.TripPlannerJourney
import com.samleatherdale.trainwatch.model.TripPlannerLeg
import com.samleatherdale.trainwatch.model.getTripPlannerResponseExample
import com.samleatherdale.trainwatch.presentation.*
import com.samleatherdale.trainwatch.presentation.theme.Green500
import com.samleatherdale.trainwatch.presentation.theme.AppTheme
import com.samleatherdale.trainwatch.presentation.theme.getLineColor
import com.samleatherdale.trainwatch.presentation.viewmodel.MockTripViewModel
import com.samleatherdale.trainwatch.presentation.viewmodel.TripUiState
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface
import java.text.DecimalFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@Composable
fun TripDetailsScreen(
    modifier: Modifier = Modifier,
    model: TripViewModelInterface,
    trip: TripPlannerJourney,
    onSelectTrip: (trip: TripPlannerJourney) -> Unit,
    navHostController: NavHostController,
    state: ScalingLazyListState = rememberScalingLazyListState()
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
                CompactChip(
                    onClick = {
                        onSelectTrip(trip)
                    },
                    colors = ChipDefaults.chipColors(backgroundColor = Green500),
                    icon = {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Select")
                    },
                    label = {
                        Text(text = "Select trip")
                    }
                )
            }
            item {
                Text(text = "Segments")
            }
            items(trip.legs.size) {
                TripSegment(model = model, trip = trip, idx = it)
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
            val fare = trip.fare?.tickets?.first()?.priceBrutto
            if (fare != null) {
                infoItems.add(
                    InfoItem(
                        title = "Fare",
                        body = DecimalFormat.getCurrencyInstance(Locale.US).format(fare),
                        icon = Icons.Default.ShoppingCart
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
private fun TripSegment(
    model: TripViewModelInterface,
    trip: TripPlannerJourney,
    idx: Int
) {
    val leg = trip.legs[idx]
    val isFirst = idx == 0
    val isLast = idx == trip.legs.lastIndex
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
            LineIcon(transport = transport)
        },
        appName = {
            Text(
                text = transport.operator?.name ?: transport.number
                ?: transport.disassembledName ?: transport.name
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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Directions,
                    contentDescription = "Trip start",
                    modifier = iconModifier
                )
                Text(
                    text = dateTimeFormatter.format(leg.getDepartureEst()),
                    fontSize = fontSize
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = ArriveLocation,
                contentDescription = "Arrive",
                modifier = iconModifier
            )
            Text(
                text = dateTimeFormatter.format(leg.getArrivalEst()),
                fontSize = fontSize,
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
fun TripListPreview() {
    val model = MockTripViewModel(
        TripUiState.Success(getTripPlannerResponseExample())
    )
    TripDetailsScreen(
        model = model,
        trip = model.getTripById("122V.959.133.12.A.8.74118085") ?: throw Exception("Impossible"),
        onSelectTrip = { },
        navHostController = rememberSwipeDismissableNavController(),
    )
}