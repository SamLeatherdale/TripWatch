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

val LocationOff: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Location Off", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(26.6f, 22.3f)
                lineToRelative(-4.9f, -4.9f)
                quadToRelative(0.45f, -0.4f, 1.025f, -0.65f)
                reflectiveQuadTo(24.0f, 16.5f)
                quadToRelative(1.45f, 0.0f, 2.475f, 1.025f)
                quadTo(27.5f, 18.55f, 27.5f, 20.0f)
                quadToRelative(0.0f, 0.7f, -0.25f, 1.275f)
                reflectiveQuadTo(26.6f, 22.3f)
                close()
                moveTo(41.65f, 45.95f)
                lineTo(32.0f, 36.3f)
                quadToRelative(-1.65f, 1.85f, -3.625f, 3.775f)
                quadTo(26.4f, 42.0f, 24.0f, 44.0f)
                quadToRelative(-8.05f, -6.85f, -12.025f, -12.725f)
                quadTo(8.0f, 25.4f, 8.0f, 20.4f)
                quadToRelative(0.0f, -1.9f, 0.35f, -3.575f)
                quadToRelative(0.35f, -1.675f, 1.0f, -3.175f)
                lineTo(1.3f, 5.6f)
                lineToRelative(2.15f, -2.15f)
                lineTo(43.8f, 43.8f)
                close()
                moveTo(35.85f, 31.55f)
                quadToRelative(2.1f, -3.05f, 3.125f, -5.825f)
                quadTo(40.0f, 22.95f, 40.0f, 20.4f)
                quadToRelative(0.0f, -7.5f, -4.825f, -11.95f)
                quadTo(30.35f, 4.0f, 24.0f, 4.0f)
                quadToRelative(-3.15f, 0.0f, -6.05f, 1.15f)
                reflectiveQuadTo(12.8f, 8.5f)
                lineToRelative(2.1f, 2.1f)
                quadToRelative(1.75f, -1.7f, 4.075f, -2.65f)
                reflectiveQuadTo(24.0f, 7.0f)
                quadToRelative(5.45f, 0.0f, 9.225f, 3.75f)
                quadTo(37.0f, 14.5f, 37.0f, 20.4f)
                quadToRelative(0.0f, 1.9f, -0.825f, 4.15f)
                quadToRelative(-0.825f, 2.25f, -2.525f, 4.8f)
                close()
                moveTo(24.0f, 40.05f)
                quadToRelative(1.7f, -1.55f, 3.15f, -3.0f)
                reflectiveQuadToRelative(2.7f, -2.9f)
                lineToRelative(-18.2f, -18.2f)
                quadToRelative(-0.3f, 1.05f, -0.475f, 2.15f)
                quadTo(11.0f, 19.2f, 11.0f, 20.4f)
                quadToRelative(0.0f, 3.75f, 3.25f, 8.675f)
                quadTo(17.5f, 34.0f, 24.0f, 40.05f)
                close()
                moveTo(20.75f, 25.05f)
                close()
                moveTo(24.3f, 20.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
