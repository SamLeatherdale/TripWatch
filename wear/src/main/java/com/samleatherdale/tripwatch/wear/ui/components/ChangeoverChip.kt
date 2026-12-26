package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.R as CommonR
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.model.ChangeoverStatus
import com.samleatherdale.tripwatch.common.myiconpack.Error
import com.samleatherdale.tripwatch.common.myiconpack.Warning
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.getChangeoverColor

@Composable
fun ChangeoverChip(
    changeoverStatus: ChangeoverStatus,
    onClick: () -> Unit,
) {
    val label = stringResource(
        CommonR.string.common_changeover_transfer,
        stringResource(changeoverStatus.messageRes)
    )
    CompactChip(
        onClick = onClick,
        label = {
            Text(text = label)
        },
        colors = ChipDefaults.chipColors(
            getChangeoverColor(changeoverStatus = changeoverStatus)
        ),
        icon = {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = Warning.takeIf { changeoverStatus == ChangeoverStatus.Warning }
                    ?: Error,
                contentDescription = label
            )
        },
    )
}

@Preview
@Composable
private fun ChangeoverChipPreview() {
    AppTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChangeoverChip(changeoverStatus = ChangeoverStatus.Warning) {}
            ChangeoverChip(changeoverStatus = ChangeoverStatus.Impossible) {}
        }
    }
}
