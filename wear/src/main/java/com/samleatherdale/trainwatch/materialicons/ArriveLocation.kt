package com.samleatherdale.trainwatch.materialicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val ArriveLocation: ImageVector
    get() {
        if (_arrivelocation != null) {
            return _arrivelocation!!
        }
        _arrivelocation = Builder(
            name = "ArriveLocation", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(21.9f, 25.95f)
                lineToRelative(9.6f, -9.6f)
                lineToRelative(-2.15f, -2.15f)
                lineToRelative(-7.45f, 7.45f)
                lineToRelative(-3.25f, -3.25f)
                lineToRelative(-2.15f, 2.15f)
                close()
                moveTo(24.0f, 40.05f)
                quadToRelative(6.65f, -6.05f, 9.825f, -10.975f)
                quadTo(37.0f, 24.15f, 37.0f, 20.4f)
                quadToRelative(0.0f, -5.9f, -3.775f, -9.65f)
                reflectiveQuadTo(24.0f, 7.0f)
                quadToRelative(-5.45f, 0.0f, -9.225f, 3.75f)
                quadTo(11.0f, 14.5f, 11.0f, 20.4f)
                quadToRelative(0.0f, 3.75f, 3.25f, 8.675f)
                quadTo(17.5f, 34.0f, 24.0f, 40.05f)
                close()
                moveTo(24.0f, 44.0f)
                quadToRelative(-8.05f, -6.85f, -12.025f, -12.725f)
                quadTo(8.0f, 25.4f, 8.0f, 20.4f)
                quadToRelative(0.0f, -7.5f, 4.825f, -11.95f)
                quadTo(17.65f, 4.0f, 24.0f, 4.0f)
                quadToRelative(6.35f, 0.0f, 11.175f, 4.45f)
                quadTo(40.0f, 12.9f, 40.0f, 20.4f)
                quadToRelative(0.0f, 5.0f, -3.975f, 10.875f)
                reflectiveQuadTo(24.0f, 44.0f)
                close()
                moveTo(24.0f, 20.4f)
                close()
            }
        }
            .build()
        return _arrivelocation!!
    }

private var _arrivelocation: ImageVector? = null
