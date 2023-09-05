package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.ResourceBuilders
import com.google.android.horologist.compose.tools.buildDeviceParameters
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.theme.trainColor

internal val primary = trainColor.toArgb()
internal const val surface = 0xFF303133.toInt()
internal const val onSurface = 0xFFFAFAFA.toInt()
internal val primaryProp = ColorBuilders.ColorProp.Builder(primary).build()
internal val surfaceProp = ColorBuilders.ColorProp.Builder(surface).build()
internal val onSurfaceProp = ColorBuilders.ColorProp.Builder(onSurface).build()
internal fun Context.deviceParams() = buildDeviceParameters(resources)

internal val getResources: ResourceBuilders.Resources.Builder.() -> Unit = {
    listOf(
        TransportMode.WALK,
        TransportMode.CHANGE,
        TransportMode.WAIT
    ).forEach {
        addIdToImageMapping(
            it.name,
            ResourceBuilders.ImageResource.Builder()
                .setAndroidResourceByResId(
                    ResourceBuilders.AndroidImageResourceByResId.Builder()
                        .setResourceId(it.drawable)
                        .build()
                ).build()
        )
    }

}