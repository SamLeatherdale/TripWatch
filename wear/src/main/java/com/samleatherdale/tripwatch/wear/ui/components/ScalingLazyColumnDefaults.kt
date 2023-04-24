package com.samleatherdale.tripwatch.wear.ui.components

import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.layout.ScalingLazyColumnDefaults

@OptIn(ExperimentalHorologistApi::class)
val columnStartFirst = ScalingLazyColumnDefaults.scalingLazyColumnDefaults(
    initialCenterIndex = 0
)

@OptIn(ExperimentalHorologistApi::class)
val columnStartCentered = ScalingLazyColumnDefaults.scalingLazyColumnDefaults(
    initialCenterIndex = 1
)