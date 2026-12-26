package com.samleatherdale.tripwatch.wear.ui.tile.layouts

import android.content.Context
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.material3.ButtonColors
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.primaryLayout
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.material3.textEdgeButton
import androidx.wear.protolayout.types.layoutString
import com.samleatherdale.tripwatch.wear.R
import com.samleatherdale.tripwatch.wear.ui.tile.WearTilePreviewAll
import com.samleatherdale.tripwatch.wear.ui.tile.components.getLaunchActivityClickable
import com.samleatherdale.tripwatch.wear.ui.tile.onPrimaryLayoutColor
import com.samleatherdale.tripwatch.wear.ui.tile.onSurfaceLayoutColor
import com.samleatherdale.tripwatch.wear.ui.tile.primaryLayoutColor

fun MaterialScope.emptyTileLayout(): LayoutElement {
    return primaryLayout(
        mainSlot = {
            text(
                text = context.getString(R.string.tile_empty_no_trips).layoutString,
                typography = Typography.BODY_LARGE,
                color = onSurfaceLayoutColor,
            )
        },
        bottomSlot = {
            textEdgeButton(
                onClick = getLaunchActivityClickable(context),
                colors = ButtonColors(
                    containerColor = primaryLayoutColor,
                    labelColor = onPrimaryLayoutColor,
                ),
                labelContent = {
                    text(text = context.getString(R.string.tile_empty_open_app).layoutString)
                }
            )
        }
    )
}

@WearTilePreviewAll
private fun emptyListTilePreview(context: Context) = TilePreviewDataCompat.singleEntry(context) {
    emptyTileLayout()
}
