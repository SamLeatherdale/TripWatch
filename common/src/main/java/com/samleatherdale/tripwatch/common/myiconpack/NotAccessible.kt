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

val NotAccessible: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "NotAccessible", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(40.65f, 44.95f)
                lineToRelative(-11.4f, -11.4f)
                lineTo(24.1f, 33.55f)
                quadToRelative(-1.55f, 0.0f, -2.575f, -1.025f)
                quadTo(20.5f, 31.5f, 20.5f, 29.95f)
                lineTo(20.5f, 24.8f)
                lineTo(3.05f, 7.35f)
                lineTo(5.2f, 5.2f)
                lineToRelative(37.6f, 37.6f)
                close()
                moveTo(19.8f, 44.0f)
                quadToRelative(-4.15f, 0.0f, -6.975f, -2.825f)
                quadTo(10.0f, 38.35f, 10.0f, 34.2f)
                quadToRelative(0.0f, -3.65f, 2.65f, -6.425f)
                reflectiveQuadTo(19.0f, 24.6f)
                verticalLineToRelative(3.05f)
                quadToRelative(-2.7f, 0.25f, -4.35f, 2.275f)
                quadTo(13.0f, 31.95f, 13.0f, 34.2f)
                quadToRelative(0.0f, 2.85f, 1.975f, 4.825f)
                reflectiveQuadTo(19.8f, 41.0f)
                quadToRelative(2.45f, 0.0f, 4.4f, -1.675f)
                quadToRelative(1.95f, -1.675f, 2.15f, -4.275f)
                horizontalLineToRelative(3.05f)
                quadToRelative(-0.4f, 3.9f, -3.25f, 6.425f)
                reflectiveQuadTo(19.8f, 44.0f)
                close()
                moveTo(24.1f, 11.3f)
                quadToRelative(-1.5f, 0.0f, -2.575f, -1.075f)
                quadTo(20.45f, 9.15f, 20.45f, 7.65f)
                quadToRelative(0.0f, -1.5f, 1.075f, -2.575f)
                quadTo(22.6f, 4.0f, 24.1f, 4.0f)
                quadToRelative(1.5f, 0.0f, 2.575f, 1.075f)
                quadTo(27.75f, 6.15f, 27.75f, 7.65f)
                quadToRelative(0.0f, 1.5f, -1.075f, 2.575f)
                quadTo(25.6f, 11.3f, 24.1f, 11.3f)
                close()
                moveTo(38.0f, 25.05f)
                quadToRelative(-2.65f, 0.0f, -5.425f, -1.325f)
                reflectiveQuadTo(27.55f, 20.45f)
                verticalLineToRelative(2.85f)
                lineToRelative(-6.9f, -6.9f)
                quadToRelative(0.4f, -1.1f, 1.275f, -1.75f)
                quadTo(22.8f, 14.0f, 24.0f, 14.0f)
                quadToRelative(1.05f, 0.0f, 1.75f, 0.325f)
                reflectiveQuadTo(27.3f, 15.5f)
                lineToRelative(1.9f, 2.05f)
                quadToRelative(1.6f, 1.75f, 4.025f, 3.15f)
                quadTo(35.65f, 22.1f, 38.0f, 22.05f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
