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

val ListGo: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "ListGo", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(5.0f, 31.5f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(15.3f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(5.0f, 23.25f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.65f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(5.0f, 15.0f)
                verticalLineToRelative(-3.0f)
                horizontalLineToRelative(23.65f)
                verticalLineToRelative(3.0f)
                close()
                moveTo(32.1f, 42.0f)
                lineTo(32.1f, 25.9f)
                lineTo(43.0f, 33.95f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
