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

val WatchOff: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "WatchOff", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(40.45f, 45.2f)
                lineToRelative(-8.7f, -8.7f)
                lineTo(29.7f, 44.0f)
                lineTo(18.3f, 44.0f)
                lineToRelative(-2.35f, -8.55f)
                quadToRelative(-2.6f, -1.55f, -4.275f, -4.575f)
                quadTo(10.0f, 27.85f, 10.0f, 24.0f)
                quadToRelative(0.0f, -1.8f, 0.475f, -3.75f)
                reflectiveQuadToRelative(1.475f, -3.55f)
                lineToRelative(-9.1f, -9.1f)
                lineTo(4.9f, 5.55f)
                lineToRelative(37.6f, 37.6f)
                close()
                moveTo(24.0f, 35.0f)
                quadToRelative(1.4f, 0.0f, 2.65f, -0.3f)
                reflectiveQuadToRelative(2.4f, -0.9f)
                lineTo(14.2f, 18.95f)
                quadToRelative(-0.6f, 1.2f, -0.9f, 2.45f)
                quadToRelative(-0.3f, 1.25f, -0.3f, 2.6f)
                quadToRelative(0.0f, 4.6f, 3.2f, 7.8f)
                reflectiveQuadTo(24.0f, 35.0f)
                close()
                moveTo(35.6f, 32.0f)
                lineTo(33.4f, 29.8f)
                quadToRelative(0.7f, -1.15f, 1.15f, -2.6f)
                quadToRelative(0.45f, -1.45f, 0.45f, -3.2f)
                quadToRelative(0.0f, -4.6f, -3.2f, -7.8f)
                reflectiveQuadTo(24.0f, 13.0f)
                quadToRelative(-1.75f, 0.0f, -3.2f, 0.45f)
                quadToRelative(-1.45f, 0.45f, -2.6f, 1.15f)
                lineTo(16.0f, 12.4f)
                lineTo(18.3f, 4.0f)
                horizontalLineToRelative(11.4f)
                lineToRelative(2.35f, 8.55f)
                quadToRelative(2.85f, 1.75f, 4.4f, 4.8f)
                quadTo(38.0f, 20.4f, 38.0f, 24.0f)
                quadToRelative(0.0f, 2.1f, -0.625f, 4.25f)
                reflectiveQuadTo(35.6f, 32.0f)
                close()
                moveTo(20.55f, 41.0f)
                horizontalLineToRelative(6.9f)
                lineToRelative(0.9f, -3.8f)
                quadToRelative(-0.7f, 0.35f, -1.875f, 0.575f)
                quadTo(25.3f, 38.0f, 24.0f, 38.0f)
                reflectiveQuadToRelative(-2.475f, -0.225f)
                quadToRelative(-1.175f, -0.225f, -1.875f, -0.575f)
                close()
                moveTo(19.65f, 10.8f)
                quadToRelative(0.7f, -0.3f, 1.875f, -0.55f)
                quadTo(22.7f, 10.0f, 24.0f, 10.0f)
                quadToRelative(1.25f, 0.0f, 2.45f, 0.25f)
                quadToRelative(1.2f, 0.25f, 1.9f, 0.55f)
                lineToRelative(-0.9f, -3.8f)
                horizontalLineToRelative(-6.9f)
                close()
                moveTo(20.55f, 41.0f)
                horizontalLineToRelative(-0.9f)
                horizontalLineToRelative(8.7f)
                horizontalLineToRelative(-0.9f)
                close()
                moveTo(19.65f, 7.0f)
                lineTo(28.35f, 7.0f)
                horizontalLineToRelative(-8.7f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
