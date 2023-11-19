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

val AlarmOff: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "AlarmOff", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(39.15f, 35.0f)
                lineToRelative(-2.25f, -2.25f)
                quadToRelative(0.85f, -1.55f, 1.25f, -3.275f)
                quadToRelative(0.4f, -1.725f, 0.4f, -3.525f)
                quadToRelative(0.1f, -6.4f, -4.45f, -10.65f)
                reflectiveQuadToRelative(-10.8f, -4.25f)
                quadToRelative(-1.7f, 0.0f, -3.375f, 0.4f)
                reflectiveQuadToRelative(-3.125f, 1.2f)
                lineToRelative(-2.2f, -2.2f)
                quadToRelative(2.05f, -1.25f, 4.2f, -1.825f)
                quadToRelative(2.15f, -0.575f, 4.5f, -0.575f)
                quadToRelative(3.75f, 0.0f, 7.075f, 1.375f)
                reflectiveQuadTo(36.2f, 13.2f)
                quadToRelative(2.5f, 2.4f, 3.95f, 5.675f)
                quadToRelative(1.45f, 3.275f, 1.4f, 7.075f)
                quadToRelative(-0.05f, 2.35f, -0.65f, 4.65f)
                quadToRelative(-0.6f, 2.3f, -1.75f, 4.4f)
                close()
                moveTo(42.65f, 14.9f)
                lineTo(34.45f, 6.65f)
                lineTo(36.7f, 4.7f)
                lineToRelative(8.25f, 7.9f)
                close()
                moveTo(42.05f, 46.4f)
                lineTo(35.4f, 39.75f)
                quadToRelative(-2.25f, 2.0f, -5.35f, 3.125f)
                quadTo(26.95f, 44.0f, 23.6f, 44.0f)
                quadToRelative(-3.7f, 0.0f, -6.95f, -1.4f)
                reflectiveQuadTo(11.0f, 38.75f)
                quadTo(8.6f, 36.3f, 7.2f, 33.0f)
                reflectiveQuadToRelative(-1.4f, -7.1f)
                quadToRelative(0.0f, -3.2f, 1.05f, -6.05f)
                quadTo(7.9f, 17.0f, 10.1f, 14.3f)
                lineToRelative(-2.6f, -2.6f)
                lineToRelative(-2.95f, 2.95f)
                lineTo(2.3f, 12.4f)
                lineToRelative(2.95f, -2.95f)
                lineToRelative(-3.5f, -3.5f)
                lineTo(3.9f, 3.8f)
                lineToRelative(40.3f, 40.45f)
                close()
                moveTo(23.6f, 40.9f)
                quadToRelative(2.6f, -0.05f, 5.05f, -0.925f)
                quadToRelative(2.45f, -0.875f, 4.5f, -2.525f)
                lineTo(12.1f, 16.4f)
                quadToRelative(-1.7f, 2.05f, -2.575f, 4.475f)
                quadTo(8.65f, 23.3f, 8.65f, 25.95f)
                quadToRelative(0.0f, 6.25f, 4.3f, 10.65f)
                reflectiveQuadToRelative(10.65f, 4.3f)
                close()
                moveTo(22.65f, 26.9f)
                close()
                moveTo(26.85f, 22.7f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
