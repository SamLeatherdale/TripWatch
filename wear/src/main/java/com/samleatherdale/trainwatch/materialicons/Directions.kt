package com.samleatherdale.trainwatch.materialicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val Directions: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Directions", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(24.0f, 44.15f)
                quadToRelative(-0.6f, 0.0f, -1.175f, -0.2f)
                quadToRelative(-0.575f, -0.2f, -0.975f, -0.6f)
                lineToRelative(-17.2f, -17.2f)
                quadToRelative(-0.4f, -0.4f, -0.6f, -0.975f)
                quadToRelative(-0.2f, -0.575f, -0.2f, -1.175f)
                quadToRelative(0.0f, -0.6f, 0.2f, -1.175f)
                quadToRelative(0.2f, -0.575f, 0.6f, -0.975f)
                lineToRelative(17.2f, -17.2f)
                quadToRelative(0.4f, -0.4f, 0.975f, -0.6f)
                quadToRelative(0.575f, -0.2f, 1.175f, -0.2f)
                quadToRelative(0.6f, 0.0f, 1.175f, 0.2f)
                quadToRelative(0.575f, 0.2f, 0.975f, 0.6f)
                lineToRelative(17.2f, 17.2f)
                quadToRelative(0.4f, 0.4f, 0.6f, 0.975f)
                quadToRelative(0.2f, 0.575f, 0.2f, 1.175f)
                quadToRelative(0.0f, 0.6f, -0.2f, 1.175f)
                quadToRelative(-0.2f, 0.575f, -0.6f, 0.975f)
                lineToRelative(-17.2f, 17.2f)
                quadToRelative(-0.4f, 0.4f, -0.975f, 0.6f)
                quadToRelative(-0.575f, 0.2f, -1.175f, 0.2f)
                close()
                moveTo(15.4f, 32.6f)
                lineToRelative(8.6f, 8.6f)
                lineTo(41.2f, 24.0f)
                lineTo(24.0f, 6.8f)
                lineTo(6.8f, 24.0f)
                close()
                moveTo(24.0f, 33.85f)
                lineTo(33.85f, 24.0f)
                lineTo(24.0f, 14.15f)
                lineToRelative(-2.15f, 2.15f)
                lineToRelative(6.2f, 6.2f)
                horizontalLineToRelative(-13.9f)
                verticalLineToRelative(3.0f)
                horizontalLineToRelative(13.9f)
                lineToRelative(-6.2f, 6.2f)
                close()
                moveTo(24.0f, 24.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
