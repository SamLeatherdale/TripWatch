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

val Visibility: ImageVector
    get() {
        if (_visibility != null) {
            return _visibility!!
        }
        _visibility = Builder(
            name = "Visibility", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(480.118f, 630.0f)
                quadTo(551.0f, 630.0f, 600.5f, 580.382f)
                quadToRelative(49.5f, -49.617f, 49.5f, -120.5f)
                quadTo(650.0f, 389.0f, 600.382f, 339.5f)
                quadToRelative(-49.617f, -49.5f, -120.5f, -49.5f)
                quadTo(409.0f, 290.0f, 359.5f, 339.618f)
                quadToRelative(-49.5f, 49.617f, -49.5f, 120.5f)
                quadTo(310.0f, 531.0f, 359.618f, 580.5f)
                quadToRelative(49.617f, 49.5f, 120.5f, 49.5f)
                close()
                moveTo(479.765f, 572.0f)
                quadTo(433.0f, 572.0f, 400.5f, 539.265f)
                quadToRelative(-32.5f, -32.736f, -32.5f, -79.5f)
                quadTo(368.0f, 413.0f, 400.735f, 380.5f)
                quadToRelative(32.736f, -32.5f, 79.5f, -32.5f)
                quadTo(527.0f, 348.0f, 559.5f, 380.735f)
                quadToRelative(32.5f, 32.736f, 32.5f, 79.5f)
                quadTo(592.0f, 507.0f, 559.265f, 539.5f)
                quadToRelative(-32.736f, 32.5f, -79.5f, 32.5f)
                close()
                moveTo(480.0f, 760.0f)
                quadToRelative(-146.0f, 0.0f, -264.0f, -83.0f)
                reflectiveQuadTo(40.0f, 460.0f)
                quadToRelative(58.0f, -134.0f, 176.0f, -217.0f)
                reflectiveQuadToRelative(264.0f, -83.0f)
                quadToRelative(146.0f, 0.0f, 264.0f, 83.0f)
                reflectiveQuadToRelative(176.0f, 217.0f)
                quadToRelative(-58.0f, 134.0f, -176.0f, 217.0f)
                reflectiveQuadToRelative(-264.0f, 83.0f)
                close()
                moveTo(480.0f, 460.0f)
                close()
                moveTo(479.831f, 700.0f)
                quadTo(601.0f, 700.0f, 702.5f, 634.5f)
                quadTo(804.0f, 569.0f, 857.0f, 460.0f)
                quadToRelative(-53.0f, -109.0f, -154.331f, -174.5f)
                quadToRelative(-101.332f, -65.5f, -222.5f, -65.5f)
                quadTo(359.0f, 220.0f, 257.5f, 285.5f)
                quadTo(156.0f, 351.0f, 102.0f, 460.0f)
                quadToRelative(54.0f, 109.0f, 155.331f, 174.5f)
                quadToRelative(101.332f, 65.5f, 222.5f, 65.5f)
                close()
            }
        }
            .build()
        return _visibility!!
    }

private var _visibility: ImageVector? = null
