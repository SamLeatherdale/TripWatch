package com.samleatherdale.trainwatch.presentation.components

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