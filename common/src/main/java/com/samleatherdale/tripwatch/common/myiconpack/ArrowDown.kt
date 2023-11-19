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

val ArrowDown: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "ArrowDown", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(24.0f, 40.0f)
                lineTo(8.0f, 24.0f)
                lineToRelative(2.1f, -2.1f)
                lineToRelative(12.4f, 12.4f)
                verticalLineTo(8.0f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(26.3f)
                lineToRelative(12.4f, -12.4f)
                lineTo(40.0f, 24.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
