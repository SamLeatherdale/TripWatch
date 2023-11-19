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

val Route: ImageVector
    get() {
        if (_route != null) {
            return _route!!
        }
        _route = Builder(
            name = "Route", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(355.0f, 840.0f)
                quadToRelative(-65.0f, 0.0f, -110.0f, -45.531f)
                reflectiveQuadTo(200.0f, 685.0f)
                lineTo(200.0f, 336.0f)
                quadToRelative(-35.0f, -13.0f, -57.5f, -41.263f)
                quadToRelative(-22.5f, -28.264f, -22.5f, -64.404f)
                quadTo(120.0f, 184.0f, 152.5f, 152.0f)
                reflectiveQuadToRelative(78.0f, -32.0f)
                quadToRelative(45.5f, 0.0f, 77.5f, 32.138f)
                quadToRelative(32.0f, 32.139f, 32.0f, 78.051f)
                quadTo(340.0f, 266.0f, 317.5f, 294.5f)
                quadTo(295.0f, 323.0f, 260.0f, 336.0f)
                verticalLineToRelative(349.0f)
                quadToRelative(0.0f, 39.188f, 27.5f, 67.094f)
                quadTo(315.0f, 780.0f, 355.5f, 780.0f)
                reflectiveQuadToRelative(67.5f, -27.906f)
                quadToRelative(27.0f, -27.906f, 27.0f, -67.094f)
                lineTo(450.0f, 275.0f)
                quadToRelative(0.0f, -65.0f, 45.0f, -110.0f)
                reflectiveQuadToRelative(110.0f, -45.0f)
                quadToRelative(65.0f, 0.0f, 110.0f, 45.0f)
                reflectiveQuadToRelative(45.0f, 110.0f)
                verticalLineToRelative(349.0f)
                quadToRelative(35.0f, 13.0f, 57.5f, 41.365f)
                quadTo(840.0f, 693.73f, 840.0f, 730.0f)
                quadToRelative(0.0f, 45.0f, -32.083f, 77.5f)
                quadTo(775.833f, 840.0f, 730.0f, 840.0f)
                quadToRelative(-45.0f, 0.0f, -77.5f, -32.5f)
                reflectiveQuadTo(620.0f, 730.0f)
                quadToRelative(0.0f, -36.297f, 22.5f, -65.148f)
                quadTo(665.0f, 636.0f, 700.0f, 624.0f)
                lineTo(700.0f, 275.0f)
                quadToRelative(0.0f, -40.0f, -27.5f, -67.5f)
                reflectiveQuadTo(605.0f, 180.0f)
                quadToRelative(-40.0f, 0.0f, -67.5f, 27.5f)
                reflectiveQuadTo(510.0f, 275.0f)
                verticalLineToRelative(410.0f)
                quadToRelative(0.0f, 63.938f, -45.0f, 109.469f)
                quadTo(420.0f, 840.0f, 355.0f, 840.0f)
                close()
                moveTo(230.5f, 280.0f)
                quadToRelative(20.5f, 0.0f, 35.0f, -15.0f)
                reflectiveQuadToRelative(14.5f, -35.5f)
                quadToRelative(0.0f, -20.5f, -14.375f, -35.0f)
                reflectiveQuadTo(230.0f, 180.0f)
                quadToRelative(-20.0f, 0.0f, -35.0f, 14.375f)
                reflectiveQuadTo(180.0f, 230.0f)
                quadToRelative(0.0f, 20.0f, 15.0f, 35.0f)
                reflectiveQuadToRelative(35.5f, 15.0f)
                close()
                moveTo(730.5f, 780.0f)
                quadToRelative(20.5f, 0.0f, 35.0f, -15.0f)
                reflectiveQuadToRelative(14.5f, -35.5f)
                quadToRelative(0.0f, -20.5f, -14.375f, -35.0f)
                reflectiveQuadTo(730.0f, 680.0f)
                quadToRelative(-20.0f, 0.0f, -35.0f, 14.375f)
                reflectiveQuadTo(680.0f, 730.0f)
                quadToRelative(0.0f, 20.0f, 15.0f, 35.0f)
                reflectiveQuadToRelative(35.5f, 15.0f)
                close()
                moveTo(230.0f, 230.0f)
                close()
                moveTo(730.0f, 730.0f)
                close()
            }
        }
            .build()
        return _route!!
    }

private var _route: ImageVector? = null
