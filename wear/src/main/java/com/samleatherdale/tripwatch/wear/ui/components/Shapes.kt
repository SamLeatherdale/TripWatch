package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.shape.GenericShape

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