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

val ListCross: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "ListCross", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(28.55f, 44.0f)
                lineToRelative(-2.15f, -2.15f)
                lineToRelative(5.7f, -5.65f)
                lineToRelative(-5.7f, -5.65f)
                lineToRelative(2.15f, -2.15f)
                lineToRelative(5.65f, 5.7f)
                lineToRelative(5.65f, -5.7f)
                lineTo(42.0f, 30.55f)
                lineToRelative(-5.7f, 5.65f)
                lineToRelative(5.7f, 5.65f)
                lineTo(39.85f, 44.0f)
                lineToRelative(-5.65f, -5.7f)
                close()
                moveTo(6.0f, 31.5f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(15.0f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(6.0f, 23.25f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.5f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(6.0f, 15.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.5f)
                verticalLineToRelative(3.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
