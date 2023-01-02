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

val DirectionsOff: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "DirectionsOff", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(41.65f, 45.95f)
                lineTo(32.6f, 36.9f)
                lineToRelative(-6.45f, 6.45f)
                quadToRelative(-0.4f, 0.4f, -0.975f, 0.6f)
                quadToRelative(-0.575f, 0.2f, -1.175f, 0.2f)
                quadToRelative(-0.6f, 0.0f, -1.175f, -0.2f)
                quadToRelative(-0.575f, -0.2f, -0.975f, -0.6f)
                lineToRelative(-17.2f, -17.2f)
                quadToRelative(-0.4f, -0.4f, -0.6f, -0.975f)
                quadToRelative(-0.2f, -0.575f, -0.2f, -1.175f)
                quadToRelative(0.0f, -0.6f, 0.2f, -1.175f)
                quadToRelative(0.2f, -0.575f, 0.6f, -0.975f)
                lineToRelative(6.45f, -6.45f)
                lineToRelative(-9.8f, -9.8f)
                lineToRelative(2.15f, -2.15f)
                lineTo(43.8f, 43.8f)
                close()
                moveTo(30.45f, 34.75f)
                lineTo(26.8f, 31.05f)
                lineTo(24.0f, 33.85f)
                lineTo(21.85f, 31.7f)
                lineTo(24.65f, 28.9f)
                lineTo(21.2f, 25.5f)
                horizontalLineToRelative(-7.05f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(4.05f)
                lineToRelative(-4.95f, -4.95f)
                lineTo(6.8f, 24.0f)
                lineTo(24.0f, 41.2f)
                close()
                moveTo(36.9f, 32.6f)
                lineTo(34.75f, 30.45f)
                lineTo(41.2f, 24.0f)
                lineTo(24.0f, 6.8f)
                lineToRelative(-6.45f, 6.45f)
                lineToRelative(-2.15f, -2.15f)
                lineToRelative(6.45f, -6.45f)
                quadToRelative(0.4f, -0.4f, 0.975f, -0.6f)
                quadToRelative(0.575f, -0.2f, 1.175f, -0.2f)
                quadToRelative(0.6f, 0.0f, 1.175f, 0.2f)
                quadToRelative(0.575f, 0.2f, 0.975f, 0.6f)
                lineToRelative(17.2f, 17.2f)
                quadToRelative(0.4f, 0.4f, 0.6f, 0.975f)
                quadToRelative(0.2f, 0.575f, 0.2f, 1.175f)
                quadToRelative(0.0f, 0.6f, -0.2f, 1.175f)
                quadToRelative(-0.2f, 0.575f, -0.6f, 0.975f)
                close()
                moveTo(30.45f, 26.15f)
                lineTo(32.6f, 24.0f)
                lineToRelative(-9.85f, -9.85f)
                lineToRelative(-2.15f, 2.15f)
                close()
                moveTo(26.15f, 21.85f)
                close()
                moveTo(21.85f, 26.15f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
