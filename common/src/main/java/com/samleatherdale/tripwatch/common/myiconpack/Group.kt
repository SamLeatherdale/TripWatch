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

val Group: ImageVector
    get() {
        if (_group != null) {
            return _group!!
        }
        _group = Builder(
            name = "Group", defaultWidth = 48.0.dp, defaultHeight = 48.0.dp,
            viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveTo(1.9f, 40.0f)
                verticalLineToRelative(-4.7f)
                quadToRelative(0.0f, -1.75f, 0.9f, -3.175f)
                quadTo(3.7f, 30.7f, 5.3f, 30.0f)
                quadToRelative(3.65f, -1.6f, 6.575f, -2.3f)
                quadTo(14.8f, 27.0f, 17.9f, 27.0f)
                quadToRelative(3.1f, 0.0f, 6.0f, 0.7f)
                reflectiveQuadToRelative(6.55f, 2.3f)
                quadToRelative(1.6f, 0.7f, 2.525f, 2.125f)
                quadToRelative(0.925f, 1.425f, 0.925f, 3.175f)
                lineTo(33.9f, 40.0f)
                close()
                moveTo(36.9f, 40.0f)
                verticalLineToRelative(-4.7f)
                quadToRelative(0.0f, -3.15f, -1.6f, -5.175f)
                reflectiveQuadToRelative(-4.2f, -3.275f)
                quadToRelative(3.45f, 0.4f, 6.5f, 1.175f)
                reflectiveQuadToRelative(4.95f, 1.775f)
                quadToRelative(1.65f, 0.95f, 2.6f, 2.35f)
                quadToRelative(0.95f, 1.4f, 0.95f, 3.15f)
                lineTo(46.1f, 40.0f)
                close()
                moveTo(17.9f, 23.95f)
                quadToRelative(-3.3f, 0.0f, -5.4f, -2.1f)
                quadToRelative(-2.1f, -2.1f, -2.1f, -5.4f)
                quadToRelative(0.0f, -3.3f, 2.1f, -5.4f)
                quadToRelative(2.1f, -2.1f, 5.4f, -2.1f)
                quadToRelative(3.3f, 0.0f, 5.4f, 2.1f)
                quadToRelative(2.1f, 2.1f, 2.1f, 5.4f)
                quadToRelative(0.0f, 3.3f, -2.1f, 5.4f)
                quadToRelative(-2.1f, 2.1f, -5.4f, 2.1f)
                close()
                moveTo(35.9f, 16.45f)
                quadToRelative(0.0f, 3.3f, -2.1f, 5.4f)
                quadToRelative(-2.1f, 2.1f, -5.4f, 2.1f)
                quadToRelative(-0.55f, 0.0f, -1.225f, -0.075f)
                reflectiveQuadTo(25.95f, 23.6f)
                quadToRelative(1.2f, -1.25f, 1.825f, -3.075f)
                quadToRelative(0.625f, -1.825f, 0.625f, -4.075f)
                reflectiveQuadToRelative(-0.625f, -3.975f)
                quadTo(27.15f, 10.75f, 25.95f, 9.3f)
                quadToRelative(0.55f, -0.15f, 1.225f, -0.25f)
                reflectiveQuadToRelative(1.225f, -0.1f)
                quadToRelative(3.3f, 0.0f, 5.4f, 2.1f)
                quadToRelative(2.1f, 2.1f, 2.1f, 5.4f)
                close()
                moveTo(4.9f, 37.0f)
                horizontalLineToRelative(26.0f)
                verticalLineToRelative(-1.7f)
                quadToRelative(0.0f, -0.8f, -0.475f, -1.55f)
                reflectiveQuadTo(29.25f, 32.7f)
                quadToRelative(-3.6f, -1.6f, -6.05f, -2.15f)
                quadToRelative(-2.45f, -0.55f, -5.3f, -0.55f)
                quadToRelative(-2.85f, 0.0f, -5.325f, 0.55f)
                reflectiveQuadTo(6.5f, 32.7f)
                quadToRelative(-0.7f, 0.3f, -1.15f, 1.05f)
                quadToRelative(-0.45f, 0.75f, -0.45f, 1.55f)
                close()
                moveTo(17.9f, 20.95f)
                quadToRelative(1.95f, 0.0f, 3.225f, -1.275f)
                quadTo(22.4f, 18.4f, 22.4f, 16.45f)
                quadToRelative(0.0f, -1.95f, -1.275f, -3.225f)
                quadTo(19.85f, 11.95f, 17.9f, 11.95f)
                quadToRelative(-1.95f, 0.0f, -3.225f, 1.275f)
                quadTo(13.4f, 14.5f, 13.4f, 16.45f)
                quadToRelative(0.0f, 1.95f, 1.275f, 3.225f)
                quadTo(15.95f, 20.95f, 17.9f, 20.95f)
                close()
                moveTo(17.9f, 37.0f)
                close()
                moveTo(17.9f, 16.45f)
                close()
            }
        }
            .build()
        return _group!!
    }

private var _group: ImageVector? = null
