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

val History: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "History", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(23.85f, 42.0f)
                quadToRelative(-7.45f, 0.0f, -12.65f, -5.275f)
                reflectiveQuadTo(6.0f, 23.95f)
                horizontalLineToRelative(3.0f)
                quadToRelative(0.0f, 6.25f, 4.3f, 10.65f)
                reflectiveQuadTo(23.85f, 39.0f)
                quadToRelative(6.35f, 0.0f, 10.75f, -4.45f)
                reflectiveQuadToRelative(4.4f, -10.8f)
                quadToRelative(0.0f, -6.2f, -4.45f, -10.475f)
                quadTo(30.1f, 9.0f, 23.85f, 9.0f)
                quadToRelative(-3.4f, 0.0f, -6.375f, 1.55f)
                reflectiveQuadToRelative(-5.175f, 4.1f)
                horizontalLineToRelative(5.25f)
                verticalLineToRelative(3.0f)
                lineTo(7.1f, 17.65f)
                lineTo(7.1f, 7.25f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(5.3f)
                quadToRelative(2.6f, -3.05f, 6.175f, -4.8f)
                quadTo(19.85f, 6.0f, 23.85f, 6.0f)
                quadToRelative(3.75f, 0.0f, 7.05f, 1.4f)
                reflectiveQuadToRelative(5.775f, 3.825f)
                quadToRelative(2.475f, 2.425f, 3.9f, 5.675f)
                quadTo(42.0f, 20.15f, 42.0f, 23.9f)
                reflectiveQuadToRelative(-1.425f, 7.05f)
                quadToRelative(-1.425f, 3.3f, -3.9f, 5.75f)
                quadToRelative(-2.475f, 2.45f, -5.775f, 3.875f)
                quadTo(27.6f, 42.0f, 23.85f, 42.0f)
                close()
                moveTo(30.25f, 32.15f)
                lineTo(22.55f, 24.55f)
                verticalLineToRelative(-10.7f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(9.45f)
                lineTo(32.4f, 30.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
