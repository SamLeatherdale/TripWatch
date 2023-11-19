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

val Download: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "Download", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(11.0f, 40.0f)
                quadToRelative(-1.2f, 0.0f, -2.1f, -0.9f)
                quadTo(8.0f, 38.2f, 8.0f, 37.0f)
                verticalLineToRelative(-7.15f)
                horizontalLineToRelative(3.0f)
                lineTo(11.0f, 37.0f)
                horizontalLineToRelative(26.0f)
                verticalLineToRelative(-7.15f)
                horizontalLineToRelative(3.0f)
                lineTo(40.0f, 37.0f)
                quadToRelative(0.0f, 1.2f, -0.9f, 2.1f)
                quadToRelative(-0.9f, 0.9f, -2.1f, 0.9f)
                close()
                moveTo(24.0f, 32.35f)
                lineTo(14.35f, 22.7f)
                lineTo(16.5f, 20.55f)
                lineTo(22.5f, 26.55f)
                lineTo(22.5f, 8.0f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(18.55f)
                lineToRelative(6.0f, -6.0f)
                lineToRelative(2.15f, 2.15f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
