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

val Question: ImageVector
    get() {
        if (_question != null) {
            return _question!!
        }
        _question = Builder(
            name = "Question", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(438.616f, 630.769f)
                quadToRelative(0.0f, -67.923f, 15.654f, -104.0f)
                quadToRelative(15.654f, -36.076f, 65.347f, -80.0f)
                quadToRelative(38.692f, -34.461f, 58.653f, -62.5f)
                quadToRelative(19.962f, -28.038f, 19.962f, -63.577f)
                quadToRelative(0.0f, -47.154f, -32.116f, -78.385f)
                reflectiveQuadToRelative(-88.424f, -31.231f)
                quadToRelative(-51.385f, 0.0f, -80.0f, 27.538f)
                quadToRelative(-28.616f, 27.538f, -43.462f, 61.461f)
                lineToRelative(-72.998f, -32.076f)
                quadToRelative(23.308f, -57.461f, 72.769f, -95.806f)
                quadToRelative(49.461f, -38.346f, 123.691f, -38.346f)
                quadToRelative(96.923f, 0.0f, 149.192f, 54.654f)
                quadToRelative(52.268f, 54.653f, 52.268f, 129.73f)
                quadToRelative(0.0f, 46.923f, -20.346f, 82.807f)
                quadToRelative(-20.346f, 35.885f, -61.73f, 74.731f)
                quadToRelative(-52.077f, 47.769f, -64.5f, 75.346f)
                quadToRelative(-12.424f, 27.577f, -12.424f, 79.654f)
                horizontalLineToRelative(-81.536f)
                close()
                moveTo(477.692f, 859.999f)
                quadToRelative(-24.538f, 0.0f, -42.268f, -17.731f)
                quadToRelative(-17.73f, -17.73f, -17.73f, -42.268f)
                reflectiveQuadToRelative(17.73f, -42.268f)
                quadToRelative(17.73f, -17.731f, 42.268f, -17.731f)
                reflectiveQuadToRelative(42.268f, 17.731f)
                quadToRelative(17.731f, 17.73f, 17.731f, 42.268f)
                reflectiveQuadToRelative(-17.731f, 42.268f)
                quadToRelative(-17.73f, 17.731f, -42.268f, 17.731f)
                close()
            }
        }
            .build()
        return _question!!
    }

private var _question: ImageVector? = null
