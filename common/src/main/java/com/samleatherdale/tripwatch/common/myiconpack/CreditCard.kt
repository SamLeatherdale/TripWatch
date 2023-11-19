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

val CreditCard: ImageVector
    get() {
        if (_creditCard != null) {
            return _creditCard!!
        }
        _creditCard = Builder(
            name = "CreditCard", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(859.999f, 252.309f)
                verticalLineToRelative(455.382f)
                quadToRelative(0.0f, 30.308f, -21.0f, 51.308f)
                reflectiveQuadToRelative(-51.308f, 21.0f)
                lineTo(172.309f, 779.999f)
                quadToRelative(-30.308f, 0.0f, -51.308f, -21.0f)
                reflectiveQuadToRelative(-21.0f, -51.308f)
                verticalLineToRelative(-455.382f)
                quadToRelative(0.0f, -30.308f, 21.0f, -51.308f)
                reflectiveQuadToRelative(51.308f, -21.0f)
                horizontalLineToRelative(615.382f)
                quadToRelative(30.308f, 0.0f, 51.308f, 21.0f)
                reflectiveQuadToRelative(21.0f, 51.308f)
                close()
                moveTo(160.0f, 336.155f)
                horizontalLineToRelative(640.0f)
                verticalLineToRelative(-83.846f)
                quadToRelative(0.0f, -4.616f, -3.846f, -8.463f)
                quadToRelative(-3.847f, -3.846f, -8.463f, -3.846f)
                lineTo(172.309f, 240.0f)
                quadToRelative(-4.616f, 0.0f, -8.463f, 3.846f)
                quadToRelative(-3.846f, 3.847f, -3.846f, 8.463f)
                verticalLineToRelative(83.846f)
                close()
                moveTo(160.0f, 463.845f)
                verticalLineToRelative(243.846f)
                quadToRelative(0.0f, 4.616f, 3.846f, 8.463f)
                quadToRelative(3.847f, 3.846f, 8.463f, 3.846f)
                horizontalLineToRelative(615.382f)
                quadToRelative(4.616f, 0.0f, 8.463f, -3.846f)
                quadToRelative(3.846f, -3.847f, 3.846f, -8.463f)
                verticalLineToRelative(-243.846f)
                lineTo(160.0f, 463.845f)
                close()
                moveTo(160.0f, 720.0f)
                verticalLineToRelative(-480.0f)
                verticalLineToRelative(480.0f)
                close()
            }
        }
            .build()
        return _creditCard!!
    }

private var _creditCard: ImageVector? = null
