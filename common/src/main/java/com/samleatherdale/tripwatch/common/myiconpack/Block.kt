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

val Block: ImageVector
    get() {
        if (_block != null) {
            return _block!!
        }
        _block = Builder(
            name = "Block", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(480.0f, 880.0f)
                quadToRelative(-83.0f, 0.0f, -156.0f, -31.5f)
                reflectiveQuadTo(197.0f, 763.0f)
                quadToRelative(-54.0f, -54.0f, -85.5f, -127.0f)
                reflectiveQuadTo(80.0f, 480.0f)
                quadToRelative(0.0f, -83.0f, 31.5f, -156.0f)
                reflectiveQuadTo(197.0f, 197.0f)
                quadToRelative(54.0f, -54.0f, 127.0f, -85.5f)
                reflectiveQuadTo(480.0f, 80.0f)
                quadToRelative(83.0f, 0.0f, 156.0f, 31.5f)
                reflectiveQuadTo(763.0f, 197.0f)
                quadToRelative(54.0f, 54.0f, 85.5f, 127.0f)
                reflectiveQuadTo(880.0f, 480.0f)
                quadToRelative(0.0f, 83.0f, -31.5f, 156.0f)
                reflectiveQuadTo(763.0f, 763.0f)
                quadToRelative(-54.0f, 54.0f, -127.0f, 85.5f)
                reflectiveQuadTo(480.0f, 880.0f)
                close()
                moveTo(480.0f, 820.0f)
                quadToRelative(142.375f, 0.0f, 241.188f, -98.812f)
                quadTo(820.0f, 622.375f, 820.0f, 480.0f)
                quadToRelative(0.0f, -60.662f, -21.0f, -116.831f)
                quadTo(778.0f, 307.0f, 740.0f, 261.0f)
                lineTo(261.0f, 740.0f)
                quadToRelative(45.0f, 39.0f, 101.493f, 59.5f)
                quadTo(418.987f, 820.0f, 480.0f, 820.0f)
                close()
                moveTo(221.0f, 699.0f)
                lineToRelative(478.0f, -478.0f)
                quadToRelative(-46.0f, -39.0f, -102.169f, -60.0f)
                reflectiveQuadTo(480.0f, 140.0f)
                quadToRelative(-142.375f, 0.0f, -241.188f, 98.812f)
                quadTo(140.0f, 337.625f, 140.0f, 480.0f)
                quadToRelative(0.0f, 61.013f, 22.0f, 117.506f)
                quadTo(184.0f, 654.0f, 221.0f, 699.0f)
                close()
            }
        }
            .build()
        return _block!!
    }

private var _block: ImageVector? = null
