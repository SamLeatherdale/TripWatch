package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.theme.WearPreview

@Composable
fun LoadingSpinner() {
    CircularProgressIndicator(
        indicatorColor = MaterialTheme.colors.secondary,
        trackColor = MaterialTheme.colors.onBackground.copy(alpha = 0.1f),
        strokeWidth = 4.dp
    )
}

/**
 * The home screen displaying the loading message.
 */
@Composable
fun LoadingScreen() {
    CenterColumn {
        Text(text = stringResource(R.string.loading))
    }
}

@WearPreview
@Composable
private fun LoadingPreview() {
    LoadingScreen()
}