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

val ListCheck: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "ListCheck", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(6.0f, 31.45f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(15.3f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(6.0f, 23.2f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.65f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(6.0f, 14.95f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.65f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(32.6f, 37.95f)
                lineTo(25.8f, 31.15f)
                lineTo(27.9f, 29.0f)
                lineToRelative(4.7f, 4.65f)
                lineToRelative(9.25f, -9.25f)
                lineTo(44.0f, 26.55f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
