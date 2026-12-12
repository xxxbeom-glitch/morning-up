package com.lumian.morningup.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** TSK-505: 알람음 줄은 고른 줄, 듣는 중 줄도 다른 줄과 같은 48이라 고를 때 아래 줄이 밀리지 않아요. */
@RunWith(RobolectricTestRunner::class)
class MorningSoundRadioRowTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedAndPlayingRows_keepSameHeight() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                Column {
                    MorningSoundRadioRow("봄", selected = false, onClick = {}, modifier = Modifier.testTag("plain"))
                    MorningSoundRadioRow("블랙홀", selected = true, onClick = {}, modifier = Modifier.testTag("chosen"))
                    MorningSoundRadioRow(
                        "비행",
                        selected = true,
                        onClick = {},
                        playing = true,
                        modifier = Modifier.testTag("playing"),
                    )
                }
            }
        }
        listOf("plain", "chosen", "playing").forEach { tag ->
            val bounds = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
            assertThat(bounds.bottom - bounds.top).isEqualTo(48.dp)
        }
    }
}
