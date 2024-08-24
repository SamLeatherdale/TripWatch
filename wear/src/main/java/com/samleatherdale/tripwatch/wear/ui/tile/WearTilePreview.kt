package com.samleatherdale.tripwatch.wear.ui.tile


import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices

@Preview(
    device = WearDevices.SMALL_ROUND,
    group = "Devices - Small Round",
)
annotation class WearTilePreview

@Preview(
    device = WearDevices.LARGE_ROUND,
    group = "Devices - Large Round",
)
annotation class WearTilePreviewLarge

@Preview(
    device = WearDevices.SQUARE,
    group = "Devices - Square",
)
annotation class WearTilePreviewSquare

@WearTilePreview
@WearTilePreviewLarge
@WearTilePreviewSquare
annotation class WearTilePreviewAll

internal val onTilePreviewResourceRequest = { request: RequestBuilders.ResourcesRequest ->
    ResourceBuilders.Resources.Builder()
        .apply(getResources)
        .build()
}