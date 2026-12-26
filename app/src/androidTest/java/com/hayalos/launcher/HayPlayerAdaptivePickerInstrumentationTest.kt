package com.hayalos.launcher

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HayPlayerAdaptivePickerInstrumentationTest {
    @get:Rule val screen = createComposeRule()

    @Test fun allOldAndNewStylesRemainSelectableAndRestoreChoice() {
        val selected = mutableStateOf("classic")
        screen.setContent {
            MaterialTheme {
                Box(Modifier.fillMaxWidth()) {
                    HayPlayerVisualStylePicker(selected.value, Themes.first(), compact = true) { selected.value = it }
                }
            }
        }
        for (style in listOf("classic", "cinema", "live_center", "atlas", "prism", "signature", "content_adaptive", "classic")) {
            screen.onNodeWithTag("hayplayer_style_card_$style").performScrollTo().performClick()
            screen.runOnIdle { assertEquals(style, selected.value) }
        }
    }
}
