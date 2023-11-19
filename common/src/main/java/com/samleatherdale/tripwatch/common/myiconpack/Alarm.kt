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

val Alarm: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Alarm", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(23.95f, 43.9f)
                quadToRelative(-3.7f, 0.0f, -6.975f, -1.4f)
                quadToRelative(-3.275f, -1.4f, -5.7f, -3.825f)
                quadToRelative(-2.425f, -2.425f, -3.85f, -5.7f)
                quadTo(6.0f, 29.7f, 6.0f, 25.95f)
                quadToRelative(0.0f, -3.7f, 1.425f, -6.975f)
                quadToRelative(1.425f, -3.275f, 3.85f, -5.725f)
                quadToRelative(2.425f, -2.45f, 5.7f, -3.85f)
                quadTo(20.25f, 8.0f, 23.95f, 8.0f)
                quadToRelative(3.7f, 0.0f, 6.975f, 1.4f)
                quadToRelative(3.275f, 1.4f, 5.725f, 3.85f)
                quadToRelative(2.45f, 2.45f, 3.85f, 5.725f)
                quadToRelative(1.4f, 3.275f, 1.4f, 6.975f)
                quadToRelative(0.0f, 3.75f, -1.4f, 7.025f)
                quadToRelative(-1.4f, 3.275f, -3.85f, 5.7f)
                quadTo(34.2f, 41.1f, 30.925f, 42.5f)
                quadToRelative(-3.275f, 1.4f, -6.975f, 1.4f)
                close()
                moveTo(23.95f, 26.05f)
                close()
                moveTo(30.0f, 34.1f)
                lineToRelative(2.1f, -2.1f)
                lineToRelative(-6.5f, -6.5f)
                lineTo(25.6f, 16.0f)
                horizontalLineToRelative(-3.0f)
                verticalLineToRelative(10.7f)
                close()
                moveTo(10.7f, 4.65f)
                lineToRelative(2.1f, 2.1f)
                lineToRelative(-8.2f, 7.9f)
                lineToRelative(-2.1f, -2.1f)
                close()
                moveTo(37.2f, 4.65f)
                lineTo(45.4f, 12.55f)
                lineTo(43.3f, 14.65f)
                lineTo(35.1f, 6.75f)
                close()
                moveTo(23.95f, 40.9f)
                quadToRelative(6.25f, 0.0f, 10.6f, -4.35f)
                reflectiveQuadToRelative(4.35f, -10.6f)
                quadToRelative(0.0f, -6.25f, -4.35f, -10.6f)
                reflectiveQuadTo(23.95f, 11.0f)
                quadToRelative(-6.25f, 0.0f, -10.6f, 4.35f)
                reflectiveQuadTo(9.0f, 25.95f)
                quadToRelative(0.0f, 6.25f, 4.35f, 10.6f)
                reflectiveQuadToRelative(10.6f, 4.35f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
