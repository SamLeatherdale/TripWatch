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

val Accessible: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Accessible", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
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
                moveTo(34.8f, 44.0f)
                lineTo(34.8f, 33.55f)
                lineTo(24.1f, 33.55f)
                quadToRelative(-1.5f, 0.0f, -2.55f, -1.05f)
                quadToRelative(-1.05f, -1.05f, -1.05f, -2.55f)
                lineTo(20.5f, 17.6f)
                quadToRelative(0.0f, -1.5f, 1.05f, -2.55f)
                quadTo(22.6f, 14.0f, 24.1f, 14.0f)
                quadToRelative(1.15f, 0.0f, 1.95f, 0.45f)
                reflectiveQuadToRelative(1.9f, 1.75f)
                quadToRelative(2.1f, 2.45f, 4.6f, 4.1f)
                quadToRelative(2.5f, 1.65f, 5.45f, 1.75f)
                verticalLineToRelative(3.0f)
                quadToRelative(-2.55f, 0.0f, -5.25f, -1.25f)
                reflectiveQuadToRelative(-5.2f, -3.35f)
                verticalLineToRelative(9.15f)
                horizontalLineToRelative(6.65f)
                quadToRelative(1.5f, 0.0f, 2.55f, 1.05f)
                quadToRelative(1.05f, 1.05f, 1.05f, 2.55f)
                lineTo(37.8f, 44.0f)
                close()
                moveTo(19.8f, 44.0f)
                quadToRelative(-4.15f, 0.0f, -6.975f, -2.825f)
                quadTo(10.0f, 38.35f, 10.0f, 34.2f)
                quadToRelative(0.0f, -3.4f, 2.475f, -6.275f)
                quadTo(14.95f, 25.05f, 19.0f, 24.6f)
                verticalLineToRelative(3.05f)
                quadToRelative(-2.7f, 0.25f, -4.325f, 2.225f)
                reflectiveQuadTo(13.05f, 34.2f)
                quadToRelative(0.0f, 2.9f, 1.925f, 4.85f)
                quadTo(16.9f, 41.0f, 19.8f, 41.0f)
                quadToRelative(2.35f, 0.0f, 4.35f, -1.625f)
                quadToRelative(2.0f, -1.625f, 2.2f, -4.325f)
                horizontalLineToRelative(3.05f)
                quadToRelative(-0.4f, 4.0f, -3.3f, 6.475f)
                quadTo(23.2f, 44.0f, 19.8f, 44.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
