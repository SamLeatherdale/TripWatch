package com.samleatherdale.tripwatch.wear.ui.components

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.compose.rotaryinput.RotaryScrollAdapter

@OptIn(ExperimentalHorologistApi::class, ExperimentalFoundationApi::class)
fun PagerState.toRotaryScrollAdapter(): RotaryScrollAdapter {
    return PagerStateRotaryScrollAdapter(this)
}

@OptIn(ExperimentalHorologistApi::class, ExperimentalFoundationApi::class)
private class PagerStateRotaryScrollAdapter(override val scrollableState: PagerState) :
    RotaryScrollAdapter {
    override fun averageItemSize(): Float {
        return scrollableState.layoutInfo.pageSize.toFloat()
    }

    override fun currentItemIndex(): Int {
        Log.v("PagerStateRotaryScrollAdapter", "currentItemIndex: ${scrollableState.currentPage}")
        return scrollableState.currentPage
    }

    override fun currentItemOffset(): Float {
        Log.v(
            "PagerStateRotaryScrollAdapter",
            "currentItemOffset: ${scrollableState.currentPageOffsetFraction}"
        )
        return scrollableState.currentPageOffsetFraction
    }

    override fun totalItemsCount(): Int {
        Log.v("PagerStateRotaryScrollAdapter", "totalItemsCount: ${scrollableState.pageCount}")
        return scrollableState.pageCount
    }
}
