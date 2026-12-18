package com.samleatherdale.tripwatch.wear.ui.tile.components

import android.content.Context
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ProtoLayoutScope
import androidx.wear.protolayout.layout.androidImageResource
import androidx.wear.protolayout.layout.imageResource
import androidx.wear.protolayout.material.Text
import androidx.wear.protolayout.material.Typography
import com.samleatherdale.tripwatch.common.model.TransportMode
import com.samleatherdale.tripwatch.wear.ui.tile.onSurfaceProp

fun platformIcon(
    context: Context,
    platformName: String
): LayoutElementBuilders.LayoutElement {
    return LayoutElementBuilders.Box.Builder()
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBorder(
                    ModifiersBuilders.Border.Builder()
                        .setWidth(DimensionBuilders.dp(1f))
                        .setColor(onSurfaceProp)
                        .build()
                ).setPadding(
                    ModifiersBuilders.Padding.Builder()
                        .setStart(DimensionBuilders.dp(4f))
                        .setEnd(DimensionBuilders.dp(4f))
                        .setBottom(DimensionBuilders.dp(2f))
                        .setTop(DimensionBuilders.dp(2f))
                        .build()
                ).build()
        ).addContent(
            Text.Builder(
                context,
                platformName
            )
                .setColor(onSurfaceProp)
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .build()
        ).build()
}

fun modeIcon(
    scope: ProtoLayoutScope,
    mode: TransportMode
): LayoutElementBuilders.Image {
    return LayoutElementBuilders.Image.Builder(scope)
        .setWidth(DimensionBuilders.dp(18f))
        .setHeight(DimensionBuilders.dp(18f))
        .setImageResource(imageResource(androidImageResource(mode.drawable)))
        .build()
}

fun tileTransportIcon(
    context: Context,
    backgroundColor: ColorBuilders.ColorProp,
    text: String,
): LayoutElementBuilders.LayoutElement {
    return LayoutElementBuilders.Box.Builder()
        .setModifiers(
            ModifiersBuilders.Modifiers.Builder()
                .setBorder(
                    ModifiersBuilders.Border.Builder()
                        .setWidth(DimensionBuilders.dp(1f))
                        .setColor(onSurfaceProp)
                        .build()
                )
                .setPadding(
                    ModifiersBuilders.Padding.Builder()
                        .setStart(DimensionBuilders.dp(4f))
                        .setEnd(DimensionBuilders.dp(4f))
                        .setBottom(DimensionBuilders.dp(2f))
                        .setTop(DimensionBuilders.dp(2f))
                        .build()
                )
                .setBackground(
                    ModifiersBuilders.Background.Builder()
                        .setColor(backgroundColor)
                        .setCorner(
                            ModifiersBuilders.Corner.Builder()
                                .setRadius(
                                    DimensionBuilders.dp(20f)
                                ).build()
                        ).build()
                ).build()
        ).addContent(
            Text.Builder(
                context,
                text
            )
                .setColor(onSurfaceProp)
                .setTypography(Typography.TYPOGRAPHY_CAPTION3)
                .build()
        ).build()
}
