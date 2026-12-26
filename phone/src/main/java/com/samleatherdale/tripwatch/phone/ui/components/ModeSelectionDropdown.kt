package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.samleatherdale.tripwatch.phone.R
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.model.getSelectableModes
import com.samleatherdale.tripwatch.common.model.isAnyModeSelected
import com.samleatherdale.tripwatch.common.myiconpack.Commute
import com.samleatherdale.tripwatch.phone.ui.theme.TripWatchTheme
import com.samleatherdale.tripwatch.phone.ui.theme.previewDevice

@Composable
fun ModeSelectionDropdown(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    availableModes: List<TransportMode>,
    excludedModes: Set<String>?,
    onSelectAny: () -> Unit,
    onToggleMode: (mode: TransportMode, included: Boolean) -> Unit,
    isLoading: Boolean = false,
) {
    val transitModes = availableModes.filter { it != TransportMode.WALK }
    val walkMode = availableModes.firstOrNull { it == TransportMode.WALK }
    val isAnySelected = isAnyModeSelected(excludedModes, availableModes)

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        if (isLoading) {
            DropdownMenuItem(
                enabled = false,
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                        Text(stringResource(R.string.mode_loading))
                    }
                },
                onClick = {},
            )
            return@DropdownMenu
        }

        DropdownMenuItem(
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier.size(22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Commute,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(stringResource(R.string.mode_any))
                }
            },
            trailingIcon = {
                Checkbox(checked = isAnySelected, onCheckedChange = null)
            },
            onClick = {
                onSelectAny()
            },
        )
        HorizontalDivider()
        transitModes.forEach { mode ->
            ModeDropdownRow(
                mode = mode,
                excludedModes = excludedModes,
                isAnySelected = isAnySelected,
                onToggleMode = onToggleMode,
            )
        }
        if (walkMode != null) {
            HorizontalDivider()
            ModeDropdownRow(
                mode = walkMode,
                excludedModes = excludedModes,
                isAnySelected = isAnySelected,
                onToggleMode = onToggleMode,
            )
        }
    }
}

@Composable
private fun ModeDropdownRow(
    mode: TransportMode,
    excludedModes: Set<String>?,
    isAnySelected: Boolean,
    onToggleMode: (mode: TransportMode, included: Boolean) -> Unit,
) {
    val modeValue = mode.value.toString()
    val currentExcluded = excludedModes ?: emptySet()
    val isSelected = !isAnySelected && modeValue !in currentExcluded
    DropdownMenuItem(
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier.size(22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    TransportIcon(mode)
                }
                Text(stringResource(mode.labelRes))
            }
        },
        trailingIcon = {
            Checkbox(checked = isSelected, onCheckedChange = null)
        },
        onClick = {
            onToggleMode(mode, !isSelected)
        },
    )
}

@Composable
private fun ModeSelectionDropdownPreviewHost(
    excludedModes: Set<String>?,
    isLoading: Boolean = false,
) {
    val modes = getSelectableModes()
    TripWatchTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            ) {
                ModeSelectionDropdown(
                    expanded = true,
                    onDismissRequest = {},
                    availableModes = modes,
                    excludedModes = excludedModes,
                    onSelectAny = {},
                    onToggleMode = { _, _ -> },
                    isLoading = isLoading,
                )
            }
        }
    }
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ModeSelectionDropdownAnyPreview() {
    ModeSelectionDropdownPreviewHost(excludedModes = emptySet())
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ModeSelectionDropdownSinglePreview() {
    val excluded = getSelectableModes()
        .filter { it != TransportMode.BUS }
        .map { it.value.toString() }
        .toSet()
    ModeSelectionDropdownPreviewHost(excludedModes = excluded)
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ModeSelectionDropdownMultiPreview() {
    val excluded = getSelectableModes()
        .filter { it != TransportMode.TRAIN && it != TransportMode.BUS }
        .map { it.value.toString() }
        .toSet()
    ModeSelectionDropdownPreviewHost(excludedModes = excluded)
}

@Preview(showBackground = true, device = previewDevice)
@Composable
private fun ModeSelectionDropdownLoadingPreview() {
    ModeSelectionDropdownPreviewHost(excludedModes = emptySet(), isLoading = true)
}
