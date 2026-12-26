package com.samleatherdale.tripwatch.wear.ui.activity.main

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.hierarchicalFocusGroup
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerDefaults
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import androidx.wear.compose.material.*
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.google.android.horologist.compose.ambient.LocalAmbientState
import com.google.android.horologist.compose.layout.PagerScaffold
import com.samleatherdale.tripwatch.common.model.MockSavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.SavedTripPlannerJourney
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseExample
import com.samleatherdale.tripwatch.common.model.getTripPlannerResponseLateExample
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.common.model.mocks.stopParramatta
import com.samleatherdale.tripwatch.common.myiconpack.*
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.util.formatUserTime
import com.samleatherdale.tripwatch.common.util.getHoursMinutesDiff
import com.samleatherdale.tripwatch.common.util.getRelativeTimeString
import com.samleatherdale.tripwatch.common.util.getRunningRelativeText
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.model.TripUiState
import com.samleatherdale.tripwatch.wear.ui.activity.settings.SettingsActivity
import com.samleatherdale.tripwatch.wear.ui.components.CenterColumn
import com.samleatherdale.tripwatch.wear.ui.components.PagerScrollHandler
import com.samleatherdale.tripwatch.wear.ui.components.RefreshButton
import com.samleatherdale.tripwatch.wear.ui.components.burnInTranslation
import com.samleatherdale.tripwatch.wear.ui.theme.*
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.ZonedDateTime

internal data class MainTripPagerData(
    val pages: List<JourneyWithSource>,
    val currentPageIndex: Int,
)

internal fun buildMainTripPagerData(
    uiState: TripUiState,
    currentTrip: JourneyWithSource,
    isNavigation: Boolean,
    legCount: Int,
): MainTripPagerData {
    if (isNavigation) {
        return MainTripPagerData(
            pages = List(legCount.coerceAtLeast(1)) { currentTrip },
            currentPageIndex = 0,
        )
    }

    val journeys = if (uiState is TripUiState.Success) uiState.journeys else emptyList()
    if (journeys.isEmpty()) {
        return MainTripPagerData(
            pages = listOf(currentTrip),
            currentPageIndex = 0,
        )
    }

    val currentId = currentTrip.journey?.getId()
    val currentIdx = currentId?.let { id ->
        journeys.indexOfFirst { it.getId() == id }
    } ?: -1

    return if (currentIdx >= 0) {
        MainTripPagerData(
            pages = journeys.mapIndexed { idx, trip ->
                if (idx == currentIdx) {
                    currentTrip
                } else {
                    JourneyWithSource(
                        source = JourneySource.NoneSelected,
                        journey = trip,
                    )
                }
            },
            currentPageIndex = currentIdx,
        )
    } else {
        MainTripPagerData(
            pages = listOf(currentTrip) + journeys.map { trip ->
                JourneyWithSource(
                    source = JourneySource.NoneSelected,
                    journey = trip,
                )
            },
            currentPageIndex = 0,
        )
    }
}

internal fun resolvePageIndexAfterRefresh(
    pages: List<JourneyWithSource>,
    lastViewedTripId: String?,
    fallbackIndex: Int,
): Int {
    if (pages.isEmpty()) return 0
    if (lastViewedTripId != null) {
        val matchingIdx = pages.indexOfFirst { it.journey?.getId() == lastViewedTripId }
        if (matchingIdx >= 0) {
            return matchingIdx
        }
    }
    return fallbackIndex.coerceIn(0, pages.lastIndex)
}

internal fun buildMainTripFocusKey(
    isNavigation: Boolean,
    hasTrips: Boolean,
    watchedTripId: String?,
): String = "$isNavigation:$hasTrips:${watchedTripId.orEmpty()}"

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun MainTripViewScreen(
    model: TripViewModelInterface,
    navHostController: NavHostController,
) {
    TrackedScreen(name = "MainTripViewScreen".takeUnless {
        LocalAmbientState.current.isAmbient
    } ?: "MainTripViewScreenAmbient")

    val uiState = model.tripListState
    val currentTrip = model.getCurrentTrip()
    val journey = currentTrip.journey
    val legIndexes = journey?.let { trip ->
        trip.getLegsWithChangeovers()
            .mapIndexed { idx, leg -> idx to leg }
            .filter { !it.second.hasDeparted() }
            .map { it.first }
            .takeIf { it.isNotEmpty() }
    } ?: listOf(-1)
    val pagerData = buildMainTripPagerData(
        uiState = uiState,
        currentTrip = currentTrip,
        isNavigation = model.isNavigation,
        legCount = legIndexes.size,
    )

    val hasTrips = uiState is TripUiState.Success && uiState.journeys.isNotEmpty()
    val focusKey = buildMainTripFocusKey(
        isNavigation = model.isNavigation,
        hasTrips = hasTrips,
        watchedTripId = model.savedTrip?.journey?.getId(),
    )
    key(focusKey) {
        val pagerState = rememberPagerState(
            initialPage = pagerData.currentPageIndex,
            pageCount = { pagerData.pages.size },
        )
        val pageIdsKey = pagerData.pages.joinToString("\u0000") { it.journey?.getId().orEmpty() }
        var viewedTripId by rememberSaveable {
            mutableStateOf(pagerData.pages.getOrNull(pagerData.currentPageIndex)?.journey?.getId())
        }
        var lastPageIdsKey by rememberSaveable { mutableStateOf(pageIdsKey) }
        LaunchedEffect(pageIdsKey) {
            if (!model.isNavigation && lastPageIdsKey != pageIdsKey) {
                lastPageIdsKey = pageIdsKey
                val targetIdx = resolvePageIndexAfterRefresh(
                    pages = pagerData.pages,
                    lastViewedTripId = viewedTripId,
                    fallbackIndex = pagerState.currentPage,
                )
                if (targetIdx != pagerState.currentPage) {
                    pagerState.scrollToPage(targetIdx)
                }
                viewedTripId = pagerData.pages.getOrNull(targetIdx)?.journey?.getId()
            }
            snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { page ->
                    viewedTripId = pagerData.pages.getOrNull(page)?.journey?.getId()
                }
        }
        val coroutineScope = rememberCoroutineScope()
        val pagerScrollHandler = remember(pagerState, coroutineScope) {
            PagerScrollHandler(pagerState, coroutineScope)
        }

        PagerScaffold(
            modifier = Modifier.fillMaxSize(),
            pagerState = pagerState,
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (pagerState.currentPage > 0) {
                            Modifier.systemGestureExclusion()
                        } else {
                            Modifier
                        }
                    ),
                gestureInclusion = PagerDefaults.gestureInclusion(pagerState),
            ) { idx ->
                val legIdx = legIndexes.getOrNull(idx).takeIf { model.isNavigation }
                val currentJourney = pagerData.pages.getOrNull(idx) ?: currentTrip
                Box(
                    modifier = Modifier
                        .hierarchicalFocusGroup(idx == pagerState.currentPage)
                        .requestFocusOnHierarchyActive()
                        .onRotaryScrollEvent {
                            coroutineScope.launch {
                                pagerScrollHandler.scrollBy(it.verticalScrollPixels)
                            }
                            true
                        }
                        .focusable()
                ) {
                    MainTripViewPage(
                        model = model,
                        isCurrentPage = idx == pagerData.currentPageIndex,
                        onBackCurrentPage = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerData.currentPageIndex)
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
    }
}

@Composable
private fun MainTripViewPage(
    model: TripViewModelInterface,
    isCurrentPage: Boolean,
    onBackCurrentPage: () -> Unit = {},
    onClickTripList: () -> Unit = {},
    onClickRoute: () -> Unit = {},
    onClickNavigation: () -> Unit = {},
    currentJourney: JourneyWithSource,
    journeyDetails: JourneyDetails?,
) {
    val context = LocalContext.current
    val ambientState = LocalAmbientState.current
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
            .burnInTranslation(),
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
                if (ambientState.isAmbient) {
                    if (uiState is TripUiState.Success) {
                        Text(
                            text = stringResource(
                                R.string.main_trip_last_updated,
                                getRelativeTimeString(context, uiState.fetchTime)
                            ),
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
                            contentDescription = stringResource(R.string.cd_reverse),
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
                            contentDescription = stringResource(R.string.cd_settings),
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
                    isCurrentPage = isCurrentPage,
                    isAmbient = ambientState.isAmbient,
                )
            } else if (model.isLoading) {
                StopName(
                    name = model.currentTrip.origin.shortName()
                )
                Text(
                    text = stringResource(R.string.loading),
                    color = if (ambientState.isAmbient) Color.Unspecified else MaterialTheme.colors.secondary,
                )
                StopName(
                    name = model.currentTrip.destination?.shortName()
                        ?: stringResource(R.string.main_trip_all_departures),
                )
            } else {
                Column {
                    CenterColumn(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(
                                if (model.hasError()) R.string.trip_list_failed
                                else R.string.trip_list_empty
                            )
                        )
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
                if (ambientState.isAmbient) {
                    if (journeyDetails != null) {
                        Text(
                            text = getRunningRelativeText(
                                context,
                                journeyDetails.timeEst,
                                journeyDetails.timePlan
                            ),
                            fontSize = MaterialTheme.typography.caption2.fontSize
                        )
                    }

                } else {
                    if (isCurrentPage) {
                        CompactButton(
                            onClick = onClickTripList,
                            colors = iconButtonColors()
                        ) {
                            Icon(
                                imageVector = tripListIcon,
                                contentDescription = stringResource(R.string.cd_trip_list),
                                modifier = iconModifier
                            )
                        }
                    } else {
                        CompactButton(
                            onClick = onBackCurrentPage,
                            colors = iconButtonColors()
                        ) {
                            Icon(
                                imageVector = History,
                                contentDescription = stringResource(R.string.cd_back_to_current),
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
                            contentDescription = stringResource(R.string.cd_route),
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
                            contentDescription = stringResource(R.string.cd_navigation),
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
                contentDescription = stringResource(R.string.cd_trip_time),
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
                contentDescription = stringResource(R.string.cd_arrive),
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

@WearPreview
@Composable
private fun NavigationModePreview() {
    val previewNow = ZonedDateTime.now()
    val journey = DocsFixtures.rebaseTo(
        DocsFixtures.multiLegNavigationJourney,
        previewNow,
    )
    AppTheme {
        MainTripViewScreen(
            model = MockTripViewModel(
                tripListState = TripUiState.Success(
                    listOf(journey),
                    fetchTime = previewNow,
                ),
                isLoading = false,
                currentTrip = DocsFixtures.multiLegSavedTrip,
                savedTrip = SavedTripPlannerJourney(
                    journey = journey,
                    excludedModes = DocsFixtures.watchedNavigationJourney.excludedModes,
                    scheduleSettings = DocsFixtures.watchedNavigationJourney.scheduleSettings,
                ),
                isNavigation = true,
            ),
            navHostController = rememberSwipeDismissableNavController()
        )
    }
}
