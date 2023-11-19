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

val PlatformSign: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "PlatformSign", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(19.4f, 10.3f)
                quadToRelative(-1.5f, 0.0f, -2.575f, -1.075f)
                quadTo(15.75f, 8.15f, 15.75f, 6.65f)
                quadToRelative(0.0f, -1.5f, 1.075f, -2.575f)
                quadTo(17.9f, 3.0f, 19.4f, 3.0f)
                quadToRelative(1.5f, 0.0f, 2.575f, 1.075f)
                quadTo(23.05f, 5.15f, 23.05f, 6.65f)
                quadToRelative(0.0f, 1.5f, -1.075f, 2.575f)
                quadTo(20.9f, 10.3f, 19.4f, 10.3f)
                close()
                moveTo(6.3f, 46.0f)
                lineToRelative(5.85f, -29.45f)
                lineTo(7.0f, 18.85f)
                verticalLineToRelative(6.65f)
                lineTo(4.0f, 25.5f)
                verticalLineToRelative(-8.65f)
                lineToRelative(9.6f, -4.05f)
                quadToRelative(1.5f, -0.65f, 3.1f, -0.325f)
                reflectiveQuadToRelative(2.4f, 1.575f)
                lineToRelative(2.1f, 3.3f)
                quadToRelative(1.5f, 2.4f, 3.775f, 3.775f)
                reflectiveQuadTo(30.05f, 22.5f)
                verticalLineToRelative(3.0f)
                quadToRelative(-3.3f, 0.0f, -5.975f, -1.525f)
                reflectiveQuadTo(19.2f, 19.4f)
                lineToRelative(-2.05f, 7.8f)
                lineToRelative(4.6f, 4.15f)
                lineTo(21.75f, 46.0f)
                horizontalLineToRelative(-3.0f)
                lineTo(18.75f, 34.0f)
                lineToRelative(-5.4f, -4.9f)
                lineTo(9.4f, 46.0f)
                close()
                moveTo(34.0f, 46.0f)
                lineTo(34.0f, 17.75f)
                horizontalLineToRelative(-7.5f)
                lineTo(26.5f, 4.0f)
                lineTo(44.0f, 4.0f)
                verticalLineToRelative(13.75f)
                horizontalLineToRelative(-7.5f)
                lineTo(36.5f, 46.0f)
                close()
                moveTo(36.15f, 15.5f)
                lineTo(40.75f, 10.9f)
                lineTo(36.15f, 6.3f)
                lineTo(34.35f, 8.1f)
                lineTo(35.9f, 9.65f)
                horizontalLineToRelative(-6.55f)
                verticalLineToRelative(2.5f)
                horizontalLineToRelative(6.55f)
                lineToRelative(-1.55f, 1.55f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
