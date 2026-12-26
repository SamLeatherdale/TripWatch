package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.samleatherdale.tripwatch.common.myiconpack.NoSignal
import com.samleatherdale.tripwatch.wear.ui.theme.AppTheme
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

@Composable
fun RefreshButton(
    retryAction: () -> Unit,
    isError: Boolean,
    isLoading: Boolean,
) {
    val refreshIcon = if (isError) NoSignal else Icons.Default.Refresh
    val refreshBg = if (isError) MaterialTheme.colors.error else MaterialTheme.colors.primary
    CompactButton(
        onClick = retryAction,
        enabled = !isLoading,
        colors = ButtonDefaults.primaryButtonColors(backgroundColor = refreshBg)
    ) {
        if (isLoading && !LocalConfiguration.current.isScreenRound) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                indicatorColor = MaterialTheme.colors.primary,
                trackColor = Color.Unspecified
            )
        } else {
            Icon(
                imageVector = refreshIcon,
                contentDescription = androidx.compose.ui.res.stringResource(
                    com.samleatherdale.tripwatch.wear.R.string.cd_refresh
                ),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@WearPreview
@Composable
private fun DefaultPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = false, isLoading = false)
    }
}

@WearPreview
@Composable
private fun LoadingPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = false, isLoading = true)
    }
}

@WearPreview
@Composable
private fun ErrorPreview() {
    AppTheme {
        RefreshButton(retryAction = { }, isError = true, isLoading = false)
    }
}
