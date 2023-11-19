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

val Watch: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Watch", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(18.3f, 44.0f)
                lineToRelative(-2.35f, -8.55f)
                quadTo(13.2f, 33.7f, 11.6f, 30.7f)
                quadTo(10.0f, 27.7f, 10.0f, 24.0f)
                reflectiveQuadToRelative(1.6f, -6.725f)
                quadToRelative(1.6f, -3.025f, 4.35f, -4.725f)
                lineTo(18.3f, 4.0f)
                horizontalLineToRelative(11.4f)
                lineToRelative(2.35f, 8.55f)
                quadToRelative(2.75f, 1.7f, 4.35f, 4.725f)
                quadTo(38.0f, 20.3f, 38.0f, 24.0f)
                quadToRelative(0.0f, 3.7f, -1.6f, 6.7f)
                reflectiveQuadToRelative(-4.35f, 4.75f)
                lineTo(29.7f, 44.0f)
                close()
                moveTo(24.0f, 35.0f)
                quadToRelative(4.6f, 0.0f, 7.8f, -3.2f)
                reflectiveQuadTo(35.0f, 24.0f)
                quadToRelative(0.0f, -4.6f, -3.2f, -7.8f)
                reflectiveQuadTo(24.0f, 13.0f)
                quadToRelative(-4.6f, 0.0f, -7.8f, 3.2f)
                reflectiveQuadTo(13.0f, 24.0f)
                quadToRelative(0.0f, 4.6f, 3.2f, 7.8f)
                reflectiveQuadTo(24.0f, 35.0f)
                close()
                moveTo(19.65f, 10.8f)
                quadToRelative(1.15f, -0.35f, 2.225f, -0.525f)
                quadTo(22.95f, 10.1f, 24.0f, 10.1f)
                reflectiveQuadToRelative(2.125f, 0.175f)
                quadToRelative(1.075f, 0.175f, 2.225f, 0.525f)
                lineToRelative(-0.9f, -3.8f)
                horizontalLineToRelative(-6.9f)
                close()
                moveTo(20.55f, 41.0f)
                horizontalLineToRelative(6.9f)
                lineToRelative(0.9f, -3.8f)
                quadToRelative(-1.15f, 0.3f, -2.225f, 0.475f)
                quadToRelative(-1.075f, 0.175f, -2.125f, 0.175f)
                reflectiveQuadToRelative(-2.125f, -0.175f)
                quadTo(20.8f, 37.5f, 19.65f, 37.2f)
                close()
                moveTo(19.65f, 7.0f)
                lineTo(28.35f, 7.0f)
                horizontalLineToRelative(-8.7f)
                close()
                moveTo(20.55f, 41.0f)
                horizontalLineToRelative(-0.9f)
                horizontalLineToRelative(8.7f)
                horizontalLineToRelative(-0.9f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
