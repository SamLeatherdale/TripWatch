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

public val MyIconPack.ApkInstall: ImageVector
    get() {
        if (_apkInstall != null) {
            return _apkInstall!!
        }
        _apkInstall = Builder(
            name = "ApkInstall", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(172.309f, 859.999f)
                quadToRelative(-30.308f, 0.0f, -51.308f, -21.0f)
                reflectiveQuadToRelative(-21.0f, -51.308f)
                verticalLineToRelative(-615.382f)
                quadToRelative(0.0f, -30.308f, 21.0f, -51.308f)
                reflectiveQuadToRelative(51.308f, -21.0f)
                horizontalLineToRelative(317.692f)
                lineToRelative(209.998f, 209.998f)
                verticalLineToRelative(185.771f)
                lineTo(640.0f, 495.77f)
                verticalLineToRelative(-155.771f)
                lineTo(460.001f, 339.999f)
                lineTo(460.001f, 160.0f)
                lineTo(172.309f, 160.0f)
                quadToRelative(-4.616f, 0.0f, -8.463f, 3.846f)
                quadToRelative(-3.846f, 3.847f, -3.846f, 8.463f)
                verticalLineToRelative(615.382f)
                quadToRelative(0.0f, 4.616f, 3.846f, 8.463f)
                quadToRelative(3.847f, 3.846f, 8.463f, 3.846f)
                horizontalLineToRelative(408.459f)
                verticalLineToRelative(59.999f)
                lineTo(172.309f, 859.999f)
                close()
                moveTo(160.0f, 800.0f)
                verticalLineToRelative(-640.0f)
                lineTo(160.0f, 800.0f)
                close()
                moveTo(219.232f, 744.614f)
                quadToRelative(3.616f, -44.384f, 27.115f, -81.345f)
                quadToRelative(23.5f, -36.962f, 61.654f, -58.654f)
                lineToRelative(-34.538f, -61.461f)
                quadToRelative(0.0f, -0.615f, 3.615f, -13.846f)
                quadToRelative(4.231f, -2.0f, 8.346f, -1.615f)
                reflectiveQuadToRelative(6.115f, 4.615f)
                lineToRelative(35.154f, 63.077f)
                quadToRelative(18.077f, -7.231f, 36.153f, -11.154f)
                quadToRelative(18.077f, -3.923f, 37.154f, -3.923f)
                reflectiveQuadToRelative(37.346f, 3.923f)
                quadToRelative(18.269f, 3.923f, 35.961f, 11.154f)
                lineToRelative(35.154f, -63.077f)
                quadToRelative(0.384f, -0.384f, 13.461f, -3.615f)
                quadToRelative(4.231f, 2.0f, 5.423f, 6.423f)
                quadToRelative(1.192f, 4.423f, -0.808f, 8.038f)
                lineToRelative(-34.153f, 61.461f)
                quadToRelative(38.153f, 21.692f, 61.461f, 58.654f)
                quadToRelative(23.307f, 36.961f, 26.923f, 81.345f)
                lineTo(219.232f, 744.614f)
                close()
                moveTo(318.847f, 690.384f)
                quadToRelative(7.231f, 0.0f, 12.461f, -5.423f)
                quadToRelative(5.231f, -5.423f, 5.231f, -12.654f)
                reflectiveQuadToRelative(-5.231f, -12.654f)
                quadToRelative(-5.23f, -5.423f, -12.461f, -5.423f)
                reflectiveQuadToRelative(-12.654f, 5.423f)
                quadToRelative(-5.423f, 5.423f, -5.423f, 12.654f)
                reflectiveQuadToRelative(5.423f, 12.654f)
                quadToRelative(5.423f, 5.423f, 12.654f, 5.423f)
                close()
                moveTo(481.538f, 690.384f)
                quadToRelative(7.231f, 0.0f, 12.654f, -5.423f)
                reflectiveQuadToRelative(5.423f, -12.654f)
                quadToRelative(0.0f, -7.231f, -5.423f, -12.654f)
                reflectiveQuadToRelative(-12.654f, -5.423f)
                quadToRelative(-7.231f, 0.0f, -12.654f, 5.423f)
                reflectiveQuadToRelative(-5.423f, 12.654f)
                quadToRelative(0.0f, 7.231f, 5.423f, 12.654f)
                reflectiveQuadToRelative(12.654f, 5.423f)
                close()
                moveTo(770.767f, 859.999f)
                lineTo(624.999f, 713.846f)
                lineToRelative(41.768f, -42.768f)
                lineToRelative(74.001f, 73.385f)
                verticalLineToRelative(-180.232f)
                horizontalLineToRelative(59.998f)
                verticalLineToRelative(180.232f)
                lineToRelative(74.001f, -73.001f)
                lineToRelative(41.768f, 42.384f)
                lineToRelative(-145.768f, 146.153f)
                close()
            }
        }
            .build()
        return _apkInstall!!
    }

private var _apkInstall: ImageVector? = null
