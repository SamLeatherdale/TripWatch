package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.theme.AppThemeBg
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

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
    Icon(
        imageVector = Icons.Default.Warning,
        contentDescription = stringResource(R.string.cd_error),
        tint = MaterialTheme.colors.error
    )
    Text(text = stringResource(R.string.loading_failed), color = MaterialTheme.colors.error)
    if (retryAction != null) {
        CompactChip(onClick = retryAction, label = { Text(text = stringResource(R.string.retry)) })
    }
}

@WearPreview
@Composable
private fun ErrorPreview() {
    AppThemeBg {
        ErrorScreen()
    }
}