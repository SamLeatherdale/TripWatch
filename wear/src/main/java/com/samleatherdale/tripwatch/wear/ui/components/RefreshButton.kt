package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.icons.CloudOff
import com.samleatherdale.tripwatch.common.theme.FgBgColor
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme

@Composable
fun RefreshButton(
    retryAction: () -> Unit,
    isError: Boolean,
    isLoading: Boolean,
) {
    val refreshIcon = if (isError) CloudOff else Icons.Default.Refresh
    val refreshBg = if (isError) FgBgColor.VeryLate.bg else MaterialTheme.colors.primary
    CompactButton(
        onClick = retryAction,
        enabled = !isLoading,
        colors = ButtonDefaults.primaryButtonColors(backgroundColor = refreshBg)
    ) {
        if (isLoading && !LocalContext.current.resources.configuration.isScreenRound) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                indicatorColor = MaterialTheme.colors.primary,
                trackColor = Color.Unspecified
            )
        } else {
            Icon(
                imageVector = refreshIcon,
                contentDescription = "Refresh",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun DefaultPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = false, isLoading = false)
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun LoadingPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = false, isLoading = true)
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ErrorPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = true, isLoading = false)
    }
}