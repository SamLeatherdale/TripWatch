package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.geometry.center

val DiamondShape = GenericShape { size, _ ->
    // Top
    moveTo(size.width / 2f, 0f)
    // Right
    lineTo(size.width, size.height / 2f)
    // Bottom
    lineTo(size.width / 2f, size.height)
    // Left
    lineTo(0f, size.height / 2f)
    // Top
    lineTo(size.width / 2f, 0f)
}

val ForwardTriangleShape = GenericShape { size, _ ->
    // Top
    moveTo(0f, 0f)
    // Right
    lineTo(size.width, size.height)
    // Bottom
    lineTo(0f, size.height)
    // Left
    lineTo(0f, 0f)
}

val BackwardTriangleShape = GenericShape { size, _ ->
    // Top
    moveTo(size.width, 0f)
    // Right
    lineTo(size.width, size.height)
    // Bottom
    lineTo(0f, size.height)
    // Top
    lineTo(size.width, 0f)
}

fun crossShape(thickness: Float) = GenericShape { size, _ ->
    val halfThickness = thickness / 2
    // Make an x shape
    // Top left to center
    moveTo(0f + halfThickness, 0f - halfThickness)
    lineTo(size.center.x, size.center.y - thickness)
    // Center to top right
    lineTo(size.width - halfThickness, 0f - halfThickness)
    lineTo(size.width + halfThickness, 0f + halfThickness)
    // Top right to center
    lineTo(size.center.x + thickness, size.center.y)
    // Center to bottom right
    lineTo(size.width + halfThickness, size.height - halfThickness)
    lineTo(size.width - halfThickness, size.height + halfThickness)
    // Bottom right to center
    lineTo(size.center.x, size.center.y + thickness)
    // Center to bottom left
    lineTo(0f + halfThickness, size.height + halfThickness)
    lineTo(0f - halfThickness, size.height - halfThickness)
    // Bottom left to center
    lineTo(size.center.x - thickness, size.center.y)
    // Center to top left
    lineTo(0f - halfThickness, 0f + halfThickness)
}