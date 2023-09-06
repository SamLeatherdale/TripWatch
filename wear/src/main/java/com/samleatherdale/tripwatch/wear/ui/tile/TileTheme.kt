package com.samleatherdale.tripwatch.wear.ui.tile

import android.content.Context
import androidx.compose.ui.graphics.toArgb
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.material.Colors
import com.google.android.horologist.compose.tools.buildDeviceParameters
import com.samleatherdale.tripwatch.common.R
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.common.theme.Green500
import com.samleatherdale.tripwatch.common.theme.trainColor

internal val primary = trainColor.toArgb()
internal const val onPrimary = 0xFF000000.toInt()
internal const val surface = 0xFF303133.toInt()
internal const val onSurface = 0xFFFFFFFF.toInt()
internal val primaryProp = ColorBuilders.ColorProp.Builder(primary).build()
internal val surfaceProp = ColorBuilders.ColorProp.Builder(surface).build()
internal val onSurfaceProp = ColorBuilders.ColorProp.Builder(onSurface).build()
internal val buttonColors: Colors = Colors(
    primary,
    onPrimary,
    surface,
    onSurface
)
internal val selectedButtonColors: Colors = Colors(
    Green500.toArgb(),
    onSurface,
    surface,
    onSurface
)

internal fun Context.deviceParams() = buildDeviceParameters(resources)

const val RESOURCE_LIST = "list"
const val RESOURCE_ROUTE = "route"
const val RESOURCE_SETTINGS = "settings"
const val RESOURCE_DEPART = "depart"
const val RESOURCE_ARRIVE = "arrive"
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
    mapOf(
        Pair(RESOURCE_LIST, R.drawable.list),
        Pair(RESOURCE_ROUTE, R.drawable.route),
        Pair(RESOURCE_SETTINGS, R.drawable.settings),
        Pair(RESOURCE_DEPART, R.drawable.departure),
        Pair(RESOURCE_ARRIVE, R.drawable.arrive_location),
    ).forEach { (id, resourceId) ->
        addIdToImageMapping(
            id,
            ResourceBuilders.ImageResource.Builder()
                .setAndroidResourceByResId(
                    ResourceBuilders.AndroidImageResourceByResId.Builder()
                        .setResourceId(resourceId)
                        .build()
                ).build()
        )
    }
}