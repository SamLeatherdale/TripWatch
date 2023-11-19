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

public val MyIconPack.Browser: ImageVector
    get() {
        if (_browser != null) {
            return _browser!!
        }
        _browser = Builder(
            name = "Browser", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(480.0f, 859.999f)
                quadToRelative(-78.769f, 0.0f, -148.115f, -29.962f)
                quadToRelative(-69.346f, -29.961f, -120.653f, -81.269f)
                quadToRelative(-51.308f, -51.307f, -81.269f, -120.653f)
                quadTo(100.001f, 558.769f, 100.001f, 480.0f)
                reflectiveQuadToRelative(29.962f, -148.115f)
                quadToRelative(29.961f, -69.346f, 81.269f, -120.653f)
                quadToRelative(51.307f, -51.308f, 120.653f, -81.269f)
                quadTo(401.231f, 100.001f, 480.0f, 100.001f)
                quadToRelative(142.923f, 0.0f, 248.384f, 91.885f)
                quadToRelative(105.461f, 91.885f, 126.307f, 228.731f)
                horizontalLineToRelative(-61.229f)
                quadToRelative(-14.769f, -79.924f, -65.615f, -143.193f)
                quadTo(677.0f, 214.154f, 600.0f, 183.231f)
                lineTo(600.0f, 200.0f)
                quadToRelative(0.0f, 33.0f, -23.5f, 56.5f)
                reflectiveQuadTo(520.0f, 280.0f)
                horizontalLineToRelative(-80.0f)
                verticalLineToRelative(80.0f)
                quadToRelative(0.0f, 17.0f, -11.5f, 28.5f)
                reflectiveQuadTo(400.0f, 400.0f)
                horizontalLineToRelative(-80.0f)
                verticalLineToRelative(80.0f)
                horizontalLineToRelative(76.923f)
                verticalLineToRelative(120.0f)
                lineTo(360.0f, 600.0f)
                lineTo(168.0f, 408.0f)
                quadToRelative(-3.0f, 18.0f, -5.5f, 36.0f)
                reflectiveQuadToRelative(-2.5f, 36.0f)
                quadToRelative(0.0f, 131.0f, 92.0f, 225.0f)
                reflectiveQuadToRelative(228.0f, 95.0f)
                verticalLineToRelative(59.999f)
                close()
                moveTo(842.461f, 844.614f)
                lineTo(709.461f, 712.383f)
                quadToRelative(-19.461f, 12.385f, -41.923f, 20.0f)
                quadToRelative(-22.461f, 7.616f, -47.538f, 7.616f)
                quadToRelative(-66.922f, 0.0f, -113.461f, -46.538f)
                quadTo(460.001f, 646.922f, 460.001f, 580.0f)
                reflectiveQuadToRelative(46.538f, -113.461f)
                quadTo(553.078f, 420.001f, 620.0f, 420.001f)
                reflectiveQuadToRelative(113.461f, 46.538f)
                quadTo(779.999f, 513.078f, 779.999f, 580.0f)
                quadToRelative(0.0f, 25.461f, -7.808f, 48.115f)
                quadToRelative(-7.808f, 22.654f, -20.577f, 42.115f)
                lineToRelative(133.0f, 132.231f)
                lineToRelative(-42.153f, 42.153f)
                close()
                moveTo(620.0f, 680.0f)
                quadToRelative(42.0f, 0.0f, 71.0f, -29.0f)
                reflectiveQuadToRelative(29.0f, -71.0f)
                quadToRelative(0.0f, -42.0f, -29.0f, -71.0f)
                reflectiveQuadToRelative(-71.0f, -29.0f)
                quadToRelative(-42.0f, 0.0f, -71.0f, 29.0f)
                reflectiveQuadToRelative(-29.0f, 71.0f)
                quadToRelative(0.0f, 42.0f, 29.0f, 71.0f)
                reflectiveQuadToRelative(71.0f, 29.0f)
                close()
            }
        }
            .build()
        return _browser!!
    }

private var _browser: ImageVector? = null
