package com.samleatherdale.tripwatch.wear.ui.theme

import androidx.compose.ui.graphics.vector.ImageVector
import com.samleatherdale.tripwatch.common.icons.TransferWithinAStation
import com.samleatherdale.tripwatch.common.icons.Walk
import com.samleatherdale.tripwatch.common.model.TransportMode

fun getTransportModeIcon(mode: TransportMode?): ImageVector? {
    if (mode === TransportMode.WALK) {
        return Walk
    }
    if (mode === TransportMode.CHANGE) {
        return TransferWithinAStation
    }
    return null
}