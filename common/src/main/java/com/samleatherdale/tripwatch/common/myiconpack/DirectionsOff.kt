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

val DirectionsOff: ImageVector
    get() {
        if (_directionsOff != null) {
            return _directionsOff!!
        }
        _directionsOff = Builder(
            name = "DirectionsOff", defaultWidth = 24.0.dp, defaultHeight =
            24.0.dp, viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(831.693f, 916.614f)
                lineTo(639.615f, 723.921f)
                lineToRelative(-109.0f, 109.0f)
                quadToRelative(-10.83f, 10.846f, -23.916f, 16.269f)
                quadToRelative(-13.086f, 5.424f, -26.623f, 5.424f)
                reflectiveQuadToRelative(-26.677f, -5.424f)
                quadToRelative(-13.14f, -5.423f, -24.014f, -16.269f)
                lineTo(127.079f, 530.615f)
                quadToRelative(-10.846f, -10.83f, -16.269f, -23.916f)
                quadToRelative(-5.424f, -13.086f, -5.424f, -26.623f)
                reflectiveQuadToRelative(5.424f, -26.677f)
                quadToRelative(5.423f, -13.14f, 16.269f, -24.014f)
                lineToRelative(109.0f, -109.0f)
                lineTo(51.233f, 136.154f)
                lineTo(94.0f, 93.385f)
                lineTo(874.46f, 873.846f)
                lineToRelative(-42.768f, 42.768f)
                close()
                moveTo(597.847f, 682.153f)
                lineToRelative(-320.0f, -320.0f)
                lineToRelative(-109.385f, 109.385f)
                quadTo(165.0f, 475.0f, 165.0f, 480.0f)
                reflectiveQuadToRelative(3.462f, 8.462f)
                lineToRelative(303.076f, 303.076f)
                quadTo(475.0f, 795.0f, 480.0f, 795.0f)
                reflectiveQuadToRelative(8.462f, -3.462f)
                lineToRelative(109.385f, -109.385f)
                close()
                moveTo(738.999f, 624.537f)
                lineTo(697.231f, 582.769f)
                lineTo(791.538f, 488.462f)
                quadTo(795.0f, 485.0f, 795.0f, 480.0f)
                reflectiveQuadToRelative(-3.462f, -8.462f)
                lineTo(488.462f, 168.462f)
                quadTo(485.0f, 165.0f, 480.0f, 165.0f)
                reflectiveQuadToRelative(-8.462f, 3.462f)
                lineToRelative(-94.307f, 94.307f)
                lineToRelative(-41.768f, -41.768f)
                lineToRelative(93.922f, -93.922f)
                quadToRelative(10.83f, -10.846f, 23.916f, -16.269f)
                quadToRelative(13.086f, -5.424f, 26.623f, -5.424f)
                reflectiveQuadToRelative(26.677f, 5.424f)
                quadToRelative(13.14f, 5.423f, 24.014f, 16.269f)
                lineToRelative(302.306f, 302.306f)
                quadToRelative(10.846f, 10.83f, 16.269f, 23.916f)
                quadToRelative(5.424f, 13.086f, 5.424f, 26.623f)
                reflectiveQuadToRelative(-5.424f, 26.677f)
                quadToRelative(-5.423f, 13.14f, -16.269f, 24.014f)
                lineToRelative(-93.922f, 93.922f)
                close()
                moveTo(537.231f, 422.769f)
                close()
                moveTo(437.847f, 522.153f)
                close()
                moveTo(330.001f, 589.999f)
                verticalLineToRelative(-144.006f)
                quadToRelative(0.0f, -15.3f, 10.394f, -25.646f)
                reflectiveQuadToRelative(25.759f, -10.346f)
                horizontalLineToRelative(44.462f)
                lineToRelative(59.999f, 59.998f)
                horizontalLineToRelative(-80.616f)
                verticalLineToRelative(120.0f)
                horizontalLineToRelative(-59.998f)
                close()
                moveTo(609.922f, 495.461f)
                lineTo(665.768f, 440.0f)
                lineTo(550.001f, 323.848f)
                verticalLineToRelative(86.153f)
                horizontalLineToRelative(-25.539f)
                lineToRelative(85.46f, 85.46f)
                close()
            }
        }
            .build()
        return _directionsOff!!
    }

private var _directionsOff: ImageVector? = null
