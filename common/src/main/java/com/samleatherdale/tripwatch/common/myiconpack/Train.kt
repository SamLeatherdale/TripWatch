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

val Train: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Train", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(8.0f, 31.0f)
                lineTo(8.0f, 12.0f)
                quadToRelative(0.0f, -2.05f, 0.95f, -3.575f)
                quadToRelative(0.95f, -1.525f, 2.925f, -2.5f)
                quadToRelative(1.975f, -0.975f, 5.0f, -1.45f)
                reflectiveQuadTo(24.0f, 4.0f)
                quadToRelative(4.3f, 0.0f, 7.325f, 0.45f)
                quadToRelative(3.025f, 0.45f, 4.95f, 1.425f)
                quadTo(38.2f, 6.85f, 39.1f, 8.35f)
                quadToRelative(0.9f, 1.5f, 0.9f, 3.65f)
                verticalLineToRelative(19.0f)
                quadToRelative(0.0f, 2.95f, -2.025f, 4.975f)
                quadTo(35.95f, 38.0f, 33.0f, 38.0f)
                lineToRelative(3.0f, 3.0f)
                verticalLineToRelative(1.0f)
                horizontalLineToRelative(-3.5f)
                lineToRelative(-4.0f, -4.0f)
                horizontalLineToRelative(-9.0f)
                lineToRelative(-4.0f, 4.0f)
                lineTo(12.0f, 42.0f)
                verticalLineToRelative(-1.0f)
                lineToRelative(3.0f, -3.0f)
                quadToRelative(-2.95f, 0.0f, -4.975f, -2.025f)
                quadTo(8.0f, 33.95f, 8.0f, 31.0f)
                close()
                moveTo(24.0f, 7.0f)
                quadToRelative(-6.0f, 0.0f, -8.65f, 0.775f)
                quadToRelative(-2.65f, 0.775f, -3.8f, 2.225f)
                lineTo(36.6f, 10.0f)
                quadToRelative(-0.9f, -1.35f, -3.825f, -2.175f)
                quadTo(29.85f, 7.0f, 24.0f, 7.0f)
                close()
                moveTo(11.0f, 20.75f)
                horizontalLineToRelative(11.7f)
                lineTo(22.7f, 13.0f)
                lineTo(11.0f, 13.0f)
                close()
                moveTo(33.0f, 23.75f)
                lineTo(11.0f, 23.75f)
                horizontalLineToRelative(26.0f)
                horizontalLineToRelative(-4.0f)
                close()
                moveTo(25.7f, 20.75f)
                lineTo(37.0f, 20.75f)
                lineTo(37.0f, 13.0f)
                lineTo(25.7f, 13.0f)
                close()
                moveTo(16.75f, 32.25f)
                quadToRelative(1.15f, 0.0f, 1.95f, -0.8f)
                reflectiveQuadToRelative(0.8f, -1.95f)
                quadToRelative(0.0f, -1.15f, -0.8f, -1.95f)
                reflectiveQuadToRelative(-1.95f, -0.8f)
                quadToRelative(-1.15f, 0.0f, -1.95f, 0.8f)
                reflectiveQuadTo(14.0f, 29.5f)
                quadToRelative(0.0f, 1.15f, 0.8f, 1.95f)
                reflectiveQuadToRelative(1.95f, 0.8f)
                close()
                moveTo(31.25f, 32.25f)
                quadToRelative(1.15f, 0.0f, 1.95f, -0.8f)
                reflectiveQuadToRelative(0.8f, -1.95f)
                quadToRelative(0.0f, -1.15f, -0.8f, -1.95f)
                reflectiveQuadToRelative(-1.95f, -0.8f)
                quadToRelative(-1.15f, 0.0f, -1.95f, 0.8f)
                reflectiveQuadToRelative(-0.8f, 1.95f)
                quadToRelative(0.0f, 1.15f, 0.8f, 1.95f)
                reflectiveQuadToRelative(1.95f, 0.8f)
                close()
                moveTo(15.0f, 35.25f)
                horizontalLineToRelative(18.0f)
                quadToRelative(1.7f, 0.0f, 2.85f, -1.25f)
                quadTo(37.0f, 32.75f, 37.0f, 31.0f)
                verticalLineToRelative(-7.25f)
                lineTo(11.0f, 23.75f)
                lineTo(11.0f, 31.0f)
                quadToRelative(0.0f, 1.75f, 1.15f, 3.0f)
                reflectiveQuadTo(15.0f, 35.25f)
                close()
                moveTo(24.0f, 10.0f)
                lineTo(36.6f, 10.0f)
                lineTo(11.55f, 10.0f)
                lineTo(24.0f, 10.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
