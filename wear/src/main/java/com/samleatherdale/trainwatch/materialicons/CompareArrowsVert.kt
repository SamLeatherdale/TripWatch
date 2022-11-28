package com.samleatherdale.trainwatch.materialicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val CompareArrowsVert: ImageVector
    get() {
        if (compareArrowsVert != null) {
            return compareArrowsVert!!
        }
        compareArrowsVert = Builder(
            name = "CompareArrowsVert",
            defaultWidth = 48.0.dp, defaultHeight = 48.0.dp, viewportWidth = 48.0f,
            viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(16.1f, 25.5f)
                lineTo(16.1f, 9.7f)
                lineToRelative(-6.0f, 6.0f)
                lineTo(8.0f, 13.6f)
                lineToRelative(9.65f, -9.65f)
                lineToRelative(9.65f, 9.65f)
                lineToRelative(-2.1f, 2.1f)
                lineToRelative(-6.1f, -6.05f)
                lineTo(19.1f, 25.5f)
                close()
                moveTo(30.35f, 43.95f)
                lineTo(20.7f, 34.25f)
                lineTo(22.8f, 32.2f)
                lineTo(28.8f, 38.2f)
                lineTo(28.8f, 22.4f)
                horizontalLineToRelative(3.0f)
                verticalLineToRelative(15.85f)
                lineToRelative(6.1f, -6.05f)
                lineToRelative(2.1f, 2.1f)
                close()
            }
        }
            .build()
        return compareArrowsVert!!
    }

private var compareArrowsVert: ImageVector? = null
