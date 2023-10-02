package com.samleatherdale.tripwatch.wear.ui.theme

import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices

@Preview(
    device = WearDevices.SMALL_ROUND,
    backgroundColor = 0xff000000,
    showBackground = true,
    group = "Devices - Small Round",
    showSystemUi = true
)
annotation class WearPreview

@Preview(
    device = WearDevices.LARGE_ROUND,
    backgroundColor = 0xff000000,
    showBackground = true,
    group = "Devices - Large Round",
    showSystemUi = true
)
annotation class WearPreviewLarge

@Preview(
    device = WearDevices.SQUARE,
    backgroundColor = 0xff000000,
    showBackground = true,
    group = "Devices - Square",
    showSystemUi = true
)
annotation class WearPreviewSquare
