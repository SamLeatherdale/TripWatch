package com.samleatherdale.tripwatch.wear.ui.activity

import com.google.android.horologist.compose.ambient.AmbientState
import com.google.android.horologist.compose.ambient.AmbientStateUpdate

fun AmbientStateUpdate.isAmbient() = ambientState is AmbientState.Ambient