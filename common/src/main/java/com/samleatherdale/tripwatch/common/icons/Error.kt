package com.samleatherdale.tripwatch.common.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Error: ImageVector
    get() {
        if (_error != null) {
            return _error!!
        }
        _error = Builder(
            name = "Error", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(355.0f, 840.0f)
                quadToRelative(-12.0f, 0.0f, -23.5f, -5.0f)
                reflectiveQuadTo(312.0f, 822.0f)
                lineTo(138.0f, 648.0f)
                quadToRelative(-8.0f, -8.0f, -13.0f, -19.5f)
                reflectiveQuadToRelative(-5.0f, -23.5f)
                lineTo(120.0f, 355.0f)
                quadToRelative(0.0f, -12.0f, 5.0f, -23.5f)
                reflectiveQuadToRelative(13.0f, -19.5f)
                lineToRelative(174.0f, -174.0f)
                quadToRelative(8.0f, -8.0f, 19.5f, -13.0f)
                reflectiveQuadToRelative(23.5f, -5.0f)
                horizontalLineToRelative(250.0f)
                quadToRelative(12.0f, 0.0f, 23.5f, 5.0f)
                reflectiveQuadToRelative(19.5f, 13.0f)
                lineToRelative(174.0f, 174.0f)
                quadToRelative(8.0f, 8.0f, 13.0f, 19.5f)
                reflectiveQuadToRelative(5.0f, 23.5f)
                verticalLineToRelative(250.0f)
                quadToRelative(0.0f, 12.0f, -5.0f, 23.5f)
                reflectiveQuadTo(822.0f, 648.0f)
                lineTo(648.0f, 822.0f)
                quadToRelative(-8.0f, 8.0f, -19.5f, 13.0f)
                reflectiveQuadToRelative(-23.5f, 5.0f)
                lineTo(355.0f, 840.0f)
                close()
                moveTo(480.0f, 679.0f)
                quadToRelative(14.0f, 0.0f, 24.5f, -10.5f)
                reflectiveQuadTo(515.0f, 644.0f)
                quadToRelative(0.0f, -14.0f, -10.5f, -24.5f)
                reflectiveQuadTo(480.0f, 609.0f)
                quadToRelative(-14.0f, 0.0f, -24.5f, 10.5f)
                reflectiveQuadTo(445.0f, 644.0f)
                quadToRelative(0.0f, 14.0f, 10.5f, 24.5f)
                reflectiveQuadTo(480.0f, 679.0f)
                close()
                moveTo(480.0f, 535.0f)
                quadToRelative(13.0f, 0.0f, 21.5f, -8.5f)
                reflectiveQuadTo(510.0f, 505.0f)
                lineTo(510.0f, 302.0f)
                quadToRelative(0.0f, -13.0f, -8.5f, -21.5f)
                reflectiveQuadTo(480.0f, 272.0f)
                quadToRelative(-13.0f, 0.0f, -21.5f, 8.5f)
                reflectiveQuadTo(450.0f, 302.0f)
                verticalLineToRelative(203.0f)
                quadToRelative(0.0f, 13.0f, 8.5f, 21.5f)
                reflectiveQuadTo(480.0f, 535.0f)
                close()
                moveTo(355.0f, 780.0f)
                horizontalLineToRelative(250.0f)
                lineToRelative(175.0f, -175.0f)
                lineTo(780.0f, 355.0f)
                lineTo(605.0f, 180.0f)
                lineTo(355.0f, 180.0f)
                lineTo(180.0f, 355.0f)
                verticalLineToRelative(250.0f)
                lineToRelative(175.0f, 175.0f)
                close()
                moveTo(480.0f, 480.0f)
                close()
            }
        }
            .build()
        return _error!!
    }

private var _error: ImageVector? = null
