package com.samleatherdale.tripwatch.phone.ui.activity.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.MyIconPack
import com.samleatherdale.tripwatch.common.model.SavedTrip
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.toggleModeSelection
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.common.myiconpack.CompareArrowsVert
import com.samleatherdale.tripwatch.common.myiconpack.SelectAll
import com.samleatherdale.tripwatch.common.myiconpack.SelectNone
import com.samleatherdale.tripwatch.common.theme.bottomBorder
import com.samleatherdale.tripwatch.common.theme.warningColor
import com.samleatherdale.tripwatch.common.model.mocks.DocsFixtures
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.model.TripViewItem
import com.samleatherdale.tripwatch.phone.model.TripViewSegment
import com.samleatherdale.tripwatch.phone.ui.TrackedScreen
import com.samleatherdale.tripwatch.phone.ui.components.ModeSelectionDropdown
import com.samleatherdale.tripwatch.phone.ui.components.StopIcon
import com.samleatherdale.tripwatch.phone.ui.theme.PhonePreview
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable

private data class ImportSection(
    val key: String,
    val groupName: String?,
    val trips: List<TripViewItem.Trip>,
)

private fun buildNaturalSections(trips: List<TripViewItem.Trip>): List<ImportSection> {
    val sections = mutableListOf<ImportSection>()
    var currentGroup: String? = null
    var bucket = mutableListOf<TripViewItem.Trip>()
    var idx = 0
    fun flush() {
        if (bucket.isNotEmpty()) {
            sections.add(ImportSection(key = "${idx++}:${currentGroup ?: "ungrouped"}", groupName = currentGroup, trips = bucket))
            bucket = mutableListOf()
        }
    }
    for (trip in trips) {
        if (sections.isEmpty() && bucket.isEmpty()) {
            currentGroup = trip.groupName
        } else if (trip.groupName != currentGroup) {
            flush()
            currentGroup = trip.groupName
        }
        bucket.add(trip)
    }
    flush()
    return sections
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhoneTripImportSelectScreen(
    trips: List<TripViewItem.Trip>?,
    importError: String?,
    onImportTrips: (List<TripViewItem.Trip>) -> Job,
    onBack: () -> Unit,
    isResolvingStops: Boolean = false,
    existingTrips: List<SavedTrip> = emptyList(),
    initialShowAlreadyImported: Boolean = false,
    initialShowUnsupportedDialog: Boolean = true,
    initialSelectedTrips: Set<TripViewItem.Trip> = emptySet(),
) {
    val selected = remember {
        mutableStateMapOf<TripViewItem.Trip, Boolean>().apply {
            initialSelectedTrips.forEach { put(it, true) }
        }
    }
    val collapsedGroups = remember { mutableStateMapOf<String, Boolean>() }
    val showUnsupportedDialog = remember { mutableStateOf(initialShowUnsupportedDialog) }
    val showConfirmDialog = remember { mutableStateOf(false) }
    val showOverflowMenu = remember { mutableStateOf(false) }
    val showModeMenu = remember { mutableStateOf(false) }
    val showAlreadyImported = remember { mutableStateOf(initialShowAlreadyImported) }
    val hideUnsupported = remember { mutableStateOf(false) }
    val submitting = remember { mutableStateOf(false) }
    val searchState = rememberTextFieldState("")
    val searchQuery = searchState.text.toString()
    TrackedScreen(name = "TripImportSelectScreen")

    if (trips == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (importError != null) {
                Text(importError, color = MaterialTheme.colorScheme.error)
            } else {
                Text(
                    if (isResolvingStops) {
                        stringResource(R.string.import_select_resolving)
                    } else {
                        stringResource(R.string.import_select_downloading)
                    }
                )
                CircularProgressIndicator()
            }
        }
        return
    }

    val availableModes = remember(trips) {
        trips.flatMap { it.getTransportModes() }.toSet()
            .sortedBy { TransportMode.entries.indexOf(it) }
    }
    val excludedModes = remember { mutableStateMapOf<TransportMode, Boolean>() }

    val duplicateSet = remember(trips, existingTrips) {
        trips.filter { it.isDuplicateOf(existingTrips) }.toSet()
    }

    val hasActiveFilter = searchQuery.isNotBlank() ||
        excludedModes.values.any { it } ||
        hideUnsupported.value

    val filteredTrips = trips.filter { trip ->
        val matchesSearch = trip.matchesQuery(searchQuery)
        val matchesDuplicate = showAlreadyImported.value || trip !in duplicateSet
        val matchesSupported = !hideUnsupported.value || trip.isSupported()
        val modes = trip.getTransportModes()
        val matchesMode = modes.isEmpty() || modes.any { excludedModes[it] != true }
        matchesSearch && matchesDuplicate && matchesSupported && matchesMode
    }

    val selectedTrips = trips.filter { selected.getOrDefault(it, false) }
    val selectedCount = selectedTrips.size
    val sections = remember(filteredTrips) { buildNaturalSections(filteredTrips) }

    if (showUnsupportedDialog.value && trips.any { !it.isSupported() }) {
        AlertDialog(
            onDismissRequest = { showUnsupportedDialog.value = false },
            confirmButton = {
                TextButton(onClick = { showUnsupportedDialog.value = false }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            title = { Text(stringResource(R.string.import_select_unsupported_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.import_select_unsupported_body_1))
                    Text(stringResource(R.string.import_select_unsupported_body_2))
                    Text(stringResource(R.string.import_select_unsupported_body_3))
                }
            }
        )
    }

    if (showConfirmDialog.value) {
        val unsupportedSelected = selectedTrips.count { !it.isSupported() }
        val replacingCount = selectedTrips.count { it in duplicateSet }
        AlertDialog(
            onDismissRequest = { showConfirmDialog.value = false },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog.value = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog.value = false
                        submitting.value = true
                        onImportTrips(selectedTrips).invokeOnCompletion { submitting.value = false }
                    }
                ) {
                    Text(stringResource(R.string.action_import))
                }
            },
            title = {
                Text(
                    pluralStringResource(
                        R.plurals.import_select_confirm_title,
                        selectedCount,
                        selectedCount,
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.import_select_confirm_body))
                    if (unsupportedSelected > 0) {
                        Text(
                            pluralStringResource(
                                R.plurals.import_select_unsupported_warning,
                                unsupportedSelected,
                                unsupportedSelected,
                            ),
                            color = warningColor,
                        )
                    }
                    if (replacingCount > 0) {
                        Text(
                            pluralStringResource(
                                R.plurals.import_select_replace_warning,
                                replacingCount,
                                replacingCount,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
                Text(
                    if (selectedCount > 0) {
                        pluralStringResource(
                            R.plurals.import_select_title_count,
                            selectedCount,
                            selectedCount,
                        )
                    } else {
                        stringResource(R.string.import_select_title)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    enabled = selectedCount > 0 && !submitting.value,
                    onClick = { showConfirmDialog.value = true },
                    modifier = Modifier.size(40.dp),
                ) {
                    if (submitting.value) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.cd_import_selected_trips),
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { showOverflowMenu.value = true },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_options),
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu.value,
                        onDismissRequest = { showOverflowMenu.value = false },
                    ) {
                        val selectLabel = if (hasActiveFilter) {
                            pluralStringResource(
                                R.plurals.import_select_matching,
                                filteredTrips.size,
                                filteredTrips.size,
                            )
                        } else {
                            stringResource(R.string.import_select_all)
                        }
                        val deselectLabel = if (hasActiveFilter) {
                            pluralStringResource(
                                R.plurals.import_deselect_matching,
                                filteredTrips.size,
                                filteredTrips.size,
                            )
                        } else {
                            stringResource(R.string.import_deselect_all)
                        }
                        DropdownMenuItem(
                            text = { Text(selectLabel) },
                            leadingIcon = { Icon(MyIconPack.SelectAll, contentDescription = null) },
                            onClick = {
                                filteredTrips.forEach { selected[it] = true }
                                showOverflowMenu.value = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(deselectLabel) },
                            leadingIcon = { Icon(MyIconPack.SelectNone, contentDescription = null) },
                            onClick = {
                                if (hasActiveFilter) {
                                    filteredTrips.forEach { selected[it] = false }
                                } else {
                                    selected.clear()
                                }
                                showOverflowMenu.value = false
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = {
                                Text(
                                    pluralStringResource(
                                        R.plurals.import_show_already_imported,
                                        duplicateSet.size,
                                        duplicateSet.size,
                                    )
                                )
                            },
                            trailingIcon = {
                                Checkbox(
                                    checked = showAlreadyImported.value,
                                    onCheckedChange = null,
                                )
                            },
                            onClick = {
                                showAlreadyImported.value = !showAlreadyImported.value
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.import_hide_unsupported)) },
                            trailingIcon = {
                                Checkbox(
                                    checked = hideUnsupported.value,
                                    onCheckedChange = null,
                                )
                            },
                            onClick = {
                                hideUnsupported.value = !hideUnsupported.value
                            }
                        )
                    }
                }
            }
        }

        // Slim search bar + transit mode filter popup
        val searchPlaceholder = stringResource(R.string.import_search_placeholder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.cd_search_trips),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            stringResource(R.string.import_search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    BasicTextField(
                        state = searchState,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription = searchPlaceholder
                            },
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchState.clearText() },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (availableModes.isNotEmpty()) {
                val hasModeFilter = excludedModes.values.any { it }
                Box {
                    IconButton(
                        onClick = { showModeMenu.value = true },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Commute,
                            contentDescription = stringResource(R.string.cd_filter_transit_type),
                            modifier = Modifier.size(22.dp),
                            tint = if (hasModeFilter) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                    ModeSelectionDropdown(
                        expanded = showModeMenu.value,
                        onDismissRequest = { showModeMenu.value = false },
                        availableModes = availableModes,
                        excludedModes = excludedModes.filterValues { it }.keys.map { it.value.toString() }.toSet(),
                        onSelectAny = {
                            excludedModes.clear()
                        },
                        onToggleMode = { mode, included ->
                            val currentExcluded = excludedModes.filterValues { it }.keys
                                .map { it.value.toString() }
                                .toSet()
                            val updated = toggleModeSelection(
                                currentExcluded = currentExcluded,
                                availableModes = availableModes,
                                mode = mode,
                                included = included,
                            )
                            excludedModes.clear()
                            availableModes
                                .filter { it.value.toString() in updated }
                                .forEach { excludedModes[it] = true }
                        },
                    )
                }
            }
        }

        if (filteredTrips.isEmpty()) {
            val emptyMessage = when {
                searchQuery.isNotBlank() -> stringResource(R.string.import_empty_search, searchQuery)
                !showAlreadyImported.value && duplicateSet.size == trips.size && trips.isNotEmpty() ->
                    stringResource(R.string.import_empty_already_imported)
                else -> stringResource(R.string.import_empty_filters)
            }
            Text(
                emptyMessage,
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                sections.forEach { section ->
                    val groupName = section.groupName
                    val isCollapsed = groupName != null &&
                        searchQuery.isBlank() &&
                        collapsedGroups.getOrDefault(section.key, false)

                    if (groupName != null) {
                        stickyHeader(key = "header:${section.key}") {
                            val selectedInGroup = section.trips.count { selected.getOrDefault(it, false) }
                            val toggleState = when (selectedInGroup) {
                                0 -> ToggleableState.Off
                                section.trips.size -> ToggleableState.On
                                else -> ToggleableState.Indeterminate
                            }
                            GroupHeader(
                                name = groupName,
                                selectedCount = selectedInGroup,
                                totalCount = section.trips.size,
                                toggleState = toggleState,
                                collapsed = isCollapsed,
                                onToggleSelectGroup = {
                                    val selectAll = toggleState != ToggleableState.On
                                    section.trips.forEach { selected[it] = selectAll }
                                },
                                onToggleCollapse = {
                                    collapsedGroups[section.key] = !isCollapsed
                                },
                            )
                        }
                    }

                    if (!isCollapsed) {
                        itemsIndexed(
                            items = section.trips,
                            key = { idx, _ -> "${section.key}:$idx" },
                        ) { _, trip ->
                            Trip(
                                trip = trip,
                                selected = selected.getOrDefault(trip, false),
                                isDuplicate = trip in duplicateSet,
                                onSelectedChange = { selected[trip] = it },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupHeader(
    name: String,
    selectedCount: Int,
    totalCount: Int,
    toggleState: ToggleableState,
    collapsed: Boolean,
    onToggleSelectGroup: () -> Unit,
    onToggleCollapse: () -> Unit,
) {
    val selectGroupDescription = stringResource(R.string.cd_select_group, name)
    val expandGroupDescription = stringResource(R.string.cd_expand_group, name)
    val collapseGroupDescription = stringResource(R.string.cd_collapse_group, name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onToggleCollapse)
            .padding(vertical = 2.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TriStateCheckbox(
            state = toggleState,
            onClick = onToggleSelectGroup,
            modifier = Modifier.semantics {
                contentDescription = selectGroupDescription
            },
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = if (selectedCount > 0) "$selectedCount/$totalCount" else "$totalCount",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Icon(
            imageVector = if (collapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
            contentDescription = if (collapsed) expandGroupDescription else collapseGroupDescription,
            modifier = Modifier
                .padding(end = 4.dp)
                .size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Trip(
    trip: TripViewItem.Trip,
    selected: Boolean,
    isDuplicate: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    val contentAlpha = if (isDuplicate) 0.55f else 1f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bottomBorder(1.dp, SolidColor(MaterialTheme.colorScheme.outlineVariant))
            .clickable(onClick = { onSelectedChange(!selected) })
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .alpha(contentAlpha),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = onSelectedChange,
            modifier = Modifier.offset(y = (-10).dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            trip.segments.forEachIndexed { idx, segment ->
                val customLabel = trip.userSrcName?.takeIf { idx == 0 && it.isNotBlank() }
                TripSegment(
                    name = segment.src,
                    mode = segment.getTransportMode(),
                    supported = segment.isSrcSupported(),
                    customName = customLabel,
                )
            }
            trip.segments.last().let { last ->
                val customLabel = trip.userDstName?.takeIf { it.isNotBlank() }
                TripSegment(
                    name = last.dst,
                    mode = last.getTransportMode(),
                    supported = last.isDstSupported(),
                    customName = customLabel,
                )
            }
            if (isDuplicate) {
                Text(
                    stringResource(R.string.import_already_imported),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 22.dp, top = 1.dp),
                )
            }
        }
        if (trip.hasReverseStops()) {
            Icon(
                imageVector = CompareArrowsVert,
                contentDescription = stringResource(R.string.cd_supports_reverse),
                modifier = Modifier
                    .padding(top = 4.dp, end = 6.dp)
                    .size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TripSegment(
    name: String,
    mode: TransportMode?,
    supported: Boolean,
    customName: String? = null,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            StopIcon(mode = mode)
            if (!supported) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = stringResource(R.string.cd_unsupported_stop),
                    modifier = Modifier.size(16.dp),
                    tint = warningColor,
                )
            }
        }
        Column {
            Text(
                customName ?: name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = TextDecoration.LineThrough.takeUnless { supported },
            )
            if (customName != null && customName != name) {
                Text(
                    name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough.takeUnless { supported },
                )
            }
        }
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreview() {
    val mockTrips = listOf(
        TripViewItem.Trip(
            groupName = "City Buses",
            userSrcName = "Westpoint",
            segments = listOf(
                TripViewSegment.mock(
                    src = "Blacktown, Westpoint Bus Interchange",
                    dst = "Parramatta, Parramatta Station",
                    timetable = "syd-buses",
                ),
            )
        ),
        TripViewItem.Trip(
            groupName = "City Buses",
            segments = listOf(
                TripViewSegment.mock(
                    src = "City, Wynyard Station, Clarence St",
                    dst = "Central, Eddy Ave",
                    timetable = "syd-buses",
                ),
                TripViewSegment.mock(
                    src = "Central",
                    dst = "Parramatta",
                    timetable = "syd-trains",
                ),
            )
        ),
    )
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = mockTrips,
            importError = null,
            onImportTrips = { NonCancellable },
            onBack = {},
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreviewEmpty() {
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = null,
            importError = null,
            onImportTrips = { NonCancellable },
            onBack = {}
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectPreviewError() {
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = null,
            importError = "Failed to download file",
            onImportTrips = { NonCancellable },
            onBack = {}
        )
    }
}

@PhonePreview
@Composable
private fun PhoneTripImportSelectRichPreview() {
    val existing = DocsFixtures.multiLegSavedTrip
    val duplicateTrip = TripViewItem.Trip(
        groupName = "Work Commute",
        userSrcName = "Home",
        userDstName = "Office",
        segments = listOf(
            TripViewSegment(
                src = "Parramatta",
                srcId = "215020",
                dst = "Epping",
                dstId = "212110",
                timetable = "syd-trains",
                srcResolvedSupported = true,
                dstResolvedSupported = true,
                srcResolvedName = "Parramatta Station",
                dstResolvedName = "Epping Station",
            ),
            TripViewSegment(
                src = "Epping",
                srcId = "212110",
                dst = "Chatswood",
                dstId = "206710",
                timetable = "syd-trains",
                srcResolvedSupported = true,
                dstResolvedSupported = true,
                srcResolvedName = "Epping Station",
                dstResolvedName = "Chatswood Station",
            ),
        ),
    )
    val ferryBusTrip = TripViewItem.Trip(
        groupName = "Weekend",
        segments = listOf(
            TripViewSegment(
                src = "Rydalmere Wharf",
                srcId = "211655",
                dst = "Circular Quay",
                dstId = "200020",
                timetable = "syd-ferries",
                srcResolvedSupported = true,
                dstResolvedSupported = true,
                srcResolvedName = "Rydalmere Wharf",
                dstResolvedName = "Circular Quay Wharf 5",
            ),
        ),
    )
    val busTrainTrip = TripViewItem.Trip(
        groupName = "Work Commute",
        segments = listOf(
            TripViewSegment(
                src = "Rouse Hill Station",
                srcId = "2155384",
                dst = "Westmead",
                dstId = "10101714",
                timetable = "syd-buses",
                srcResolvedSupported = true,
                dstResolvedSupported = true,
                srcResolvedName = "Rouse Hill Station",
                dstResolvedName = "Westmead Childrens Hospital",
            ),
            TripViewSegment(
                src = "Westmead",
                srcId = "10101714",
                dst = "Parramatta Square",
                dstId = "215020",
                timetable = "syd-lightrail",
                srcResolvedSupported = true,
                dstResolvedSupported = true,
                srcResolvedName = "Childrens Hospital Light Rail",
                dstResolvedName = "Parramatta Square",
            ),
        ),
    )
    val trips = listOf(busTrainTrip, duplicateTrip, ferryBusTrip)
    TripWatchTheme(darkTheme = true) {
        PhoneTripImportSelectScreen(
            trips = trips,
            importError = null,
            onImportTrips = { NonCancellable },
            onBack = {},
            existingTrips = listOf(existing),
            initialShowAlreadyImported = true,
            initialShowUnsupportedDialog = false,
            initialSelectedTrips = setOf(busTrainTrip, ferryBusTrip),
        )
    }
}
