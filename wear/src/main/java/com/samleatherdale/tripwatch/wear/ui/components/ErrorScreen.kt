package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.common.theme.Red400

/**
 * The home screen displaying the loading message.
 */
@Composable
fun ErrorScreen(
    retryAction: (() -> Unit)? = null
) {
    CenterColumn {
        ErrorStack(retryAction = retryAction)
    }
}

@Composable
fun ErrorStack(
    retryAction: (() -> Unit)? = null
) {
    Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = Red400)
    Text(text = "Failed to load", color = Red400)
    if (retryAction != null) {
        CompactChip(onClick = retryAction, label = { Text(text = "Retry") })
    }
}

@Preview(device = Devices.WEAR_OS_SMALL_ROUND, showSystemUi = true)
@Composable
private fun ErrorPreview() {
    ErrorScreen(retryAction = {})
}