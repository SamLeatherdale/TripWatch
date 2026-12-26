package com.samleatherdale.tripwatch.wear.ui.activity.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.samleatherdale.tripwatch.wear.R
import androidx.compose.ui.unit.takeOrElse
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.LocalContentColor
import androidx.wear.compose.material.LocalTextStyle
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.TripPlannerJourney
import com.samleatherdale.tripwatch.common.model.TripStatus
import com.samleatherdale.tripwatch.common.model.getParraTrip
import com.samleatherdale.tripwatch.common.myiconpack.Block
import com.samleatherdale.tripwatch.common.myiconpack.Change
import com.samleatherdale.tripwatch.common.myiconpack.LineEnd
import com.samleatherdale.tripwatch.common.myiconpack.LineStart
import com.samleatherdale.tripwatch.common.util.formatStationName
import com.samleatherdale.tripwatch.common.util.getPlatformName
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.util.contentDescriptionRes
import com.samleatherdale.tripwatch.wear.ui.components.CenterRow
import com.samleatherdale.tripwatch.wear.ui.components.PlatformIcon
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.getDepartureTimeInfo
import java.time.Duration

@Composable
fun MainTripDetails(
    model: TripViewModelInterface,
    isCurrentPage: Boolean,
    journey: TripPlannerJourney,
    journeyDetails: JourneyDetails,
    isAmbient: Boolean
) {
    StopInfo(
        info = journeyDetails.fromInfo,
        isNavigation = model.isNavigation,
        isAmbient = isAmbient,
        isCurrentPage = isCurrentPage
    )
    NextEventTime(
        journeyDetails,
        isError = model.hasError() || journey.hasRealtime != true || !model.isFresh(
            Duration.ofSeconds(5)
        ),
        isAmbient = isAmbient,
        isCancelled = journey.isCancelled
    )
    StopInfo(
        info = journeyDetails.toInfo,
        isNavigation = model.isNavigation,
        isAmbient = isAmbient,
        isCurrentPage = isCurrentPage
    )
}

@Composable
private fun NextEventTime(
    journeyDetails: JourneyDetails,
    isError: Boolean,
    isAmbient: Boolean,
    isCancelled: TripStatus,
) {
    val info = getDepartureTimeInfo(journeyDetails.timeEst, journeyDetails.timePlan)
    val fontSize = if (LocalConfiguration.current.screenHeightDp >= 200) 18.sp else 16.sp
    if (isCancelled != TripStatus.None) {
        CenterRow {
            Icon(
                modifier = Modifier
                    .size(24.dp)
                    .padding(end = 4.dp),
                imageVector = Block,
                contentDescription = stringResource(R.string.trip_cancelled),
                tint = MaterialTheme.colors.error
            )
            Text(text = stringResource(R.string.trip_cancelled), color = MaterialTheme.colors.error, fontSize = fontSize)
        }
        return
    }
    val baseStyle = LocalTextStyle.current
    val fallbackColor = LocalContentColor.current
    BasicText(
        modifier = Modifier.fillMaxWidth(),
        text = stringResource(
            R.string.main_trip_next_event,
            stringResource(journeyDetails.verb.inlineRes),
            info.relTime
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = 13.sp,
            maxFontSize = fontSize,
            stepSize = 0.5.sp
        ),
        style = baseStyle.copy(
            textAlign = TextAlign.Center,
            color = if (isError || isAmbient || (journeyDetails.onFinalLeg && !info.isUpcoming)) {
                fallbackColor
            } else {
                info.color.fg
            },
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold
        )
    )
}

@Composable
fun StopInfo(
    info: NavigationInfo,
    isNavigation: Boolean,
    isAmbient: Boolean,
    isCurrentPage: Boolean
) {
    val platform = getPlatformName(info.name)
    val name = formatStationName(info.name, platform.isNotEmpty())
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
    ) {
        val maximumWidth = maxWidth
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when (info.navType) {
                NavigationType.START -> LineStart
                NavigationType.CHANGE -> Change
                NavigationType.END -> LineEnd
            }
            if (isNavigation) {
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(info.navType.contentDescriptionRes()),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(18.dp),
                    tint = Color.Gray
                )
            }
            StopName(
                name = name,
                modifier = Modifier.widthIn(max = maximumWidth - 80.dp),
                isMuted = !isCurrentPage
            )
            if (platform.isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    PlatformIcon(text = platform)
                }
            }
            val transport = info.transport
            if (transport != null && transport.getLineName().isNotEmpty()) {
                Box(modifier = Modifier.padding(start = 4.dp)) {
                    TransportIcon(transport = transport, isAmbient = isAmbient)
                }
            }
        }
    }
}

@Composable
fun StopName(
    modifier: Modifier = Modifier,
    name: String,
    isMuted: Boolean = false,
    textAlign: TextAlign? = null
) {
    val baseStyle = LocalTextStyle.current
    val maxFontSize = baseStyle.fontSize.takeOrElse { 15.sp }
    val minFontSize = minOf(11f, maxFontSize.value - 0.5f).coerceAtLeast(8f).sp
    BasicText(
        modifier = modifier,
        text = name,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = maxFontSize,
            stepSize = 0.5.sp
        ),
        style = baseStyle.copy(
            color = if (isMuted) Color.Gray else Color.White,
            textAlign = textAlign ?: TextAlign.Unspecified
        )
    )
}

@Composable
private fun SpacedColumn(
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        content()
    }
}

@WearPreview
@Composable
private fun MainPreview() {
    val journey = getParraTrip()
    val model = MockTripViewModel(
        tripListState = TripUiState.Success(listOf(journey)),
    )
    val journeyDetails = model.getJourneyDetails(journey)
    AppThemeBg {
        SpacedColumn {
            MainTripDetails(
                model = model,
                journey = journey,
                journeyDetails = journeyDetails,
                isCurrentPage = false,
                isAmbient = false
            )
        }
    }
}

@WearPreview
@Composable
private fun CancelledPreview() {
    val journey = getParraTrip().copy(isCancelled = TripStatus.Cancelled)
    val model = MockTripViewModel(
        tripListState = TripUiState.Success(listOf(journey)),
    )
    val journeyDetails = model.getJourneyDetails(journey)
    AppThemeBg {
        SpacedColumn {
            MainTripDetails(
                model = model,
                journey = journey,
                journeyDetails = journeyDetails,
                isCurrentPage = true,
                isAmbient = false
            )
        }
    }
}

@Preview(
    device = "id:wearos_small_round",
    backgroundColor = 0xff000000,
    showBackground = true,
    fontScale = 1.3f,
    group = "AutoSize"
)
@Composable
private fun LongNamesLargeFontPreview() {
    val journey = getParraTrip()
    val model = MockTripViewModel(
        tripListState = TripUiState.Success(listOf(journey)),
    )
    val base = model.getJourneyDetails(journey)
    val journeyDetails = base.copy(
        fromInfo = base.fromInfo.copy(
            name = "Westpoint Blacktown via Parramatta, Platform 16"
        ),
        toInfo = base.toInfo.copy(
            name = "Central Station Grand Concourse, Platform 25"
        )
    )
    AppThemeBg {
        SpacedColumn {
            MainTripDetails(
                model = model,
                journey = journey,
                journeyDetails = journeyDetails,
                isCurrentPage = true,
                isAmbient = false
            )
        }
    }
}

@WearPreview
@Composable
private fun AmbientPreview() {
    val journey = getParraTrip()
    val model = MockTripViewModel(
        tripListState = TripUiState.Success(listOf(journey)),
    )
    val journeyDetails = model.getJourneyDetails(journey)
    AppThemeBg {
        SpacedColumn {
            MainTripDetails(
                model = model,
                journey = journey,
                journeyDetails = journeyDetails,
                isCurrentPage = true,
                isAmbient = true
            )
        }
    }
}

