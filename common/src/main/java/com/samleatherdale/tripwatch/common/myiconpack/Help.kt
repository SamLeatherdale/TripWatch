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

val Help: ImageVector
    get() {
        if (_help != null) {
            return _help!!
        }
        _help = Builder(
            name = "Help", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(479.56f, 704.614f)
                quadToRelative(17.132f, 0.0f, 28.94f, -11.829f)
                quadToRelative(11.807f, -11.829f, 11.807f, -28.961f)
                quadToRelative(0.0f, -17.132f, -11.829f, -28.939f)
                quadToRelative(-11.829f, -11.808f, -28.961f, -11.808f)
                quadToRelative(-17.132f, 0.0f, -28.939f, 11.829f)
                quadToRelative(-11.808f, 11.829f, -11.808f, 28.961f)
                quadToRelative(0.0f, 17.132f, 11.829f, 28.94f)
                quadToRelative(11.829f, 11.807f, 28.961f, 11.807f)
                close()
                moveTo(451.231f, 561.384f)
                horizontalLineToRelative(56.307f)
                quadToRelative(0.769f, -29.538f, 8.654f, -47.192f)
                quadToRelative(7.884f, -17.653f, 38.269f, -46.807f)
                quadToRelative(26.384f, -26.385f, 40.423f, -48.731f)
                quadToRelative(14.038f, -22.346f, 14.038f, -52.779f)
                quadToRelative(0.0f, -51.643f, -37.114f, -80.682f)
                quadToRelative(-37.115f, -29.038f, -87.808f, -29.038f)
                quadToRelative(-50.076f, 0.0f, -82.884f, 26.731f)
                quadToRelative(-32.807f, 26.73f, -46.807f, 62.96f)
                lineToRelative(51.383f, 20.615f)
                quadToRelative(7.308f, -19.923f, 25.0f, -38.807f)
                quadToRelative(17.693f, -18.885f, 52.539f, -18.885f)
                quadToRelative(35.462f, 0.0f, 52.423f, 19.424f)
                quadToRelative(16.962f, 19.423f, 16.962f, 42.731f)
                quadToRelative(0.0f, 20.384f, -11.616f, 37.307f)
                quadToRelative(-11.615f, 16.923f, -29.615f, 32.693f)
                quadToRelative(-39.384f, 35.538f, -49.769f, 56.692f)
                quadToRelative(-10.385f, 21.154f, -10.385f, 63.768f)
                close()
                moveTo(480.067f, 859.999f)
                quadToRelative(-78.836f, 0.0f, -148.204f, -29.92f)
                quadToRelative(-69.369f, -29.92f, -120.682f, -81.21f)
                quadToRelative(-51.314f, -51.291f, -81.247f, -120.629f)
                quadToRelative(-29.933f, -69.337f, -29.933f, -148.173f)
                reflectiveQuadToRelative(29.92f, -148.204f)
                quadToRelative(29.92f, -69.369f, 81.21f, -120.682f)
                quadToRelative(51.291f, -51.314f, 120.629f, -81.247f)
                quadToRelative(69.337f, -29.933f, 148.173f, -29.933f)
                reflectiveQuadToRelative(148.204f, 29.92f)
                quadToRelative(69.369f, 29.92f, 120.682f, 81.21f)
                quadToRelative(51.314f, 51.291f, 81.247f, 120.629f)
                quadToRelative(29.933f, 69.337f, 29.933f, 148.173f)
                reflectiveQuadToRelative(-29.92f, 148.204f)
                quadToRelative(-29.92f, 69.369f, -81.21f, 120.682f)
                quadToRelative(-51.291f, 51.314f, -120.629f, 81.247f)
                quadToRelative(-69.337f, 29.933f, -148.173f, 29.933f)
                close()
                moveTo(480.0f, 800.0f)
                quadToRelative(134.0f, 0.0f, 227.0f, -93.0f)
                reflectiveQuadToRelative(93.0f, -227.0f)
                quadToRelative(0.0f, -134.0f, -93.0f, -227.0f)
                reflectiveQuadToRelative(-227.0f, -93.0f)
                quadToRelative(-134.0f, 0.0f, -227.0f, 93.0f)
                reflectiveQuadToRelative(-93.0f, 227.0f)
                quadToRelative(0.0f, 134.0f, 93.0f, 227.0f)
                reflectiveQuadToRelative(227.0f, 93.0f)
                close()
                moveTo(480.0f, 480.0f)
                close()
            }
        }
            .build()
        return _help!!
    }

private var _help: ImageVector? = null
