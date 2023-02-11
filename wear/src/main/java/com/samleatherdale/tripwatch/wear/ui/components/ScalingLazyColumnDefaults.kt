package com.samleatherdale.tripwatch.wear.ui.components

import com.google.android.horologist.compose.layout.ScalingLazyColumnDefaults
import com.google.android.horologist.compose.navscaffold.ExperimentalHorologistComposeLayoutApi

@OptIn(ExperimentalHorologistComposeLayoutApi::class)
val columnStartCentered = ScalingLazyColumnDefaults.scalingLazyColumnDefaults(
    initialCenterIndex = 1
)