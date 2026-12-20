package com.samleatherdale.tripwatch.phone.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.myiconpack.Commute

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
    val isAnySelected = excludedModes == null || excludedModes.isEmpty()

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
                        Text("Loading modes...")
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
                    Text("Any")
                }
            },
            trailingIcon = {
                RadioButton(selected = isAnySelected, onClick = null)
            },
            onClick = {
                onSelectAny()
                onDismissRequest()
            },
        )
        HorizontalDivider()
        transitModes.forEach { mode ->
            ModeDropdownRow(
                mode = mode,
                excludedModes = excludedModes,
                onToggleMode = onToggleMode,
            )
        }
        if (walkMode != null) {
            HorizontalDivider()
            ModeDropdownRow(
                mode = walkMode,
                excludedModes = excludedModes,
                onToggleMode = onToggleMode,
            )
        }
    }
}

@Composable
private fun ModeDropdownRow(
    mode: TransportMode,
    excludedModes: Set<String>?,
    onToggleMode: (mode: TransportMode, included: Boolean) -> Unit,
) {
    val modeValue = mode.value.toString()
    val currentExcluded = excludedModes ?: emptySet()
    val isIncluded = modeValue !in currentExcluded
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
                Text(mode.niceName)
            }
        },
        trailingIcon = {
            Checkbox(checked = isIncluded, onCheckedChange = null)
        },
        onClick = {
            onToggleMode(mode, !isIncluded)
        },
    )
}
