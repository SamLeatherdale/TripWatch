package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.runtime.Composable
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState

@Composable
fun listStartCentered() = rememberScalingLazyListState(
    initialCenterItemIndex = 1
)