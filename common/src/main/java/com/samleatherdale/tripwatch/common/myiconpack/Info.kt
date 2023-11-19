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

val Info: ImageVector
    get() {
        if (_info != null) {
            return _info!!
        }
        _info = Builder(
            name = "Info", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(453.0f, 680.0f)
                horizontalLineToRelative(60.0f)
                verticalLineToRelative(-240.0f)
                horizontalLineToRelative(-60.0f)
                verticalLineToRelative(240.0f)
                close()
                moveTo(479.982f, 366.0f)
                quadToRelative(14.018f, 0.0f, 23.518f, -9.2f)
                reflectiveQuadTo(513.0f, 334.0f)
                quadToRelative(0.0f, -14.45f, -9.482f, -24.225f)
                quadToRelative(-9.483f, -9.775f, -23.5f, -9.775f)
                quadToRelative(-14.018f, 0.0f, -23.518f, 9.775f)
                reflectiveQuadTo(447.0f, 334.0f)
                quadToRelative(0.0f, 13.6f, 9.482f, 22.8f)
                quadToRelative(9.483f, 9.2f, 23.5f, 9.2f)
                close()
                moveTo(480.266f, 880.0f)
                quadToRelative(-82.734f, 0.0f, -155.5f, -31.5f)
                reflectiveQuadToRelative(-127.266f, -86.0f)
                quadToRelative(-54.5f, -54.5f, -86.0f, -127.341f)
                quadTo(80.0f, 562.319f, 80.0f, 479.5f)
                quadToRelative(0.0f, -82.819f, 31.5f, -155.659f)
                quadTo(143.0f, 251.0f, 197.5f, 197.0f)
                reflectiveQuadToRelative(127.341f, -85.5f)
                quadTo(397.681f, 80.0f, 480.5f, 80.0f)
                quadToRelative(82.819f, 0.0f, 155.659f, 31.5f)
                quadTo(709.0f, 143.0f, 763.0f, 197.0f)
                reflectiveQuadToRelative(85.5f, 127.0f)
                quadTo(880.0f, 397.0f, 880.0f, 479.734f)
                quadToRelative(0.0f, 82.734f, -31.5f, 155.5f)
                reflectiveQuadTo(763.0f, 762.316f)
                quadToRelative(-54.0f, 54.316f, -127.0f, 86.0f)
                quadTo(563.0f, 880.0f, 480.266f, 880.0f)
                close()
                moveTo(480.5f, 820.0f)
                quadTo(622.0f, 820.0f, 721.0f, 720.5f)
                reflectiveQuadToRelative(99.0f, -241.0f)
                quadTo(820.0f, 338.0f, 721.188f, 239.0f)
                quadTo(622.375f, 140.0f, 480.0f, 140.0f)
                quadToRelative(-141.0f, 0.0f, -240.5f, 98.812f)
                quadTo(140.0f, 337.625f, 140.0f, 480.0f)
                quadToRelative(0.0f, 141.0f, 99.5f, 240.5f)
                reflectiveQuadToRelative(241.0f, 99.5f)
                close()
                moveTo(480.0f, 480.0f)
                close()
            }
        }
            .build()
        return _info!!
    }

private var _info: ImageVector? = null
