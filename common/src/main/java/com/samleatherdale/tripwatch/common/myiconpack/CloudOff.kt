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

val CloudOff: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "CloudOff",
            defaultWidth = 40.0.dp,
            defaultHeight = 40.0.dp,
            viewportWidth = 48.0f,
            viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(40.9f, 45.2f)
                lineToRelative(-5.75f, -5.75f)
                lineTo(12.4f, 39.45f)
                quadTo(8.0f, 39.45f, 5.0f, 36.5f)
                reflectiveQuadToRelative(-3.0f, -7.35f)
                quadToRelative(0.0f, -4.0f, 2.525f, -6.7f)
                reflectiveQuadToRelative(6.325f, -3.3f)
                quadToRelative(0.1f, -0.7f, 0.325f, -1.575f)
                reflectiveQuadTo(11.8f, 16.0f)
                lineTo(3.5f, 7.7f)
                lineToRelative(2.1f, -2.1f)
                lineToRelative(37.45f, 37.45f)
                close()
                moveTo(12.4f, 36.45f)
                horizontalLineToRelative(19.85f)
                lineToRelative(-18.0f, -18.0f)
                quadToRelative(-0.55f, 0.75f, -0.725f, 1.7f)
                quadToRelative(-0.175f, 0.95f, -0.175f, 1.85f)
                horizontalLineToRelative(-0.95f)
                quadToRelative(-3.1f, 0.0f, -5.25f, 1.975f)
                reflectiveQuadTo(5.0f, 29.0f)
                quadToRelative(0.0f, 3.1f, 2.15f, 5.275f)
                quadTo(9.3f, 36.45f, 12.4f, 36.45f)
                close()
                moveTo(23.2f, 27.4f)
                close()
                moveTo(42.7f, 37.9f)
                lineTo(40.35f, 35.55f)
                quadToRelative(1.25f, -0.85f, 1.95f, -1.9f)
                quadToRelative(0.7f, -1.05f, 0.7f, -2.5f)
                quadToRelative(0.0f, -2.15f, -1.55f, -3.675f)
                reflectiveQuadToRelative(-3.7f, -1.525f)
                lineTo(34.4f, 25.95f)
                lineTo(34.4f, 21.9f)
                quadToRelative(0.0f, -4.4f, -3.05f, -7.375f)
                quadToRelative(-3.05f, -2.975f, -7.45f, -2.975f)
                quadToRelative(-1.4f, 0.0f, -3.025f, 0.45f)
                reflectiveQuadTo(17.9f, 13.45f)
                lineToRelative(-2.1f, -2.1f)
                quadToRelative(1.8f, -1.45f, 3.875f, -2.125f)
                reflectiveQuadTo(23.9f, 8.55f)
                quadToRelative(5.55f, 0.0f, 9.525f, 3.95f)
                quadTo(37.4f, 16.45f, 37.4f, 22.0f)
                verticalLineToRelative(1.05f)
                quadTo(41.0f, 23.0f, 43.5f, 25.3f)
                quadToRelative(2.5f, 2.3f, 2.5f, 5.85f)
                quadToRelative(0.0f, 1.75f, -0.825f, 3.675f)
                quadTo(44.35f, 36.75f, 42.7f, 37.9f)
                close()
                moveTo(29.15f, 24.5f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
