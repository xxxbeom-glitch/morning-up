package com.lumian.morningup.core.designsystem.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.composables.icons.lucide.AlarmClock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Settings
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MorningBottomNavTest {
    @get:Rule
    val compose = createComposeRule()

    /** ISS-175: 시스템 글자가 커도 '확인 필요' 글자가 말풍선 높이에 잘려 사라지지 않아요. */
    @Test
    fun alertBubble_textFits_withBiggerSystemFont() {
        var scale by mutableFloatStateOf(1f)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2.6f, scale)) {
                MorningTheme(darkTheme = false, reduceMotion = true) {
                    MorningBottomNav(
                        items = listOf(
                            MorningNavItem(Lucide.AlarmClock, "알람"),
                            MorningNavItem(Lucide.Settings, "설정"),
                        ),
                        selectedIndex = 0,
                        onSelect = {},
                        alertIndex = 1,
                        alertLabel = "확인 필요",
                    )
                }
            }
        }
        listOf(1f, 1.15f, 1.3f).forEach { s ->
            scale = s
            compose.waitForIdle()
            val results = mutableListOf<TextLayoutResult>()
            compose.onNodeWithText("확인 필요").fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
            val layout = results.single()
            assertThat(layout.didOverflowHeight).isFalse()
            assertThat(layout.lineCount).isEqualTo(1)
        }
    }
}
