package com.samleatherdale.tripwatch.wear.util

import com.google.firebase.Firebase
import com.google.firebase.analytics.ParametersBuilder
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.crashlytics.crashlytics

fun logEvent(name: String, block: ParametersBuilder.() -> Unit) =
    Firebase.analytics.logEvent(name, block)

fun recordException(e: Throwable) = Firebase.crashlytics.recordException(e)
