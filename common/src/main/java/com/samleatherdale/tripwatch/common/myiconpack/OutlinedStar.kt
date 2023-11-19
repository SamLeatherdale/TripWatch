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

val OutlinedStar: ImageVector
    get() {
        if (_star != null) {
            return _star!!
        }
        _star = Builder(
            name = "Star", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(323.0f, 755.0f)
                lineToRelative(157.0f, -94.0f)
                lineToRelative(157.0f, 95.0f)
                lineToRelative(-42.0f, -178.0f)
                lineToRelative(138.0f, -120.0f)
                lineToRelative(-182.0f, -16.0f)
                lineToRelative(-71.0f, -168.0f)
                lineToRelative(-71.0f, 167.0f)
                lineToRelative(-182.0f, 16.0f)
                lineToRelative(138.0f, 120.0f)
                lineToRelative(-42.0f, 178.0f)
                close()
                moveTo(233.0f, 880.0f)
                lineToRelative(65.0f, -281.0f)
                lineTo(80.0f, 410.0f)
                lineToRelative(288.0f, -25.0f)
                lineToRelative(112.0f, -265.0f)
                lineToRelative(112.0f, 265.0f)
                lineToRelative(288.0f, 25.0f)
                lineToRelative(-218.0f, 189.0f)
                lineToRelative(65.0f, 281.0f)
                lineToRelative(-247.0f, -149.0f)
                lineTo(233.0f, 880.0f)
                close()
                moveTo(480.0f, 525.0f)
                close()
            }
        }
            .build()
        return _star!!
    }

private var _star: ImageVector? = null
