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

val TripTime: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "TripTime", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(40.0f, 16.35f)
                lineToRelative(1.25f, -1.25f)
                lineToRelative(-3.8f, -3.8f)
                lineTo(37.45f, 5.2f)
                lineTo(35.7f, 5.2f)
                verticalLineToRelative(6.55f)
                close()
                moveTo(12.3f, 34.4f)
                quadToRelative(1.15f, 0.0f, 1.95f, -0.8f)
                reflectiveQuadToRelative(0.8f, -1.95f)
                quadToRelative(0.0f, -1.15f, -0.8f, -1.95f)
                reflectiveQuadToRelative(-1.95f, -0.8f)
                quadToRelative(-1.15f, 0.0f, -1.95f, 0.8f)
                reflectiveQuadToRelative(-0.8f, 1.95f)
                quadToRelative(0.0f, 1.15f, 0.8f, 1.95f)
                reflectiveQuadToRelative(1.95f, 0.8f)
                close()
                moveTo(27.7f, 34.4f)
                quadToRelative(1.15f, 0.0f, 1.95f, -0.8f)
                reflectiveQuadToRelative(0.8f, -1.95f)
                quadToRelative(0.0f, -1.15f, -0.8f, -1.95f)
                reflectiveQuadToRelative(-1.95f, -0.8f)
                quadToRelative(-1.15f, 0.0f, -1.95f, 0.8f)
                reflectiveQuadToRelative(-0.8f, 1.95f)
                quadToRelative(0.0f, 1.15f, 0.8f, 1.95f)
                reflectiveQuadToRelative(1.95f, 0.8f)
                close()
                moveTo(8.45f, 44.0f)
                quadToRelative(-0.65f, 0.0f, -1.15f, -0.375f)
                quadToRelative(-0.5f, -0.375f, -0.5f, -0.975f)
                verticalLineToRelative(-4.2f)
                quadToRelative(-1.45f, -0.85f, -2.125f, -2.35f)
                reflectiveQuadTo(4.0f, 32.95f)
                lineTo(4.0f, 13.1f)
                quadTo(4.0f, 11.0f, 5.225f, 9.525f)
                reflectiveQuadToRelative(3.8f, -2.325f)
                quadToRelative(2.575f, -0.85f, 6.6f, -1.075f)
                quadTo(19.65f, 5.9f, 25.2f, 6.2f)
                quadToRelative(-0.3f, 0.75f, -0.55f, 1.475f)
                quadToRelative(-0.25f, 0.725f, -0.4f, 1.525f)
                quadToRelative(-7.55f, -0.5f, -11.95f, 0.225f)
                quadTo(7.9f, 10.15f, 7.0f, 11.8f)
                horizontalLineToRelative(17.05f)
                quadToRelative(0.0f, 0.75f, 0.125f, 1.5f)
                reflectiveQuadToRelative(0.325f, 1.5f)
                lineTo(7.0f, 14.8f)
                verticalLineToRelative(8.65f)
                horizontalLineToRelative(26.05f)
                quadToRelative(0.5f, 0.2f, 1.375f, 0.35f)
                quadToRelative(0.875f, 0.15f, 1.575f, 0.15f)
                verticalLineToRelative(9.0f)
                quadToRelative(0.0f, 1.65f, -0.675f, 3.15f)
                reflectiveQuadTo(33.2f, 38.45f)
                verticalLineToRelative(4.2f)
                quadToRelative(0.0f, 0.6f, -0.5f, 0.975f)
                reflectiveQuadTo(31.55f, 44.0f)
                horizontalLineToRelative(-0.95f)
                quadToRelative(-0.7f, 0.0f, -1.2f, -0.375f)
                reflectiveQuadToRelative(-0.5f, -0.975f)
                lineTo(28.9f, 39.9f)
                lineTo(11.1f, 39.9f)
                verticalLineToRelative(2.75f)
                quadToRelative(0.0f, 0.6f, -0.5f, 0.975f)
                reflectiveQuadTo(9.4f, 44.0f)
                close()
                moveTo(28.9f, 26.45f)
                lineTo(7.0f, 26.45f)
                horizontalLineToRelative(26.0f)
                horizontalLineToRelative(-4.1f)
                close()
                moveTo(36.5f, 21.0f)
                quadToRelative(-3.95f, 0.0f, -6.725f, -2.775f)
                quadTo(27.0f, 15.45f, 27.0f, 11.5f)
                quadToRelative(0.0f, -3.95f, 2.775f, -6.725f)
                quadTo(32.55f, 2.0f, 36.5f, 2.0f)
                quadToRelative(3.95f, 0.0f, 6.725f, 2.775f)
                quadTo(46.0f, 7.55f, 46.0f, 11.5f)
                quadToRelative(0.0f, 3.95f, -2.775f, 6.725f)
                quadTo(40.45f, 21.0f, 36.5f, 21.0f)
                close()
                moveTo(11.1f, 36.9f)
                horizontalLineToRelative(17.8f)
                quadToRelative(1.75f, 0.0f, 2.925f, -1.35f)
                quadTo(33.0f, 34.2f, 33.0f, 32.45f)
                verticalLineToRelative(-6.0f)
                lineTo(7.0f, 26.45f)
                verticalLineToRelative(6.0f)
                quadToRelative(0.0f, 1.75f, 1.175f, 3.1f)
                reflectiveQuadTo(11.1f, 36.9f)
                close()
                moveTo(24.05f, 11.8f)
                lineTo(7.0f, 11.8f)
                horizontalLineToRelative(17.05f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
