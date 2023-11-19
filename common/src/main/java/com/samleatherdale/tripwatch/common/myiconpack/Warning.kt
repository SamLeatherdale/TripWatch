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

val Warning: ImageVector
    get() {
        if (_warning != null) {
            return _warning!!
        }
        _warning = Builder(
            name = "Warning", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(40.0f, 840.0f)
                lineToRelative(440.0f, -760.0f)
                lineToRelative(440.0f, 760.0f)
                lineTo(40.0f, 840.0f)
                close()
                moveTo(144.0f, 780.0f)
                horizontalLineToRelative(672.0f)
                lineTo(480.0f, 200.0f)
                lineTo(144.0f, 780.0f)
                close()
                moveTo(484.175f, 723.0f)
                quadToRelative(12.825f, 0.0f, 21.325f, -8.675f)
                quadToRelative(8.5f, -8.676f, 8.5f, -21.5f)
                quadToRelative(0.0f, -12.825f, -8.675f, -21.325f)
                quadToRelative(-8.676f, -8.5f, -21.5f, -8.5f)
                quadToRelative(-12.825f, 0.0f, -21.325f, 8.675f)
                quadToRelative(-8.5f, 8.676f, -8.5f, 21.5f)
                quadToRelative(0.0f, 12.825f, 8.675f, 21.325f)
                quadToRelative(8.676f, 8.5f, 21.5f, 8.5f)
                close()
                moveTo(454.0f, 612.0f)
                horizontalLineToRelative(60.0f)
                verticalLineToRelative(-224.0f)
                horizontalLineToRelative(-60.0f)
                verticalLineToRelative(224.0f)
                close()
                moveTo(480.0f, 490.0f)
                close()
            }
        }
            .build()
        return _warning!!
    }

private var _warning: ImageVector? = null
