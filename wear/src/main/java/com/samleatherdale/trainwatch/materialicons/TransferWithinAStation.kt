package com.samleatherdale.trainwatch.materialicons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType.Companion.NonZero
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Butt
import androidx.compose.ui.graphics.StrokeJoin.Companion.Miter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val TransferWithinAStation: ImageVector
    get() {
        if (imageVector != null) {
            return imageVector!!
        }
        imageVector = Builder(
            name = "TransferWithinAStation", defaultWidth = 48.0.dp,
            defaultHeight = 48.0.dp, viewportWidth = 48.0f, viewportHeight = 48.0f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF000000)), stroke = null, strokeLineWidth = 0.0f,
                strokeLineCap = Butt, strokeLineJoin = Miter, strokeLineMiter = 4.0f,
                pathFillType = NonZero
            ) {
                moveToRelative(6.25f, 46.0f)
                lineToRelative(5.7f, -29.3f)
                lineToRelative(-4.9f, 2.15f)
                verticalLineToRelative(6.7f)
                horizontalLineToRelative(-3.0f)
                verticalLineToRelative(-8.7f)
                lineToRelative(9.4f, -4.05f)
                quadToRelative(1.35f, -0.6f, 2.925f, -0.325f)
                quadToRelative(1.575f, 0.275f, 2.375f, 1.575f)
                lineToRelative(2.1f, 3.3f)
                quadToRelative(1.4f, 2.25f, 3.575f, 3.725f)
                quadTo(26.6f, 22.55f, 29.45f, 22.55f)
                verticalLineToRelative(3.0f)
                quadToRelative(-3.0f, 0.0f, -5.75f, -1.4f)
                reflectiveQuadToRelative(-4.85f, -4.55f)
                lineToRelative(-1.95f, 7.65f)
                lineToRelative(4.45f, 4.15f)
                lineTo(21.35f, 46.0f)
                horizontalLineToRelative(-3.0f)
                lineTo(18.35f, 34.05f)
                lineToRelative(-5.2f, -4.95f)
                lineTo(9.35f, 46.0f)
                close()
                moveTo(18.75f, 10.3f)
                quadToRelative(-1.5f, 0.0f, -2.575f, -1.075f)
                quadTo(15.1f, 8.15f, 15.1f, 6.65f)
                quadToRelative(0.0f, -1.5f, 1.075f, -2.575f)
                quadTo(17.25f, 3.0f, 18.75f, 3.0f)
                quadToRelative(1.5f, 0.0f, 2.575f, 1.075f)
                quadTo(22.4f, 5.15f, 22.4f, 6.65f)
                quadToRelative(0.0f, 1.5f, -1.075f, 2.575f)
                quadTo(20.25f, 10.3f, 18.75f, 10.3f)
                close()
                moveTo(39.25f, 45.95f)
                lineTo(37.5f, 44.2f)
                lineToRelative(1.75f, -1.75f)
                lineTo(28.0f, 42.45f)
                verticalLineToRelative(-2.5f)
                horizontalLineToRelative(11.25f)
                lineTo(37.5f, 38.2f)
                lineToRelative(1.75f, -1.75f)
                lineTo(44.0f, 41.2f)
                close()
                moveTo(32.75f, 37.15f)
                lineTo(28.0f, 32.4f)
                lineToRelative(4.75f, -4.75f)
                lineToRelative(1.75f, 1.75f)
                lineToRelative(-1.75f, 1.75f)
                lineTo(44.0f, 31.15f)
                verticalLineToRelative(2.5f)
                lineTo(32.75f, 33.65f)
                lineToRelative(1.75f, 1.75f)
                close()
            }
        }
            .build()
        return imageVector!!
    }

private var imageVector: ImageVector? = null
