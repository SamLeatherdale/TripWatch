package com.samleatherdale.trainwatch.presentation.theme

import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.common.model.TransportMode
import com.samleatherdale.trainwatch.materialicons.TransferWithinAStation
import com.samleatherdale.trainwatch.materialicons.Walk

fun getTransportModeIcon(mode: TransportMode?): ImageVector? {
    if (mode === TransportMode.WALK) {
        return Walk
    }
    if (mode === TransportMode.CHANGE) {
        return TransferWithinAStation
    }
    return null
}