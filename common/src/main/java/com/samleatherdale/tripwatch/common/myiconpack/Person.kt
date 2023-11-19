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

val Person: ImageVector
    get() {
        if (_person != null) {
            return _person!!
        }
        _person = Builder(
            name = "Person", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(24.0f, 23.95f)
                quadToRelative(-3.3f, 0.0f, -5.4f, -2.1f)
                quadToRelative(-2.1f, -2.1f, -2.1f, -5.4f)
                quadToRelative(0.0f, -3.3f, 2.1f, -5.4f)
                quadToRelative(2.1f, -2.1f, 5.4f, -2.1f)
                quadToRelative(3.3f, 0.0f, 5.4f, 2.1f)
                quadToRelative(2.1f, 2.1f, 2.1f, 5.4f)
                quadToRelative(0.0f, 3.3f, -2.1f, 5.4f)
                quadToRelative(-2.1f, 2.1f, -5.4f, 2.1f)
                close()
                moveTo(8.0f, 40.0f)
                verticalLineToRelative(-4.7f)
                quadToRelative(0.0f, -1.9f, 0.95f, -3.25f)
                reflectiveQuadTo(11.4f, 30.0f)
                quadToRelative(3.35f, -1.5f, 6.425f, -2.25f)
                quadTo(20.9f, 27.0f, 24.0f, 27.0f)
                quadToRelative(3.1f, 0.0f, 6.15f, 0.775f)
                quadToRelative(3.05f, 0.775f, 6.4f, 2.225f)
                quadToRelative(1.55f, 0.7f, 2.5f, 2.05f)
                quadToRelative(0.95f, 1.35f, 0.95f, 3.25f)
                lineTo(40.0f, 40.0f)
                close()
                moveTo(11.0f, 37.0f)
                horizontalLineToRelative(26.0f)
                verticalLineToRelative(-1.7f)
                quadToRelative(0.0f, -0.8f, -0.475f, -1.525f)
                quadToRelative(-0.475f, -0.725f, -1.175f, -1.075f)
                quadToRelative(-3.2f, -1.55f, -5.85f, -2.125f)
                quadTo(26.85f, 30.0f, 24.0f, 30.0f)
                reflectiveQuadToRelative(-5.55f, 0.575f)
                quadToRelative(-2.7f, 0.575f, -5.85f, 2.125f)
                quadToRelative(-0.7f, 0.35f, -1.15f, 1.075f)
                quadTo(11.0f, 34.5f, 11.0f, 35.3f)
                close()
                moveTo(24.0f, 20.95f)
                quadToRelative(1.95f, 0.0f, 3.225f, -1.275f)
                quadTo(28.5f, 18.4f, 28.5f, 16.45f)
                quadToRelative(0.0f, -1.95f, -1.275f, -3.225f)
                quadTo(25.95f, 11.95f, 24.0f, 11.95f)
                quadToRelative(-1.95f, 0.0f, -3.225f, 1.275f)
                quadTo(19.5f, 14.5f, 19.5f, 16.45f)
                quadToRelative(0.0f, 1.95f, 1.275f, 3.225f)
                quadTo(22.05f, 20.95f, 24.0f, 20.95f)
                close()
                moveTo(24.0f, 16.45f)
                close()
                moveTo(24.0f, 37.0f)
                close()
            }
        }
            .build()
        return _person!!
    }

private var _person: ImageVector? = null
