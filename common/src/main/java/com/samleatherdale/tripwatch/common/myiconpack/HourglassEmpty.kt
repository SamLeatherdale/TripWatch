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

val HourglassEmpty: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "HourglassEmpty", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(15.8f, 41.0f)
                horizontalLineToRelative(16.4f)
                verticalLineToRelative(-6.35f)
                quadToRelative(0.0f, -3.5f, -2.375f, -6.025f)
                quadTo(27.45f, 26.1f, 24.0f, 26.1f)
                reflectiveQuadToRelative(-5.825f, 2.525f)
                quadTo(15.8f, 31.15f, 15.8f, 34.65f)
                close()
                moveTo(24.0f, 21.9f)
                quadToRelative(3.45f, 0.0f, 5.825f, -2.525f)
                reflectiveQuadTo(32.2f, 13.3f)
                verticalLineTo(7.0f)
                horizontalLineTo(15.8f)
                verticalLineToRelative(6.3f)
                quadToRelative(0.0f, 3.55f, 2.375f, 6.075f)
                quadTo(20.55f, 21.9f, 24.0f, 21.9f)
                close()
                moveTo(8.0f, 44.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(4.8f)
                verticalLineToRelative(-6.35f)
                quadToRelative(0.0f, -3.5f, 1.825f, -6.425f)
                reflectiveQuadTo(19.7f, 24.0f)
                quadToRelative(-3.25f, -1.3f, -5.075f, -4.25f)
                quadTo(12.8f, 16.8f, 12.8f, 13.3f)
                verticalLineTo(7.0f)
                horizontalLineTo(8.0f)
                verticalLineTo(4.0f)
                horizontalLineToRelative(32.0f)
                verticalLineToRelative(3.0f)
                horizontalLineToRelative(-4.8f)
                verticalLineToRelative(6.3f)
                quadToRelative(0.0f, 3.5f, -1.825f, 6.45f)
                reflectiveQuadTo(28.3f, 24.0f)
                quadToRelative(3.25f, 1.3f, 5.075f, 4.225f)
                quadTo(35.2f, 31.15f, 35.2f, 34.65f)
                verticalLineTo(41.0f)
                horizontalLineTo(40.0f)
                verticalLineToRelative(3.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
