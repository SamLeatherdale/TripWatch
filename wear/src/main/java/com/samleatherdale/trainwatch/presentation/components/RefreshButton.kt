package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.CompactButton
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import com.samleatherdale.trainwatch.materialicons.CloudOff
import com.samleatherdale.trainwatch.presentation.theme.ColorVeryLate
import com.samleatherdale.trainwatch.presentation.viewmodel.TripViewModelInterface

@Composable
fun RefreshButton(
    model: TripViewModelInterface
) {
    if (LocalContext.current.resources.configuration.isScreenRound) {
        RefreshButtonCore(model = model, isRound = true, modifier = Modifier.size(32.dp))
    } else {
        RefreshTimer(
            lastRefresh = model.lastRefresh,
            isLoading = model.isLoading,
            modifier = Modifier.size(32.dp)
        ) {
            RefreshButtonCore(modifier = Modifier.size(28.dp), model = model, isRound = false)
        }
    }
}

@Composable
fun RefreshButtonCore(
    modifier: Modifier,
    model: TripViewModelInterface,
    isRound: Boolean
) {
    val retryAction = { model.getTrips() }
    val refreshIcon = if (model.isError != null) CloudOff else Icons.Default.Refresh
    val refreshBg = if (model.isError != null) ColorVeryLate.bg else MaterialTheme.colors.primary
    CompactButton(
        onClick = retryAction,
        enabled = !model.isLoading,
        colors = if (isRound) ButtonDefaults.primaryButtonColors(backgroundColor = MaterialTheme.colors.primary) else {
            ButtonDefaults.primaryButtonColors(
                backgroundColor = Color.Transparent,
                contentColor = refreshBg
            )
        }
    ) {
        Icon(
            imageVector = refreshIcon,
            contentDescription = "Refresh",
            modifier = Modifier.size(24.dp)
        )
    }
}