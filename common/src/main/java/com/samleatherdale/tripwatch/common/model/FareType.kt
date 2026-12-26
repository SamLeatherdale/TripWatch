package com.samleatherdale.tripwatch.common.model

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.samleatherdale.tripwatch.common.R

enum class FareType(
    /** Untranslated English label kept for non-Context callers until Wave 2. */
    val label: String,
    /** Sent to the TfNSW API; must stay untranslated (`ADULT`/`SCHOLAR`/`SENIOR`/`CHILD`). */
    val person: String,
    val color: Color,
    @StringRes val labelRes: Int,
) {
    ADULT("Adult", "ADULT", Color(0xff313131), R.string.common_fare_adult),
    CONCESSION("Concession", "SCHOLAR", Color(0xff8d8c8c), R.string.common_fare_concession),
    SENIOR("Senior", "SENIOR", Color(0xfff5ba2b), R.string.common_fare_senior),
    CHILD("Youth", "CHILD", Color(0xff30933f), R.string.common_fare_child);

    fun getLabel(context: Context): String = context.getString(labelRes)
}
