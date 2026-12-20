package com.samleatherdale.tripwatch.phone.ui.theme

import android.app.Activity
import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.view.WindowCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class TripWatchThemeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(sdk = [28], qualifiers = "night")
    fun api28DarkMode_keepsLightSystemBarsToMatchLightFallbackTheme() {
        var activity: Activity? = null
        composeRule.setContent {
            val view = androidx.compose.ui.platform.LocalView.current
            activity = view.context as? Activity
            TripWatchTheme(darkTheme = null, dynamicColor = true) {}
        }
        composeRule.waitForIdle()

        val controller = WindowCompat.getInsetsController(activity!!.window, activity!!.window.decorView)
        assertTrue(controller.isAppearanceLightStatusBars)
        assertTrue(controller.isAppearanceLightNavigationBars)
    }

    @Test
    @Config(sdk = [34], qualifiers = "night")
    fun api34DarkMode_usesDarkSystemBarAppearance() {
        var activity: Activity? = null
        composeRule.setContent {
            val view = androidx.compose.ui.platform.LocalView.current
            activity = view.context as? Activity
            TripWatchTheme(darkTheme = null, dynamicColor = true) {}
        }
        composeRule.waitForIdle()

        val controller = WindowCompat.getInsetsController(activity!!.window, activity!!.window.decorView)
        assertFalse(controller.isAppearanceLightStatusBars)
        assertFalse(controller.isAppearanceLightNavigationBars)
    }

    @Test
    @Config(sdk = [34], qualifiers = "notnight")
    fun api34LightMode_usesLightSystemBarAppearance() {
        var activity: Activity? = null
        composeRule.setContent {
            val view = androidx.compose.ui.platform.LocalView.current
            activity = view.context as? Activity
            TripWatchTheme(darkTheme = null, dynamicColor = true) {}
        }
        composeRule.waitForIdle()

        val controller = WindowCompat.getInsetsController(activity!!.window, activity!!.window.decorView)
        assertTrue(controller.isAppearanceLightStatusBars)
        assertTrue(controller.isAppearanceLightNavigationBars)
    }

    @Test
    @Config(sdk = [34], qualifiers = "notnight")
    fun explicitDarkThemeOverride_setsDarkSystemBarsEvenInLightSystemMode() {
        var activity: Activity? = null
        composeRule.setContent {
            val view = androidx.compose.ui.platform.LocalView.current
            activity = view.context as? Activity
            TripWatchTheme(darkTheme = true, dynamicColor = false) {}
        }
        composeRule.waitForIdle()

        val controller = WindowCompat.getInsetsController(activity!!.window, activity!!.window.decorView)
        assertFalse(controller.isAppearanceLightStatusBars)
        assertFalse(controller.isAppearanceLightNavigationBars)
    }
}
