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

val NoRealtime: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "NoRealtime", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(527.0f, 840.0f)
                lineTo(413.0f, 547.0f)
                lineTo(120.0f, 433.0f)
                verticalLineToRelative(-43.0f)
                lineToRelative(217.0f, -81.0f)
                lineToRelative(-219.0f, -219.0f)
                lineToRelative(43.0f, -43.0f)
                lineToRelative(752.0f, 752.0f)
                lineToRelative(-43.0f, 43.0f)
                lineToRelative(-219.0f, -219.0f)
                lineToRelative(-81.0f, 217.0f)
                horizontalLineToRelative(-43.0f)
                close()
                moveTo(698.0f, 498.0f)
                lineTo(650.0f, 450.0f)
                lineTo(737.0f, 223.0f)
                lineTo(510.0f, 310.0f)
                lineTo(462.0f, 262.0f)
                lineTo(840.0f, 120.0f)
                lineTo(698.0f, 498.0f)
                close()
                moveTo(545.0f, 726.0f)
                lineToRelative(58.0f, -151.0f)
                lineToRelative(-218.0f, -218.0f)
                lineToRelative(-150.0f, 58.0f)
                lineToRelative(224.0f, 86.0f)
                lineToRelative(86.0f, 225.0f)
                close()
                moveTo(580.0f, 380.0f)
                close()
                moveTo(494.0f, 466.0f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
