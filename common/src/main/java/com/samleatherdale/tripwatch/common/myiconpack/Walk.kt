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

val Walk: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Walk", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(13.9f, 46.0f)
                lineToRelative(5.8f, -29.3f)
                lineToRelative(-5.05f, 2.15f)
                verticalLineToRelative(6.65f)
                horizontalLineTo(11.6f)
                verticalLineToRelative(-8.65f)
                lineToRelative(9.6f, -4.05f)
                quadToRelative(0.7f, -0.3f, 1.475f, -0.375f)
                quadToRelative(0.775f, -0.075f, 1.525f, 0.075f)
                quadToRelative(0.85f, 0.15f, 1.475f, 0.55f)
                quadToRelative(0.625f, 0.4f, 1.025f, 1.0f)
                lineToRelative(2.1f, 3.3f)
                quadToRelative(1.55f, 2.4f, 3.875f, 3.775f)
                reflectiveQuadTo(37.65f, 22.5f)
                verticalLineToRelative(3.0f)
                quadToRelative(-3.5f, -0.1f, -6.175f, -1.525f)
                quadTo(28.8f, 22.55f, 26.65f, 19.6f)
                lineToRelative(-1.9f, 7.6f)
                lineToRelative(4.6f, 4.15f)
                verticalLineTo(46.0f)
                horizontalLineToRelative(-3.0f)
                verticalLineTo(34.0f)
                lineToRelative(-5.4f, -4.9f)
                lineTo(17.0f, 46.0f)
                close()
                moveTo(27.0f, 10.3f)
                quadToRelative(-1.5f, 0.0f, -2.575f, -1.075f)
                quadTo(23.35f, 8.15f, 23.35f, 6.65f)
                quadToRelative(0.0f, -1.5f, 1.075f, -2.575f)
                quadTo(25.5f, 3.0f, 27.0f, 3.0f)
                quadToRelative(1.5f, 0.0f, 2.575f, 1.075f)
                quadTo(30.65f, 5.15f, 30.65f, 6.65f)
                quadToRelative(0.0f, 1.5f, -1.075f, 2.575f)
                quadTo(28.5f, 10.3f, 27.0f, 10.3f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
