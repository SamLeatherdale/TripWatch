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

val Shop: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Shop", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(19.2f, 35.75f)
                lineTo(32.5f, 27.0f)
                lineToRelative(-13.3f, -8.8f)
                close()
                moveTo(7.0f, 42.0f)
                quadToRelative(-1.2f, 0.0f, -2.1f, -0.9f)
                quadTo(4.0f, 40.2f, 4.0f, 39.0f)
                lineTo(4.0f, 12.0f)
                horizontalLineToRelative(12.0f)
                lineTo(16.0f, 7.0f)
                quadToRelative(0.0f, -1.2f, 0.9f, -2.1f)
                quadToRelative(0.9f, -0.9f, 2.1f, -0.9f)
                horizontalLineToRelative(10.0f)
                quadToRelative(1.2f, 0.0f, 2.1f, 0.9f)
                quadToRelative(0.9f, 0.9f, 0.9f, 2.1f)
                verticalLineToRelative(5.0f)
                horizontalLineToRelative(12.0f)
                verticalLineToRelative(27.0f)
                quadToRelative(0.0f, 1.2f, -0.9f, 2.1f)
                quadToRelative(-0.9f, 0.9f, -2.1f, 0.9f)
                close()
                moveTo(7.0f, 39.0f)
                horizontalLineToRelative(34.0f)
                lineTo(41.0f, 15.0f)
                lineTo(7.0f, 15.0f)
                verticalLineToRelative(24.0f)
                close()
                moveTo(19.0f, 12.0f)
                horizontalLineToRelative(10.0f)
                lineTo(29.0f, 7.0f)
                lineTo(19.0f, 7.0f)
                close()
                moveTo(7.0f, 39.0f)
                lineTo(7.0f, 15.0f)
                verticalLineToRelative(24.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
