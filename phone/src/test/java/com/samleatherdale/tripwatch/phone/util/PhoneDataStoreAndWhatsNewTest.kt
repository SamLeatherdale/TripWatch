package com.samleatherdale.tripwatch.phone.util

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.samleatherdale.tripwatch.phone.BuildConfig
import com.samleatherdale.tripwatch.phone.PhoneApp
import com.samleatherdale.tripwatch.phone.R
import com.samleatherdale.tripwatch.phone.ui.activity.main.WhatsNewModal
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(application = PhoneApp::class, sdk = [34])
class PhoneDataStoreAndWhatsNewTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val app: PhoneApp
        get() = RuntimeEnvironment.getApplication() as PhoneApp

    @Before
    fun clearDataStore() = runTest {
        app.dataStore.edit { it.clear() }
    }

    @Test
    fun dataStore_readsNullInitiallyAndPersistsLaunchedVersionCode() = runTest {
        assertNull(app.dataStore.getLaunchedVersionCode())

        app.dataStore.setLaunchedVersionCode(1080)
        assertEquals(1080, app.dataStore.getLaunchedVersionCode())
    }

    @Test
    fun whatsNewModal_upgradeFrom1080_showsMessagesStoresCurrentVersionAndDismisses() = runTest {
        app.dataStore.setLaunchedVersionCode(1080)

        composeRule.setContent { WhatsNewModal() }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(app.getString(R.string.whats_new_title))
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText(app.getString(R.string.whats_new_title)).assertIsDisplayed()
        composeRule.onNodeWithText(app.getString(R.string.whats_new_1121_menu_title))
            .assertIsDisplayed()
        composeRule.onNodeWithText(app.getString(R.string.whats_new_1113_mode_filters_title))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(app.getString(R.string.whats_new_1097_schedule_title))
            .performScrollTo()
            .assertIsDisplayed()
        // Wait without blocking the main dispatcher so LaunchedEffect can finish persisting.
        var persistedVersion: Int? = null
        composeRule.waitUntil(timeoutMillis = 5_000) {
            persistedVersion = runBlocking {
                app.dataStore.data.first()[PREF_KEY_LAUNCHED_VERSION_CODE]
            }
            persistedVersion == BuildConfig.VERSION_CODE
        }
        assertEquals(BuildConfig.VERSION_CODE, persistedVersion)

        composeRule.onNodeWithText(app.getString(R.string.action_ok)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(app.getString(R.string.whats_new_title)).assertDoesNotExist()
    }

    @Test
    fun whatsNewModal_whenAlreadyOnCurrentVersion_staysHidden() = runTest {
        app.dataStore.setLaunchedVersionCode(BuildConfig.VERSION_CODE)

        composeRule.setContent { WhatsNewModal() }
        composeRule.waitForIdle()

        composeRule.onNodeWithText(app.getString(R.string.whats_new_title)).assertDoesNotExist()
    }
}
