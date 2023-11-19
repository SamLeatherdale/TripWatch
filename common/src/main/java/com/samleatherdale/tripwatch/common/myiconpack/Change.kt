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

val Change: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Change", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(18.5f, 38.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(4.0f)
                quadToRelative(-0.4f, -7.85f, -5.725f, -13.175f)
                quadTo(11.45f, 16.5f, 4.0f, 16.5f)
                verticalLineToRelative(-3.0f)
                quadToRelative(6.8f, 0.0f, 12.2f, 3.925f)
                quadTo(21.6f, 21.35f, 24.0f, 27.65f)
                quadToRelative(1.65f, -4.55f, 4.975f, -8.325f)
                quadTo(32.3f, 15.55f, 37.0f, 13.0f)
                horizontalLineToRelative(-8.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(13.0f)
                verticalLineToRelative(13.0f)
                horizontalLineToRelative(-3.0f)
                verticalLineToRelative(-7.65f)
                quadToRelative(-6.05f, 3.15f, -9.575f, 8.25f)
                quadTo(25.9f, 28.7f, 25.5f, 35.0f)
                horizontalLineToRelative(4.0f)
                verticalLineToRelative(3.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
