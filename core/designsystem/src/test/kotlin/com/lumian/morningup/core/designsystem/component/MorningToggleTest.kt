package com.lumian.morningup.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MorningToggleTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun click_turnsOn_thenOff() {
        val changes = mutableListOf<Boolean>()
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                var checked by remember { mutableStateOf(false) }
                MorningToggle(
                    checked = checked,
                    onCheckedChange = {
                        changes += it
                        checked = it
                    },
                    modifier = Modifier.testTag("toggle"),
                )
            }
        }
        compose.onNodeWithTag("toggle").assertIsOff().performClick().assertIsOn().performClick().assertIsOff()
        assertThat(changes).containsExactly(true, false).inOrder()
    }

    @Test
    fun disabled_ignoresClick() {
        var called = false
        compose.setContent {
            MorningTheme(darkTheme = true, reduceMotion = false) {
                MorningToggle(
                    checked = false,
                    onCheckedChange = { called = true },
                    enabled = false,
                    modifier = Modifier.testTag("toggle"),
                )
            }
        }
        compose.onNodeWithTag("toggle").performClick()
        assertThat(called).isFalse()
    }

    /** 11-30 TSK-394 확정: 큰 토글 48x28, 작은 토글 36x20. 홈 카드(knobIcons)도 크기는 같아요. */
    @Test
    fun sizes_matchFigma() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                androidx.compose.foundation.layout.Column {
                    MorningToggle(true, {}, Modifier.testTag("big"), knobIcons = true)
                    MorningToggle(true, {}, Modifier.testTag("small"), size = MorningToggleSize.Small)
                }
            }
        }
        compose.onNodeWithTag("big").assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(28.dp)
        compose.onNodeWithTag("small").assertWidthIsEqualTo(36.dp).assertHeightIsEqualTo(20.dp)
    }
}
