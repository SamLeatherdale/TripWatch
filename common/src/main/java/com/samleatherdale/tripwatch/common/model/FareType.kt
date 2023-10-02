package com.samleatherdale.tripwatch.common.model

import androidx.compose.ui.graphics.Color

enum class FareType(val label: String, val person: String, val color: Color) {
    ADULT("Adult", "ADULT", Color(0xff313131)),
    CONCESSION("Concession", "SCHOLAR", Color(0xff8d8c8c)),
    SENIOR("Senior", "SENIOR", Color(0xfff5ba2b)),
    CHILD("Youth", "CHILD", Color(0xff30933f)),
}