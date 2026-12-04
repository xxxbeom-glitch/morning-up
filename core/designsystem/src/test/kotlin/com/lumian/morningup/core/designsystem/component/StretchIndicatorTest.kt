package com.lumian.morningup.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.junit4.createComposeRule
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** TSK-460: 하단 메뉴와 탭 칩이 같이 쓰는 '늘었다 줄며 이동' 표시. */
@RunWith(RobolectricTestRunner::class)
class StretchIndicatorTest {
    @get:Rule
    val compose = createComposeRule()

    private fun slot(i: Int) = Rect(Offset(i * 56f, 0f), Size(48f, 48f))

    private fun start(reduceMotion: Boolean, first: Int): Pair<() -> StretchIndicator, (Int) -> Unit> {
        var index by mutableStateOf(first)
        lateinit var state: StretchIndicator
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = reduceMotion) {
                state = rememberStretchIndicator { slot(index) }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        return { state } to { i ->
            compose.runOnUiThread { index = i }
            Snapshot.sendApplyNotifications()
            compose.mainClock.advanceTimeByFrame()
        }
    }

    @Test
    fun firstPlacement_snapsWithoutFlying() {
        val (state, _) = start(reduceMotion = false, first = 2)
        assertThat(state().placed).isTrue()
        assertThat(state().left.value).isEqualTo(112f)
        assertThat(state().right.value).isEqualTo(160f)
    }

    @Test
    fun moveRight_stretchesThenSettles() {
        val (state, select) = start(reduceMotion = false, first = 0)
        select(2)
        var widest = 0f
        repeat(40) {
            compose.mainClock.advanceTimeBy(16)
            widest = maxOf(widest, state().right.value - state().left.value)
        }
        assertThat(widest).isGreaterThan(48f + 40f)
        compose.mainClock.advanceTimeBy(1500)
        assertThat(state().left.value).isWithin(0.5f).of(112f)
        assertThat(state().right.value).isWithin(0.5f).of(160f)
    }

    @Test
    fun moveLeft_leftEdgeLeads() {
        val (state, select) = start(reduceMotion = false, first = 2)
        select(0)
        compose.mainClock.advanceTimeBy(48)
        // 왼쪽으로 갈 때는 왼쪽 끝이 먼저 떠나고 오른쪽 끝은 아직 거의 제자리예요.
        assertThat(state().left.value).isLessThan(112f)
        assertThat(state().right.value).isGreaterThan(155f)
        compose.mainClock.advanceTimeBy(1500)
        assertThat(state().left.value).isWithin(0.5f).of(0f)
        assertThat(state().right.value).isWithin(0.5f).of(48f)
    }

    @Test
    fun reduceMotion_movesWithoutStretch() {
        val (state, select) = start(reduceMotion = true, first = 0)
        select(2)
        repeat(15) {
            compose.mainClock.advanceTimeBy(16)
            assertThat(state().right.value - state().left.value).isWithin(0.5f).of(48f)
        }
        compose.mainClock.advanceTimeBy(500)
        assertThat(state().left.value).isWithin(0.5f).of(112f)
    }
}
