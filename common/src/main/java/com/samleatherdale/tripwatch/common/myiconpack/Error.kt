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
                moveTo(480.0f, 889.0f)
                quadToRelative(-11.0f, 0.0f, -21.963f, -4.435f)
                quadTo(447.073f, 880.13f, 438.0f, 872.0f)
                lineTo(88.0f, 522.0f)
                quadToRelative(-8.13f, -9.073f, -12.565f, -20.037f)
                quadTo(71.0f, 491.0f, 71.0f, 480.0f)
                quadToRelative(0.0f, -11.0f, 4.435f, -22.341f)
                quadTo(79.87f, 446.317f, 88.0f, 438.0f)
                lineToRelative(350.0f, -350.0f)
                quadToRelative(9.073f, -8.87f, 20.037f, -12.935f)
                quadTo(469.0f, 71.0f, 480.0f, 71.0f)
                quadToRelative(11.0f, 0.0f, 22.341f, 4.065f)
                quadTo(513.683f, 79.13f, 522.0f, 88.0f)
                lineToRelative(350.0f, 350.0f)
                quadToRelative(8.87f, 8.317f, 12.935f, 19.659f)
                quadTo(889.0f, 469.0f, 889.0f, 480.0f)
                quadToRelative(0.0f, 11.0f, -4.065f, 21.963f)
                quadTo(880.87f, 512.927f, 872.0f, 522.0f)
                lineTo(522.0f, 872.0f)
                quadToRelative(-8.317f, 8.13f, -19.659f, 12.565f)
                quadTo(491.0f, 889.0f, 480.0f, 889.0f)
                close()
                moveTo(480.0f, 829.0f)
                lineTo(829.0f, 480.0f)
                lineTo(480.0f, 131.0f)
                lineTo(131.0f, 480.0f)
                lineTo(480.0f, 829.0f)
                close()
                moveTo(450.0f, 520.0f)
                horizontalLineToRelative(60.0f)
                verticalLineToRelative(-240.0f)
                horizontalLineToRelative(-60.0f)
                verticalLineToRelative(240.0f)
                close()
                moveTo(480.0f, 630.0f)
                quadToRelative(12.0f, 0.0f, 21.0f, -9.0f)
                reflectiveQuadToRelative(9.0f, -21.0f)
                quadToRelative(0.0f, -12.0f, -9.0f, -21.0f)
                reflectiveQuadToRelative(-21.0f, -9.0f)
                quadToRelative(-12.0f, 0.0f, -21.0f, 9.0f)
                reflectiveQuadToRelative(-9.0f, 21.0f)
                quadToRelative(0.0f, 12.0f, 9.0f, 21.0f)
                reflectiveQuadToRelative(21.0f, 9.0f)
                close()
                moveTo(480.0f, 480.0f)
                close()
            }
        }
            .build()
        return _error!!
    }

private var _error: ImageVector? = null
