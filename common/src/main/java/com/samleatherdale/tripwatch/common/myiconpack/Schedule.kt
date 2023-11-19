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

val Schedule: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Schedule", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(31.35f, 33.65f)
                lineToRelative(2.25f, -2.25f)
                lineToRelative(-7.95f, -8.0f)
                lineTo(25.65f, 13.35f)
                horizontalLineToRelative(-3.0f)
                lineTo(22.65f, 24.6f)
                close()
                moveTo(24.0f, 44.0f)
                quadToRelative(-4.1f, 0.0f, -7.75f, -1.575f)
                quadToRelative(-3.65f, -1.575f, -6.375f, -4.3f)
                quadToRelative(-2.725f, -2.725f, -4.3f, -6.375f)
                quadTo(4.0f, 28.1f, 4.0f, 24.0f)
                reflectiveQuadToRelative(1.575f, -7.75f)
                quadToRelative(1.575f, -3.65f, 4.3f, -6.375f)
                quadToRelative(2.725f, -2.725f, 6.375f, -4.3f)
                quadTo(19.9f, 4.0f, 24.0f, 4.0f)
                reflectiveQuadToRelative(7.75f, 1.575f)
                quadToRelative(3.65f, 1.575f, 6.375f, 4.3f)
                quadToRelative(2.725f, 2.725f, 4.3f, 6.375f)
                quadTo(44.0f, 19.9f, 44.0f, 24.0f)
                reflectiveQuadToRelative(-1.575f, 7.75f)
                quadToRelative(-1.575f, 3.65f, -4.3f, 6.375f)
                quadToRelative(-2.725f, 2.725f, -6.375f, 4.3f)
                quadTo(28.1f, 44.0f, 24.0f, 44.0f)
                close()
                moveTo(24.0f, 24.0f)
                close()
                moveTo(24.0f, 41.0f)
                quadToRelative(7.0f, 0.0f, 12.0f, -5.0f)
                reflectiveQuadToRelative(5.0f, -12.0f)
                quadToRelative(0.0f, -7.0f, -5.0f, -12.0f)
                reflectiveQuadTo(24.0f, 7.0f)
                quadToRelative(-7.0f, 0.0f, -12.0f, 5.0f)
                reflectiveQuadTo(7.0f, 24.0f)
                quadToRelative(0.0f, 7.0f, 5.0f, 12.0f)
                reflectiveQuadToRelative(12.0f, 5.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
