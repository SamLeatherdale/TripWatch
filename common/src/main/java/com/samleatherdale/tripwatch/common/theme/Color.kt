package com.samleatherdale.tripwatch.common.theme

import androidx.compose.ui.graphics.Color

val Purple200 = Color(0xFFBB86FC)
val Purple700 = Color(0xFF3700B3)
val Yellow400 = Color(0xFFFFEE58)
val Yellow700 = Color(0xFFFBC02D)
val Orange100 = Color(0xFFFFE0B2)
val Orange300 = Color(0xFFFFB74D)
val Orange400 = Color(0xFFFFA726)
val Orange600 = Color(0xFFFB8C00)
val Orange800 = Color(0xFFD84315)
val Orange850 = Color(0xFFF79210)
val Green200 = Color(0xFFA5D6A7)
val Green500 = Color(0xFF4CAF50)
val Blue200 = Color(0xFF9FA8DA)
val Blue400 = Color(0xFF5C6BC0)
val Blue500 = Color(0xFF3F51B5)
val Blue900 = Color(0xFF0D47A1)
val Teal200 = Color(0xFF03DAC5)
val Red400 = Color(0xFFCF6679)
val Red500 = Color(0xFFF44336)

val launcherBackgroundColor = Color(0xFF282828)
val warningColor = Orange600
val errorColor = Red500

data class FgBgColor(val fg: Color, val bg: Color = fg) {
    companion object {
        val VeryLate = FgBgColor(Red500)
        val Late = FgBgColor(Orange850)
        val BitLate = FgBgColor(Yellow400)
        val Early = FgBgColor(Blue200, Blue500)
        val OnTime = FgBgColor(Green200, Green500)
    }
}

val metroColor = Color(0xFF05969f)
val trainColor = Color(245, 137, 31)
val busColor = Color(0, 182, 241)
val lightRailColor = Color(228, 3, 46)
val ferryColor = Color(90, 175, 49)
val coachColor = Color(116, 34, 131)
val schoolBusColor = Color(0, 215, 247)

