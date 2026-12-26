package com.samleatherdale.tripwatch.wear.ui.activity.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.samleatherdale.tripwatch.wear.R
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyListState
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.isAnyModeSelected
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.wear.ui.components.ScalingLazyColumnWithRotary
import com.samleatherdale.tripwatch.wear.ui.components.TransportIcon
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview
import com.samleatherdale.tripwatch.wear.ui.util.TrackedScreen

@Composable
fun ModeSelectionScreen(
    state: ScalingLazyListState,
    excludedModes: Set<String>?,
    onChange: (value: TransportMode, on: Boolean) -> Unit,
    title: String? = null,
    availableModes: List<TransportMode> = getSelectableModes().filter { it != TransportMode.WALK },
    isLoading: Boolean = false,
    onSelectAny: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    TrackedScreen(name = "ModeSelectionScreen")
    val isAnySelected = isAnyModeSelected(excludedModes, availableModes)
    val currentExcluded = excludedModes ?: emptySet()

    ScalingLazyColumnWithRotary(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colors.background),
        verticalArrangement = Arrangement.spacedBy(
            4.dp,
            alignment = Alignment.CenterVertically
        ),
        state = state
    ) {
        item(key = "settings_modes_title") {
            Text(
                text = title ?: stringResource(R.string.mode_selection_title),
                textAlign = TextAlign.Center
            )
        }
        if (isLoading) {
            item(key = "settings_modes_loading") {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.mode_selection_loading))
                }
            }
        } else {
            if (onSelectAny != null) {
                item(key = "settings_modes_any") {
                    ToggleChip(
                        modifier = Modifier.fillMaxWidth(),
                        checked = isAnySelected,
                        onCheckedChange = { onSelectAny() },
                        colors = ToggleChipDefaults.toggleChipColors(
                            checkedStartBackgroundColor = MaterialTheme.colors.surface,
                            checkedEndBackgroundColor = MaterialTheme.colors.surface,
                            checkedToggleControlColor = Color.White,
                            checkedContentColor = Color.White,
                            uncheckedContentColor = Color.White,
                        ),
                        label = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Commute,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(stringResource(R.string.mode_selection_any))
                            }
                        },
                        toggleControl = {
                            Icon(
                                imageVector = ToggleChipDefaults.checkboxIcon(
                                    checked = isAnySelected
                                ),
                                contentDescription = stringResource(
                                    if (isAnySelected) R.string.cd_on else R.string.cd_off
                                ),
                            )
                        },
                    )
                }
            }
            items(availableModes.size) {
                val mode = availableModes[it]
                ModeSelectionChip(
                    mode = mode,
                    onChange = onChange,
                    checked = !isAnySelected && !currentExcluded.contains(mode.value.toString())
                )
            }
        }
        if (onDone != null) {
            item(key = "settings_modes_done") {
                Chip(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onDone,
                    label = {
                        Text(
                            text = stringResource(R.string.action_done),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ModeSelectionChip(
    mode: TransportMode,
    checked: Boolean,
    onChange: (value: TransportMode, on: Boolean) -> Unit
) {
    val color = mode.color
    ToggleChip(
        modifier = Modifier.fillMaxWidth(),
        checked = checked,
        onCheckedChange = { onChange(mode, it) },
        colors = ToggleChipDefaults.toggleChipColors(
            checkedStartBackgroundColor = color,
            checkedEndBackgroundColor = color,
            checkedToggleControlColor = Color.White,
            checkedContentColor = Color.White,
            uncheckedContentColor = Color.White,
        ),
        label = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportIcon(mode = mode)
                Text(mode.getLabel(LocalContext.current))
            }
        },
        toggleControl = {
            Icon(
                imageVector = ToggleChipDefaults.checkboxIcon(
                    checked = checked
                ),
                contentDescription = stringResource(
                    if (checked) R.string.cd_on else R.string.cd_off
                )
            )
        }
    )
}

@WearPreview
@Composable
private fun ModeSelectionPreview() {
    AppTheme {
        ModeSelectionScreen(
            state = rememberScalingLazyListState(),
            excludedModes = setOf(),
            onChange = { _, _ -> },
            onSelectAny = {},
            onDone = {},
        )
    }
}

@WearPreview
@Composable
private fun ModeSelectionSinglePreview() {
    val available = getSelectableModes().filter { it != TransportMode.WALK }
    val excluded = available.filter { it != TransportMode.BUS }.map { it.value.toString() }.toSet()
    AppTheme {
        ModeSelectionScreen(
            state = rememberScalingLazyListState(initialCenterItemIndex = 3),
            availableModes = available,
            excludedModes = excluded,
            onChange = { _, _ -> },
            onSelectAny = {},
            onDone = {},
        )
    }
}

@WearPreview
@Composable
private fun ModeSelectionMultiPreview() {
    val available = getSelectableModes().filter { it != TransportMode.WALK }
    val excluded = available
        .filter { it != TransportMode.TRAIN && it != TransportMode.BUS }
        .map { it.value.toString() }
        .toSet()
    AppTheme {
        ModeSelectionScreen(
            state = rememberScalingLazyListState(initialCenterItemIndex = 3),
            availableModes = available,
            excludedModes = excluded,
            onChange = { _, _ -> },
            onSelectAny = {},
            onDone = {},
        )
    }
}

@WearPreview
@Composable
private fun ModeSelectionLoadingPreview() {
    AppTheme {
        ModeSelectionScreen(
            state = rememberScalingLazyListState(),
            excludedModes = setOf(),
            onChange = { _, _ -> },
            onSelectAny = {},
            onDone = {},
            isLoading = true,
        )
    }
}
