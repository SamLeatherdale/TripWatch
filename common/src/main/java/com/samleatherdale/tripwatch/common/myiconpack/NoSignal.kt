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

val NoSignal: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "NoSignal", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(33.65f, 29.4f)
                lineToRelative(-1.75f, -1.75f)
                quadToRelative(1.45f, -1.6f, 2.225f, -3.55f)
                quadToRelative(0.775f, -1.95f, 0.775f, -4.1f)
                quadToRelative(0.0f, -2.2f, -0.825f, -4.175f)
                quadToRelative(-0.825f, -1.975f, -2.325f, -3.575f)
                lineToRelative(1.75f, -1.75f)
                quadToRelative(1.9f, 1.9f, 2.9f, 4.35f)
                quadToRelative(1.0f, 2.45f, 1.0f, 5.15f)
                quadToRelative(0.0f, 2.65f, -1.0f, 5.05f)
                reflectiveQuadToRelative(-2.75f, 4.35f)
                close()
                moveTo(27.35f, 23.1f)
                lineTo(20.9f, 16.65f)
                quadToRelative(0.6f, -0.6f, 1.425f, -0.9f)
                quadToRelative(0.825f, -0.3f, 1.675f, -0.3f)
                quadToRelative(1.9f, 0.0f, 3.225f, 1.325f)
                quadTo(28.55f, 18.1f, 28.55f, 20.0f)
                quadToRelative(0.0f, 0.85f, -0.3f, 1.65f)
                quadToRelative(-0.3f, 0.8f, -0.9f, 1.45f)
                close()
                moveTo(38.25f, 34.0f)
                lineToRelative(-1.75f, -1.75f)
                quadToRelative(2.35f, -2.55f, 3.675f, -5.675f)
                quadTo(41.5f, 23.45f, 41.5f, 20.0f)
                quadToRelative(0.0f, -3.5f, -1.35f, -6.675f)
                reflectiveQuadToRelative(-3.8f, -5.675f)
                lineTo(38.1f, 5.9f)
                quadToRelative(2.85f, 2.85f, 4.375f, 6.475f)
                quadTo(44.0f, 16.0f, 44.0f, 20.0f)
                quadToRelative(0.0f, 3.95f, -1.525f, 7.55f)
                quadToRelative(-1.525f, 3.6f, -4.225f, 6.45f)
                close()
                moveTo(40.65f, 44.95f)
                lineTo(25.5f, 29.8f)
                lineTo(25.5f, 42.0f)
                horizontalLineToRelative(-3.0f)
                lineTo(22.5f, 26.8f)
                lineToRelative(-9.1f, -9.1f)
                quadToRelative(-0.2f, 0.55f, -0.25f, 1.125f)
                quadToRelative(-0.05f, 0.575f, -0.05f, 1.175f)
                quadToRelative(0.0f, 2.2f, 0.8f, 4.2f)
                reflectiveQuadToRelative(2.35f, 3.55f)
                lineTo(14.5f, 29.5f)
                quadToRelative(-1.9f, -1.9f, -2.9f, -4.35f)
                quadToRelative(-1.0f, -2.45f, -1.0f, -5.15f)
                quadToRelative(0.0f, -1.15f, 0.175f, -2.225f)
                quadToRelative(0.175f, -1.075f, 0.575f, -2.125f)
                lineToRelative(-3.1f, -3.1f)
                quadToRelative(-0.85f, 1.75f, -1.3f, 3.625f)
                quadTo(6.5f, 18.05f, 6.5f, 20.0f)
                quadToRelative(0.0f, 3.5f, 1.325f, 6.675f)
                reflectiveQuadToRelative(3.825f, 5.675f)
                lineTo(9.9f, 34.1f)
                quadToRelative(-2.85f, -2.8f, -4.375f, -6.45f)
                quadTo(4.0f, 24.0f, 4.0f, 20.0f)
                quadToRelative(0.0f, -2.45f, 0.6f, -4.8f)
                quadToRelative(0.6f, -2.35f, 1.75f, -4.55f)
                lineToRelative(-3.3f, -3.3f)
                lineTo(5.2f, 5.2f)
                lineToRelative(37.6f, 37.6f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
