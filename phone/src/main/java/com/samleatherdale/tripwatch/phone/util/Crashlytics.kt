package com.samleatherdale.tripwatch.phone.util

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.crashlytics

fun recordException(e: Throwable) {
    Firebase.crashlytics.recordException(e)
}