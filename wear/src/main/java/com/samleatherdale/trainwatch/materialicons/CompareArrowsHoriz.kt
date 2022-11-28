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

val CompareArrowsHoriz: ImageVector
    get() {
        if (compareArrowsHoriz != null) {
            return compareArrowsHoriz!!
        }
        compareArrowsHoriz = Builder(
            name = "CompareArrowsHoriz", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(15.85f, 40.0f)
                lineToRelative(-2.1f, -2.1f)
                lineToRelative(6.05f, -6.05f)
                lineTo(4.0f, 31.85f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(15.8f)
                lineToRelative(-6.05f, -6.05f)
                lineToRelative(2.1f, -2.1f)
                lineToRelative(9.65f, 9.65f)
                close()
                moveTo(32.15f, 27.3f)
                lineTo(22.5f, 17.65f)
                lineTo(32.15f, 8.0f)
                lineToRelative(2.1f, 2.1f)
                lineToRelative(-6.05f, 6.05f)
                lineTo(44.0f, 16.15f)
                verticalLineToRelative(3.0f)
                lineTo(28.2f, 19.15f)
                lineToRelative(6.05f, 6.05f)
                close()
            }
        }
            .build()
        return compareArrowsHoriz!!
    }

private var compareArrowsHoriz: ImageVector? = null
