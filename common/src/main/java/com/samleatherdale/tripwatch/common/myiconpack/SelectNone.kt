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
import com.samleatherdale.tripwatch.common.MyIconPack

public val MyIconPack.SelectNone: ImageVector
    get() {
        if (_selectNone != null) {
            return _selectNone!!
        }
        _selectNone = Builder(
            name = "SelectNone", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp,
            viewportWidth = 960.0f, viewportHeight = 960.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(493.846f, 819.999f)
                lineToRelative(-42.153f, -42.153f)
                lineToRelative(142.0f, -142.0f)
                lineToRelative(-142.0f, -142.0f)
                lineToRelative(42.153f, -42.153f)
                lineToRelative(142.0f, 142.0f)
                lineToRelative(142.0f, -142.0f)
                lineToRelative(42.153f, 42.153f)
                lineToRelative(-142.0f, 142.0f)
                lineToRelative(142.0f, 142.0f)
                lineToRelative(-42.153f, 42.153f)
                lineToRelative(-142.0f, -142.0f)
                lineToRelative(-142.0f, 142.0f)
                close()
                moveTo(293.847f, 819.999f)
                verticalLineToRelative(-64.615f)
                horizontalLineToRelative(64.614f)
                verticalLineToRelative(64.615f)
                horizontalLineToRelative(-64.614f)
                close()
                moveTo(204.616f, 204.616f)
                horizontalLineToRelative(-64.615f)
                quadToRelative(0.0f, -26.654f, 18.981f, -45.634f)
                quadToRelative(18.98f, -18.981f, 45.634f, -18.981f)
                verticalLineToRelative(64.615f)
                close()
                moveTo(293.847f, 204.616f)
                verticalLineToRelative(-64.615f)
                horizontalLineToRelative(64.614f)
                verticalLineToRelative(64.615f)
                horizontalLineToRelative(-64.614f)
                close()
                moveTo(447.693f, 204.616f)
                verticalLineToRelative(-64.615f)
                horizontalLineToRelative(64.614f)
                verticalLineToRelative(64.615f)
                horizontalLineToRelative(-64.614f)
                close()
                moveTo(601.539f, 204.616f)
                verticalLineToRelative(-64.615f)
                horizontalLineToRelative(64.614f)
                verticalLineToRelative(64.615f)
                horizontalLineToRelative(-64.614f)
                close()
                moveTo(755.384f, 204.616f)
                verticalLineToRelative(-64.615f)
                quadToRelative(26.654f, 0.0f, 45.634f, 18.981f)
                quadToRelative(18.981f, 18.98f, 18.981f, 45.634f)
                horizontalLineToRelative(-64.615f)
                close()
                moveTo(204.616f, 755.384f)
                verticalLineToRelative(64.615f)
                quadToRelative(-26.654f, 0.0f, -45.634f, -18.981f)
                quadToRelative(-18.981f, -18.98f, -18.981f, -45.634f)
                horizontalLineToRelative(64.615f)
                close()
                moveTo(140.001f, 666.153f)
                verticalLineToRelative(-64.614f)
                horizontalLineToRelative(64.615f)
                verticalLineToRelative(64.614f)
                horizontalLineToRelative(-64.615f)
                close()
                moveTo(140.001f, 512.307f)
                verticalLineToRelative(-64.614f)
                horizontalLineToRelative(64.615f)
                verticalLineToRelative(64.614f)
                horizontalLineToRelative(-64.615f)
                close()
                moveTo(140.001f, 358.461f)
                verticalLineToRelative(-64.614f)
                horizontalLineToRelative(64.615f)
                verticalLineToRelative(64.614f)
                horizontalLineToRelative(-64.615f)
                close()
                moveTo(755.384f, 358.461f)
                verticalLineToRelative(-64.614f)
                horizontalLineToRelative(64.615f)
                verticalLineToRelative(64.614f)
                horizontalLineToRelative(-64.615f)
                close()
            }
        }
            .build()
        return _selectNone!!
    }

private var _selectNone: ImageVector? = null
