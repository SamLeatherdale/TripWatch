package com.samleatherdale.tripwatch.common.myiconpack

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.samleatherdale.tripwatch.common.MyIconPack

public val MyIconPack.CloudDownload: ImageVector
    get() {
        if (cloudDownload != null) {
            return cloudDownload!!
        }
        cloudDownload = Builder(
            name = "CloudDownload", defaultWidth = 24.0.dp, defaultHeight =
            24.0.dp, viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(260.0f, 779.999f)
                quadToRelative(-82.922f, 0.0f, -141.461f, -57.615f)
                quadToRelative(-58.538f, -57.615f, -58.538f, -140.538f)
                quadToRelative(0.0f, -73.384f, 47.0f, -130.538f)
                quadToRelative(47.0f, -57.153f, 119.923f, -67.614f)
                quadToRelative(13.539f, -73.154f, 79.808f, -136.808f)
                quadToRelative(66.269f, -63.654f, 143.269f, -63.654f)
                quadToRelative(24.538f, 0.0f, 42.268f, 17.731f)
                quadToRelative(17.73f, 17.73f, 17.73f, 42.268f)
                verticalLineToRelative(266.617f)
                lineToRelative(73.232f, -72.001f)
                lineTo(625.384f, 480.0f)
                lineTo(480.0f, 625.384f)
                lineTo(334.616f, 480.0f)
                lineToRelative(42.153f, -42.153f)
                lineToRelative(73.232f, 72.001f)
                verticalLineToRelative(-266.617f)
                quadToRelative(-75.616f, 8.615f, -122.808f, 69.461f)
                quadTo(280.0f, 373.538f, 280.0f, 440.0f)
                horizontalLineToRelative(-20.0f)
                quadToRelative(-58.0f, 0.0f, -99.0f, 41.0f)
                reflectiveQuadToRelative(-41.0f, 99.0f)
                quadToRelative(0.0f, 58.0f, 41.0f, 99.0f)
                reflectiveQuadToRelative(99.0f, 41.0f)
                horizontalLineToRelative(480.0f)
                quadToRelative(42.0f, 0.0f, 71.0f, -29.0f)
                reflectiveQuadToRelative(29.0f, -71.0f)
                quadToRelative(0.0f, -42.0f, -29.0f, -71.0f)
                reflectiveQuadToRelative(-71.0f, -29.0f)
                horizontalLineToRelative(-60.0f)
                verticalLineToRelative(-80.0f)
                quadToRelative(0.0f, -48.769f, -22.0f, -90.269f)
                quadToRelative(-22.0f, -41.5f, -58.0f, -69.731f)
                verticalLineToRelative(-70.306f)
                quadToRelative(65.153f, 33.077f, 102.576f, 95.23f)
                quadTo(739.999f, 367.078f, 739.999f, 440.0f)
                verticalLineToRelative(20.001f)
                horizontalLineToRelative(12.308f)
                quadToRelative(63.23f, 4.923f, 105.461f, 50.846f)
                quadTo(899.999f, 556.77f, 899.999f, 620.0f)
                quadToRelative(0.0f, 66.922f, -46.538f, 113.461f)
                quadTo(806.922f, 779.999f, 740.0f, 779.999f)
                lineTo(260.0f, 779.999f)
                close()
                moveTo(480.0f, 451.616f)
                close()
            }
        }
            .build()
        return cloudDownload!!
    }

private var cloudDownload: ImageVector? = null
