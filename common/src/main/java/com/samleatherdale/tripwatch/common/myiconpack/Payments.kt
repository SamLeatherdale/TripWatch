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

val Payments: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Payments", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(27.0f, 27.0f)
                quadToRelative(-2.5f, 0.0f, -4.25f, -1.75f)
                reflectiveQuadTo(21.0f, 21.0f)
                quadToRelative(0.0f, -2.5f, 1.75f, -4.25f)
                reflectiveQuadTo(27.0f, 15.0f)
                quadToRelative(2.5f, 0.0f, 4.25f, 1.75f)
                reflectiveQuadTo(33.0f, 21.0f)
                quadToRelative(0.0f, 2.5f, -1.75f, 4.25f)
                reflectiveQuadTo(27.0f, 27.0f)
                close()
                moveTo(11.0f, 34.0f)
                quadToRelative(-1.25f, 0.0f, -2.125f, -0.875f)
                reflectiveQuadTo(8.0f, 31.0f)
                lineTo(8.0f, 11.0f)
                quadToRelative(0.0f, -1.25f, 0.875f, -2.125f)
                reflectiveQuadTo(11.0f, 8.0f)
                horizontalLineToRelative(32.0f)
                quadToRelative(1.25f, 0.0f, 2.125f, 0.875f)
                reflectiveQuadTo(46.0f, 11.0f)
                verticalLineToRelative(20.0f)
                quadToRelative(0.0f, 1.25f, -0.875f, 2.125f)
                reflectiveQuadTo(43.0f, 34.0f)
                close()
                moveTo(16.0f, 31.0f)
                horizontalLineToRelative(22.0f)
                quadToRelative(0.0f, -2.1f, 1.45f, -3.55f)
                quadTo(40.9f, 26.0f, 43.0f, 26.0f)
                lineTo(43.0f, 16.0f)
                quadToRelative(-2.1f, 0.0f, -3.55f, -1.45f)
                quadTo(38.0f, 13.1f, 38.0f, 11.0f)
                lineTo(16.0f, 11.0f)
                quadToRelative(0.0f, 2.1f, -1.45f, 3.55f)
                quadTo(13.1f, 16.0f, 11.0f, 16.0f)
                verticalLineToRelative(10.0f)
                quadToRelative(2.1f, 0.0f, 3.55f, 1.45f)
                quadTo(16.0f, 28.9f, 16.0f, 31.0f)
                close()
                moveTo(40.0f, 40.0f)
                lineTo(5.0f, 40.0f)
                quadToRelative(-1.25f, 0.0f, -2.125f, -0.875f)
                reflectiveQuadTo(2.0f, 37.0f)
                lineTo(2.0f, 14.0f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(23.0f)
                horizontalLineToRelative(35.0f)
                close()
                moveTo(11.0f, 31.0f)
                lineTo(11.0f, 11.0f)
                verticalLineToRelative(20.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
