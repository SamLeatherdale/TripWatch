package com.samleatherdale.tripwatch.wear.ui.components

import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.lazy.*
import androidx.wear.compose.foundation.rememberActiveFocusRequester
import com.google.android.horologist.compose.navscaffold.ExperimentalHorologistComposeLayoutApi
import com.google.android.horologist.compose.rotaryinput.rotaryWithScroll
import com.google.android.horologist.compose.rotaryinput.rotaryWithSnap
import com.google.android.horologist.compose.rotaryinput.toRotaryScrollAdapter

// https://issuetracker.google.com/issues/252199194
@OptIn(ExperimentalHorologistComposeLayoutApi::class, ExperimentalWearFoundationApi::class)
@Composable
fun ScalingLazyColumnWithRotary(
    state: ScalingLazyListState,
    modifier: Modifier = Modifier,
    isPreview: Boolean = LocalInspectionMode.current,
    focusRequester: FocusRequester = rememberActiveFocusRequester(),
    scalingParams: ScalingParams = ScalingLazyColumnDefaults.scalingParams(),
    reverseLayout: Boolean = false,
    snap: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(
        space = 4.dp,
        alignment = if (!reverseLayout) Alignment.Top else Alignment.Bottom
    ),
    autoCentering: AutoCenteringParams = AutoCenteringParams(),
    content: ScalingLazyListScope.() -> Unit
) {
    val flingBehavior = if (snap) ScalingLazyColumnDefaults.snapFlingBehavior(
        state = state
    ) else ScrollableDefaults.flingBehavior()
    ScalingLazyColumn(
        modifier = if (snap) modifier.rotaryWithSnap(
            focusRequester = focusRequester,
            rotaryScrollAdapter = state.toRotaryScrollAdapter()
        ) else modifier.rotaryWithScroll(
            focusRequester = focusRequester,
            scrollableState = state
        ),
        state = state,
        reverseLayout = reverseLayout,
        scalingParams = scalingParams,
        flingBehavior = flingBehavior,
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = verticalArrangement,
        autoCentering = if (isPreview) null else autoCentering,
        content = content
    )
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}