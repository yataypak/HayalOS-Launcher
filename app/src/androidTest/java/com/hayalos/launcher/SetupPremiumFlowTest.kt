package com.hayalos.launcher

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SetupPremiumFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun firstRunReviewsStepsAndKeepsProgressWhenGoingBack() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = ctx.getSharedPreferences("hayalos_permission_onboarding", Context.MODE_PRIVATE)
        val keys = listOf("permission_setup_completed", "setup_step_v4", "setup_reviewed_v4")
        val previous = prefs.all.filterKeys { it in keys }
        prefs.edit().putBoolean("permission_setup_completed", false)
            .putInt("setup_step_v4", 0).putInt("setup_reviewed_v4", 0).commit()

        fun waitFor(text: String) {
            compose.waitUntil(timeoutMillis = 30_000) {
                compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText(text).assertIsDisplayed()
        }

        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                waitFor("Gözden geçirilen: 0/10 • %0")
                compose.onNodeWithText("Başla").performClick()
                waitFor("Gözden geçirilen: 1/10 • %10")
                waitFor("Donanım ve sistem profili")
                compose.onNodeWithText("Geri").performClick()
                waitFor("HayalOS'a hoş geldiniz")
                waitFor("Gözden geçirilen: 1/10 • %10")
                compose.onNodeWithText("Başla").performClick()
                waitFor("Donanım ve sistem profili")
                repeat(3) {
                    compose.onNodeWithText("Devam et").performClick()
                    compose.waitForIdle()
                }
                waitFor("Özelliklerinizi hazırlayın")
                compose.onNodeWithText("İzin durumlarını yenile").performClick()
                waitFor("Gözden geçirilen: 4/10 • %40")
            }
        } finally {
            val editor = prefs.edit()
            keys.forEach { key ->
                when (val value = previous[key]) {
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    else -> editor.remove(key)
                }
            }
            editor.commit()
        }
    }
}
