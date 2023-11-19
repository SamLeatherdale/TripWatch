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

val PinLocation: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "PinLocation", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(24.0f, 33.1f)
                quadToRelative(5.2f, -4.2f, 7.85f, -8.075f)
                quadTo(34.5f, 21.15f, 34.5f, 17.8f)
                quadToRelative(0.0f, -2.95f, -1.075f, -5.0f)
                reflectiveQuadToRelative(-2.65f, -3.35f)
                quadTo(29.2f, 8.15f, 27.35f, 7.575f)
                quadTo(25.5f, 7.0f, 24.0f, 7.0f)
                reflectiveQuadToRelative(-3.35f, 0.575f)
                quadToRelative(-1.85f, 0.575f, -3.425f, 1.875f)
                quadToRelative(-1.575f, 1.3f, -2.65f, 3.35f)
                reflectiveQuadToRelative(-1.075f, 5.0f)
                quadToRelative(0.0f, 3.35f, 2.65f, 7.225f)
                quadTo(18.8f, 28.9f, 24.0f, 33.1f)
                close()
                moveTo(24.0f, 36.9f)
                quadToRelative(-6.85f, -5.15f, -10.175f, -9.85f)
                quadToRelative(-3.325f, -4.7f, -3.325f, -9.25f)
                quadToRelative(0.0f, -3.4f, 1.225f, -5.975f)
                quadTo(12.95f, 9.25f, 14.9f, 7.5f)
                quadToRelative(1.95f, -1.75f, 4.35f, -2.625f)
                quadTo(21.65f, 4.0f, 24.0f, 4.0f)
                reflectiveQuadToRelative(4.75f, 0.875f)
                quadToRelative(2.4f, 0.875f, 4.35f, 2.625f)
                quadToRelative(1.95f, 1.75f, 3.175f, 4.325f)
                quadTo(37.5f, 14.4f, 37.5f, 17.8f)
                quadToRelative(0.0f, 4.55f, -3.325f, 9.25f)
                reflectiveQuadTo(24.0f, 36.9f)
                close()
                moveTo(24.0f, 21.0f)
                quadToRelative(1.45f, 0.0f, 2.475f, -1.025f)
                quadTo(27.5f, 18.95f, 27.5f, 17.5f)
                quadToRelative(0.0f, -1.45f, -1.025f, -2.475f)
                quadTo(25.45f, 14.0f, 24.0f, 14.0f)
                quadToRelative(-1.45f, 0.0f, -2.475f, 1.025f)
                quadTo(20.5f, 16.05f, 20.5f, 17.5f)
                quadToRelative(0.0f, 1.45f, 1.025f, 2.475f)
                quadTo(22.55f, 21.0f, 24.0f, 21.0f)
                close()
                moveTo(10.5f, 44.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(27.0f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(24.0f, 17.8f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
