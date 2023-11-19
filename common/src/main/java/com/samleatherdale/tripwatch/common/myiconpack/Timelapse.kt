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

val Timelapse: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Timelapse", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(24.0f, 38.0f)
                quadToRelative(5.85f, 0.0f, 9.925f, -4.075f)
                quadTo(38.0f, 29.85f, 38.0f, 24.0f)
                quadToRelative(0.0f, -5.85f, -4.075f, -9.925f)
                quadTo(29.85f, 10.0f, 24.0f, 10.0f)
                verticalLineToRelative(14.0f)
                lineToRelative(-9.55f, 10.0f)
                quadToRelative(1.85f, 1.95f, 4.35f, 2.975f)
                quadTo(21.3f, 38.0f, 24.0f, 38.0f)
                close()
                moveTo(24.0f, 44.0f)
                quadToRelative(-4.1f, 0.0f, -7.75f, -1.575f)
                quadToRelative(-3.65f, -1.575f, -6.375f, -4.3f)
                quadToRelative(-2.725f, -2.725f, -4.3f, -6.375f)
                quadTo(4.0f, 28.1f, 4.0f, 24.0f)
                quadToRelative(0.0f, -4.15f, 1.575f, -7.8f)
                quadToRelative(1.575f, -3.65f, 4.3f, -6.35f)
                quadToRelative(2.725f, -2.7f, 6.375f, -4.275f)
                quadTo(19.9f, 4.0f, 24.0f, 4.0f)
                quadToRelative(4.15f, 0.0f, 7.8f, 1.575f)
                quadToRelative(3.65f, 1.575f, 6.35f, 4.275f)
                quadToRelative(2.7f, 2.7f, 4.275f, 6.35f)
                quadTo(44.0f, 19.85f, 44.0f, 24.0f)
                quadToRelative(0.0f, 4.1f, -1.575f, 7.75f)
                quadToRelative(-1.575f, 3.65f, -4.275f, 6.375f)
                reflectiveQuadToRelative(-6.35f, 4.3f)
                quadTo(28.15f, 44.0f, 24.0f, 44.0f)
                close()
                moveTo(24.0f, 41.0f)
                quadToRelative(7.1f, 0.0f, 12.05f, -4.975f)
                quadTo(41.0f, 31.05f, 41.0f, 24.0f)
                quadToRelative(0.0f, -7.1f, -4.95f, -12.05f)
                quadTo(31.1f, 7.0f, 24.0f, 7.0f)
                quadToRelative(-7.05f, 0.0f, -12.025f, 4.95f)
                quadTo(7.0f, 16.9f, 7.0f, 24.0f)
                quadToRelative(0.0f, 7.05f, 4.975f, 12.025f)
                quadTo(16.95f, 41.0f, 24.0f, 41.0f)
                close()
                moveTo(24.0f, 24.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
