package com.lumian.morningup.feature.edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Ringtones
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SoundGroupTabsTest {
    @get:Rule
    val compose = createComposeRule()

    /** ISS-172: 목록을 맨 아래까지 넘기면 탭 줄도 따라 옮겨 마지막 묶음 탭이 줄 안에 켜져 보여요. */
    @Test
    fun scrollingListToEnd_bringsSelectedTabIntoView() {
        val groups = Ringtones.groups
        val headerIndexes = groups.runningFold(0) { acc, g -> acc + 1 + g.ringtones.size }.dropLast(1)
        val total = headerIndexes.last() + 1 + groups.last().ringtones.size
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                val listState = rememberLazyListState()
                Column(Modifier.width(360.dp)) {
                    GroupTabs(groups = groups, headerIndexes = headerIndexes, listState = listState)
                    LazyColumn(state = listState, modifier = Modifier.height(400.dp).testTag("list")) {
                        items(total) { Text("줄 $it", Modifier.height(56.dp)) }
                    }
                }
            }
        }
        compose.onNodeWithTag("list").performScrollToIndex(total - 1)
        compose.waitForIdle()

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val last = groups.last().key
        val label = SoundNames.ringtoneGroupEmoji(last) + " " + context.getString(SoundNames.ringtoneGroup(last))
        val chip = compose.onNodeWithText(label, useUnmergedTree = true)
        val bounds = chip.getBoundsInRoot()
        // 화면 밖 탭은 잘려서 폭이 0으로 나와요.
        assertThat((bounds.right - bounds.left).value).isGreaterThan(0f)
        assertThat(bounds.right.value).isAtMost(360f)
        assertThat(bounds.left.value).isAtLeast(0f)
        assertThat(
            compose.onNodeWithText(label).fetchSemanticsNode().config.getOrElse(SemanticsProperties.Selected) { false },
        ).isTrue()
    }
}
