package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.pager.PagerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * ScrollableState integration for Horizontal Pager
 * @see <a href="https://stackoverflow.com/questions/71702947/detecting-counter-clockwise-rotary-input-wear-os-jetpack-compose">StackOverflow</a>
 */
@OptIn(ExperimentalFoundationApi::class)
class PagerScrollHandler(
    private val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
    private val snapDelta: Float = 40f
) : ScrollableState {
    override val isScrollInProgress: Boolean
        get() = totalDelta != 0f

    override fun dispatchRawDelta(delta: Float): Float = scrollableState.dispatchRawDelta(delta)

    private var totalDelta = 0f

    private val scrollableState = ScrollableState { delta ->
        totalDelta += delta

        val offset = when {
            // tune to match device
            totalDelta > snapDelta -> 1

            totalDelta < -snapDelta -> -1

            else -> null
        }

        if (offset != null) {
            totalDelta = 0f
            val newTargetPage = pagerState.targetPage + offset
            if (newTargetPage in (0 until pagerState.pageCount)) {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(newTargetPage, 0f)
                }
            }
        }

        delta
    }

    override suspend fun scroll(
        scrollPriority: MutatePriority,
        block: suspend ScrollScope.() -> Unit
    ) {
        scrollableState.scroll(block = block)
    }
}
