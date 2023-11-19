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

val QrCodeScanner: ImageVector
    get() {
        if (_qrCodeScanner != null) {
            return _qrCodeScanner!!
        }
        _qrCodeScanner = Builder(
            name = "QrCodeScanner", defaultWidth = 48.0.dp, defaultHeight =
            48.0.dp, viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(80.0f, 253.0f)
                verticalLineToRelative(-173.0f)
                horizontalLineToRelative(173.0f)
                verticalLineToRelative(60.0f)
                lineTo(140.0f, 140.0f)
                verticalLineToRelative(113.0f)
                lineTo(80.0f, 253.0f)
                close()
                moveTo(80.0f, 880.0f)
                verticalLineToRelative(-173.0f)
                horizontalLineToRelative(60.0f)
                verticalLineToRelative(113.0f)
                horizontalLineToRelative(113.0f)
                verticalLineToRelative(60.0f)
                lineTo(80.0f, 880.0f)
                close()
                moveTo(707.0f, 880.0f)
                verticalLineToRelative(-60.0f)
                horizontalLineToRelative(113.0f)
                verticalLineToRelative(-113.0f)
                horizontalLineToRelative(60.0f)
                verticalLineToRelative(173.0f)
                lineTo(707.0f, 880.0f)
                close()
                moveTo(820.0f, 253.0f)
                verticalLineToRelative(-113.0f)
                lineTo(707.0f, 140.0f)
                verticalLineToRelative(-60.0f)
                horizontalLineToRelative(173.0f)
                verticalLineToRelative(173.0f)
                horizontalLineToRelative(-60.0f)
                close()
                moveTo(708.0f, 709.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(708.0f, 583.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(645.0f, 646.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(582.0f, 709.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(519.0f, 646.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(645.0f, 520.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(582.0f, 583.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(519.0f, 520.0f)
                horizontalLineToRelative(63.0f)
                verticalLineToRelative(63.0f)
                horizontalLineToRelative(-63.0f)
                verticalLineToRelative(-63.0f)
                close()
                moveTo(771.0f, 188.0f)
                verticalLineToRelative(252.0f)
                lineTo(519.0f, 440.0f)
                verticalLineToRelative(-252.0f)
                horizontalLineToRelative(252.0f)
                close()
                moveTo(440.0f, 520.0f)
                verticalLineToRelative(252.0f)
                lineTo(188.0f, 772.0f)
                verticalLineToRelative(-252.0f)
                horizontalLineToRelative(252.0f)
                close()
                moveTo(440.0f, 188.0f)
                verticalLineToRelative(252.0f)
                lineTo(188.0f, 440.0f)
                verticalLineToRelative(-252.0f)
                horizontalLineToRelative(252.0f)
                close()
                moveTo(390.0f, 722.0f)
                verticalLineToRelative(-152.0f)
                lineTo(238.0f, 570.0f)
                verticalLineToRelative(152.0f)
                horizontalLineToRelative(152.0f)
                close()
                moveTo(390.0f, 390.0f)
                verticalLineToRelative(-152.0f)
                lineTo(238.0f, 238.0f)
                verticalLineToRelative(152.0f)
                horizontalLineToRelative(152.0f)
                close()
                moveTo(721.0f, 390.0f)
                verticalLineToRelative(-152.0f)
                lineTo(569.0f, 238.0f)
                verticalLineToRelative(152.0f)
                horizontalLineToRelative(152.0f)
                close()
            }
        }
            .build()
        return _qrCodeScanner!!
    }

private var _qrCodeScanner: ImageVector? = null
