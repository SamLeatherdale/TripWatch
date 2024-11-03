package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.RequestFocusWhenActive
import androidx.wear.compose.foundation.rememberActiveFocusRequester
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.compose.ambient.AmbientState
import com.google.android.horologist.compose.ambient.AmbientStateUpdate
import com.google.android.horologist.compose.pager.PagerScreen
import com.samleatherdale.tripwatch.common.model.MockSavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseLateExample
import com.samleatherdale.tripwatch.common.model.mocks.stopParramatta
import com.samleatherdale.tripwatch.common.myiconpack.*
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.isAmbient
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.CenterColumn
import com.samleatherdale.tripwatch.wear.ui.components.PagerScrollHandler
import com.samleatherdale.tripwatch.wear.ui.components.RefreshButton
import com.samleatherdale.tripwatch.wear.ui.components.burnInTranslation
import com.samleatherdale.tripwatch.wear.ui.theme.*
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.ZonedDateTime

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun MainTripViewScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController,
    ambientUpdate: AmbientStateUpdate = AmbientStateUpdate(AmbientState.Interactive)
) {
    TrackedScreen(name = "MainTripViewScreen".takeUnless {
        ambientUpdate.isAmbient()
    } ?: "MainTripViewScreenAmbient")

    val uiState = model.tripListState
    val currentTrip = model.getCurrentTrip()
    val journey = currentTrip.journey
    val tripList = if (uiState is TripUiState.Success) {
        uiState.journeys.filter {
            it.getId() != journey?.getId()
        }
    } else listOf()
    val legIndexes = journey?.let { trip ->
        trip.getLegsWithChangeovers()
            .mapIndexed { idx, leg -> idx to leg }
            .filter { !it.second.hasDeparted() }
            .map { it.first }
            .takeIf { it.isNotEmpty() }
    } ?: listOf(-1)

    val pagerState = rememberPagerState(pageCount = {
        if (model.isNavigation) {
            legIndexes.size
        } else if (tripList.isNotEmpty()) {
            tripList.size + 1 // Add one for the current trip
        } else {
            1 // Trip list is being loaded
        }
    })
    val coroutineScope = rememberCoroutineScope()
    val pagerScrollHandler = remember { PagerScrollHandler(pagerState, coroutineScope) }
    val focusRequester = rememberActiveFocusRequester()
    val modifier = Modifier
        .onRotaryScrollEvent {
            coroutineScope.launch {
                pagerScrollHandler.scrollBy(it.verticalScrollPixels)
            }
            true
        }
        .focusRequester(focusRequester)
        .focusable()

    PagerScreen(modifier = modifier, state = pagerState) { idx ->
        val legIdx = legIndexes.getOrNull(idx).takeIf { model.isNavigation }
        val currentJourney = if (idx == 0 || model.isNavigation) {
            currentTrip
        } else {
            JourneyWithSource(
                source = JourneySource.NoneSelected,
                tripList.getOrNull(idx - 1) // Subtract one for the current trip
            )
        }
        Box {
            RequestFocusWhenActive(focusRequester = focusRequester)
            MainTripViewPage(
                model = model,
                ambientUpdate = ambientUpdate,
                isFirstPage = idx == 0,
                onBackFirstPage = {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                },
                onClickTripList = { navHostController.navigate(MainActivityRoute.TripList) },
                onClickRoute = {
                    currentJourney.journey?.let {
                        navHostController.navigate(
                            route = MainActivityRoute.TripDetails(
                                tripId = it.getId()
                            )
                        )
                    }
                },
                onClickNavigation = {
                    model.toggleIsNavigation(trip = currentJourney.journey)
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                },
                currentJourney = currentJourney,
                journeyDetails = currentJourney.journey?.let {
                    getJourneyDetails(
                        it,
                        model.isNavigation,
                        true,
                        forceLegIdx = legIdx
                    )
                }
            )
        }
    }
}

@Composable
private fun MainTripViewPage(
    model: TripViewModelInterface,
    isFirstPage: Boolean,
    onBackFirstPage: () -> Unit = {},
    onClickTripList: () -> Unit = {},
    onClickRoute: () -> Unit = {},
    onClickNavigation: () -> Unit = {},
    currentJourney: JourneyWithSource,
    journeyDetails: JourneyDetails?,
    ambientUpdate: AmbientStateUpdate
) {
    val context = LocalContext.current
    val iconModifier = Modifier.size(24.dp)
    val buttonRowHeight = 36.dp

    @Composable
    fun iconButtonColors(color: Color? = null) =
        ButtonDefaults.primaryButtonColors(backgroundColor = color ?: MaterialTheme.colors.primary)

    val uiState = model.tripListState
    val journey = currentJourney.journey
    val tripListIcon = when (currentJourney.source) {
        JourneySource.NoneSelected -> {
            ListGo
        }

        JourneySource.Selected -> {
            ListCheck
        }

        JourneySource.NotFound -> {
            ListCross
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background)
            .padding(top = 8.dp, bottom = 12.dp)
            .burnInTranslation(ambientUpdate = ambientUpdate),
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonRowHeight),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ambientUpdate.isAmbient()) {
                    if (uiState is TripUiState.Success) {
                        Text(
                            text = "Last updated ${getRelativeTimeString(uiState.fetchTime)}",
                            fontSize = MaterialTheme.typography.caption2.fontSize
                        )
                    }
                } else {
                    RefreshButton(
                        retryAction = { model.getTrips() },
                        isError = model.hasConnectionError(),
                        isLoading = model.isLoading
                    )
                    CompactButton(
                        onClick = { model.reverseTrip() },
                        colors = iconButtonColors(),
                    ) {
                        Icon(
                            imageVector = CompareArrowsVert,
                            contentDescription = "Reverse",
                            modifier = iconModifier
                        )
                    }
                    CompactButton(
                        onClick = {
                            context.startActivity(Intent(context, SettingsActivity::class.java))
                        },
                        colors = iconButtonColors()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            modifier = iconModifier
                        )
                    }

                }
            }
            if (journey != null && journeyDetails != null) {
                MainTripDetails(
                    model = model,
                    journey = journey,
                    journeyDetails = journeyDetails,
                    isFirstPage = isFirstPage,
                    isAmbient = ambientUpdate.isAmbient(),
                )
            } else if (model.isLoading) {
                StopName(
                    name = model.currentTrip.origin.shortName()
                )
                Text(
                    text = stringResource(R.string.loading),
                    color = if (ambientUpdate.isAmbient()) Color.Unspecified else MaterialTheme.colors.secondary,
                )
                StopName(
                    name = model.currentTrip.destination?.shortName() ?: "All departures",
                )
            } else {
                Column {
                    CenterColumn(modifier = Modifier.fillMaxWidth()) {
                        Text(text = if (model.hasError()) "Failed to load trips" else "No trips found")
                        val error = model.error?.message
                        if (error != null) {
                            Text(
                                fontSize = 10.sp,
                                text = error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonRowHeight),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (ambientUpdate.isAmbient()) {
                    if (journeyDetails != null) {
                        Text(
                            text = getRunningRelativeText(
                                journeyDetails.timeEst,
                                journeyDetails.timePlan
                            ),
                            fontSize = MaterialTheme.typography.caption2.fontSize
                        )
                    }

                } else {
                    if (isFirstPage) {
                        CompactButton(
                            onClick = onClickTripList,
                            colors = iconButtonColors()
                        ) {
                            Icon(
                                imageVector = tripListIcon,
                                contentDescription = "Trip list",
                                modifier = iconModifier
                            )
                        }
                    } else {
                        CompactButton(
                            onClick = onBackFirstPage,
                            colors = iconButtonColors()
                        ) {
                            Icon(
                                imageVector = History,
                                contentDescription = "Back to current",
                                modifier = iconModifier
                            )
                        }
                    }
                    val isChangeoverImpossible = journey?.getChangeoverStatus()
                    CompactButton(
                        enabled = journey != null,
                        colors = iconButtonColors(
                            color = if (isChangeoverImpossible != null) {
                                getChangeoverColor(changeoverStatus = isChangeoverImpossible)
                            } else if (model.hasSelectedTrip() && currentJourney.source is JourneySource.Selected) {
                                Green500
                            } else MaterialTheme.colors.primary
                        ),
                        onClick = onClickRoute,
                    ) {
                        Icon(
                            imageVector = Route.takeUnless { isChangeoverImpossible != null }
                                ?: Transfer,
                            contentDescription = "Route",
                            modifier = iconModifier
                        )
                    }
                    CompactButton(
                        enabled = journey?.isDepartureOnly == false,
                        onClick = onClickNavigation,
                        colors = iconButtonColors(
                            color = if (model.isNavigation) Green500 else MaterialTheme.colors.primary
                        ),
                    ) {
                        Icon(
                            imageVector = Directions,
                            contentDescription = "Navigation",
                            modifier = iconModifier
                        )
                    }
                }
            }

            if (journey != null) {
                BottomTimeText(
                    departTime = journey.getDepartureEst().takeIf { journey.isDepartureInFuture() },
                    arriveTime = journey.getArrivalEst()
                )
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
fun BottomTimeText(
    departTime: ZonedDateTime?,
    arriveTime: ZonedDateTime
) {
    val duration = getHoursMinutesDiff(arriveTime, departTime ?: ZonedDateTime.now())
    val arrive = formatUserTime(LocalContext.current, arriveTime, true)

    val iconModifier = Modifier.size(14.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    ) {
        Row {
            Icon(
                imageVector = TripTime,
                contentDescription = "Trip time",
                modifier = iconModifier
            )
            Text(
                text = duration,
                fontSize = 10.sp,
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
                fontSize = 10.sp,
            )
        }
    }
}

@WearPreview
@Composable
private fun DefaultPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun AmbientPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun EmptyPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(listOf())
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun EmptyWithSelectedPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(listOf()),
                savedTrip = MockSavedTripPlannerJourney()
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@WearPreviewLarge
@WearPreviewSquare
@Composable
private fun NoSelectedTrip() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseLateExample()),
                savedTrip = null,
                isNavigation = true,
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun LoadingPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
                isLoading = true
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun LoadingErrorPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Initial,
                isLoading = false,
                error = IOException("This is a really long error message like Failed to resolve hostname api.transport.nsw.gov.au")
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}

@WearPreview
@Composable
private fun ErrorPreview() {
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(getTripPlannerResponseExample()),
                error = IOException("This is a really long error message like Failed to resolve hostname api.transport.nsw.gov.au"),
                currentTrip = SavedTrip(
                    stops = listOf(stopParramatta)
                )
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}
