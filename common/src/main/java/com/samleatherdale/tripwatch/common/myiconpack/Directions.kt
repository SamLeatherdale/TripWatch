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

val Directions: ImageVector
    get() {
        if (_directions != null) {
            return _directions!!
        }
        _directions = Builder(
            name = "Directions", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(330.001f, 589.999f)
                horizontalLineToRelative(59.998f)
                verticalLineToRelative(-120.0f)
                horizontalLineToRelative(160.002f)
                verticalLineToRelative(85.768f)
                lineTo(665.768f, 440.0f)
                lineTo(550.001f, 323.848f)
                verticalLineToRelative(86.153f)
                lineTo(366.154f, 410.001f)
                quadToRelative(-15.365f, 0.0f, -25.759f, 10.35f)
                reflectiveQuadTo(330.001f, 446.0f)
                verticalLineToRelative(143.999f)
                close()
                moveTo(480.076f, 854.614f)
                quadToRelative(-13.537f, 0.0f, -26.677f, -5.424f)
                quadToRelative(-13.14f, -5.423f, -24.014f, -16.269f)
                lineTo(127.079f, 530.615f)
                quadToRelative(-10.846f, -10.83f, -16.269f, -23.916f)
                quadToRelative(-5.424f, -13.086f, -5.424f, -26.623f)
                reflectiveQuadToRelative(5.424f, -26.677f)
                quadToRelative(5.423f, -13.14f, 16.269f, -24.014f)
                lineToRelative(302.306f, -302.306f)
                quadToRelative(10.83f, -10.846f, 23.916f, -16.269f)
                quadToRelative(13.086f, -5.424f, 26.623f, -5.424f)
                reflectiveQuadToRelative(26.677f, 5.424f)
                quadToRelative(13.14f, 5.423f, 24.014f, 16.269f)
                lineToRelative(302.306f, 302.306f)
                quadToRelative(10.846f, 10.83f, 16.269f, 23.916f)
                quadToRelative(5.424f, 13.086f, 5.424f, 26.623f)
                reflectiveQuadToRelative(-5.424f, 26.677f)
                quadToRelative(-5.423f, 13.14f, -16.269f, 24.014f)
                lineTo(530.615f, 832.921f)
                quadToRelative(-10.83f, 10.846f, -23.916f, 16.269f)
                quadToRelative(-13.086f, 5.424f, -26.623f, 5.424f)
                close()
                moveTo(320.0f, 640.0f)
                lineToRelative(151.538f, 151.538f)
                quadTo(475.0f, 795.0f, 480.0f, 795.0f)
                reflectiveQuadToRelative(8.462f, -3.462f)
                lineToRelative(303.076f, -303.076f)
                quadTo(795.0f, 485.0f, 795.0f, 480.0f)
                reflectiveQuadToRelative(-3.462f, -8.462f)
                lineTo(488.462f, 168.462f)
                quadTo(485.0f, 165.0f, 480.0f, 165.0f)
                reflectiveQuadToRelative(-8.462f, 3.462f)
                lineTo(168.462f, 471.538f)
                quadTo(165.0f, 475.0f, 165.0f, 480.0f)
                reflectiveQuadToRelative(3.462f, 8.462f)
                lineTo(320.0f, 640.0f)
                close()
                moveTo(480.0f, 480.0f)
                close()
            }
        }
            .build()
        return _directions!!
    }

private var _directions: ImageVector? = null
