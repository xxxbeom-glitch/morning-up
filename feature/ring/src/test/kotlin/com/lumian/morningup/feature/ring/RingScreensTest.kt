package com.lumian.morningup.feature.ring

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.ButtonTrick
import com.lumian.morningup.core.model.DayPart
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RingScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val date = LocalDate.of(2026, 11, 16)

    private fun ringing(hasMissions: Boolean, onMain: () -> Unit = {}) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = true) {
            RingingScreen(
                date = date,
                time = LocalTime.of(6, 30),
                dayPart = DayPart.Morning,
                hasMissions = hasMissions,
                onMainButton = onMain,
            )
        }
    }

    @Test
    fun ringing_withMissions_showsStartMission() {
        var pressed = false
        ringing(hasMissions = true) { pressed = true }
        compose.onNodeWithText("11월 16일 월요일").assertExists()
        compose.onNodeWithText("오전 6:30").assertExists()
        compose.onNodeWithText("알람 끄기").assertDoesNotExist()
        compose.onNodeWithText("미션 시작").performClick()
        assertThat(pressed).isTrue()
    }

    @Test
    fun ringing_startMission_isPill208x60() {
        // ISS-072: 피그마 D0 확정 버튼은 208×60 알약이에요.
        ringing(hasMissions = true) {}
        compose.onNodeWithText("미션 시작")
            .assertWidthIsEqualTo(208.dp)
            .assertHeightIsEqualTo(60.dp)
    }

    /** ISS-066: 움직이는 버튼을 켜도 미루기가 눌리고, 미션 시작으로 가지 않아요. */
    @Test
    fun trickOn_snoozeStillTappable() {
        var snoozed = 0
        var main = 0
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                RingingScreen(
                    date = date,
                    time = LocalTime.of(6, 30),
                    dayPart = DayPart.Morning,
                    hasMissions = true,
                    onMainButton = { main++ },
                    trick = ButtonTrick(),
                    snoozeMinutes = 1,
                    onSnooze = { snoozed++ },
                )
            }
        }
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag(SNOOZE_BUTTON_TAG).performClick()
        compose.mainClock.advanceTimeBy(100)
        assertThat(snoozed).isEqualTo(1)
        assertThat(main).isEqualTo(0)
    }

    @Test
    fun ringing_withoutMissions_showsDismiss() {
        ringing(hasMissions = false)
        compose.onNodeWithText("알람 끄기").assertExists()
        compose.onNodeWithText("미션 시작").assertDoesNotExist()
    }

    @Test
    fun wakeUp_morningGreeting_andConfirm() {
        var confirmed = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                WakeUpScreen(dayPart = DayPart.Morning, onConfirm = { confirmed = true })
            }
        }
        compose.onNodeWithText("좋은 아침이에요").assertExists()
        compose.onNodeWithText("확인").performClick()
        assertThat(confirmed).isTrue()
    }

    @Test
    fun wakeUp_showsGreetingWithoutWeather() {
        // 결정 278: 날씨를 빼서 W1 한마디는 늘 짧은 인사예요.
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                WakeUpScreen(dayPart = DayPart.Morning, onConfirm = {})
            }
        }
        compose.onNodeWithText("물 한 잔 마시고", substring = true).assertExists()
        compose.onNodeWithText("비가 와요", substring = true).assertDoesNotExist()
    }

    private fun wakeCheck(
        recheck: Boolean = false,
        remaining: Long? = 42_000,
        release: Boolean = false,
        onAwake: () -> Unit = {},
    ) =
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                WakeCheckScreen(
                    dayPart = DayPart.Morning,
                    remainingMillis = remaining,
                    confirmed = false,
                    onAwake = onAwake,
                    recheck = recheck,
                    release = release,
                )
            }
        }

    @Test
    fun wakeCheck_showsCountdown_andHoldTenSecondsConfirms() {
        var awake = false
        wakeCheck { awake = true }
        // 피그마 W2: 시계와 Hold Bar만, 제목과 안내 글은 없어요(TSK-406).
        compose.onNodeWithText("0:42").assertExists()
        compose.onNodeWithText("10초간 눌러 주세요").assertExists()
        compose.onNodeWithText("일어나셨죠?", substring = true).assertDoesNotExist()
        // 톡백처럼 두 번 탭하면 10초에 걸쳐 저절로 차요.
        compose.onNodeWithTag(HOLD_BUTTON_TAG).performSemanticsAction(SemanticsActions.OnClick)
        compose.mainClock.advanceTimeBy(5_000)
        assertThat(awake).isFalse()
        compose.mainClock.advanceTimeBy(6_000)
        compose.waitForIdle()
        assertThat(awake).isTrue()
    }

    @Test
    fun hold_countsDown_thenRestoresLabelOnEarlyRelease() {
        var awake = false
        wakeCheck { awake = true }
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag(HOLD_BUTTON_TAG).performTouchInput { down(center) }
        // 시계를 멈춰 둔 채라 누른 것이 반영되도록 한 번 처리해요.
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeBy(3_000)
        // 누르는 동안 문장은 두고 숫자만 줄어들고(FB-22, 12-06 메모 16), 톡백도 남은 초를 읽어요.
        compose.onAllNodesWithText("8초간 눌러 주세요", useUnmergedTree = true).onFirst().assertExists()
        compose.onNodeWithText("10초간 눌러 주세요").assertDoesNotExist()
        compose.onNodeWithTag(HOLD_BUTTON_TAG)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "8초 남았어요"))
        compose.onNodeWithTag(HOLD_BUTTON_TAG).performTouchInput { up() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.onNodeWithText("10초간 눌러 주세요").assertExists()
        assertThat(awake).isFalse()
    }

    @Test
    fun recheck_hidesClockWhenOpenedEarly() {
        wakeCheck(recheck = true, remaining = null)
        compose.onNodeWithText("0:42").assertDoesNotExist()
        compose.onNodeWithText("10초간 눌러 주세요").assertExists()
    }

    @Test
    fun release_showsTwoLineTitle_andAwakeBar() {
        var awake = false
        wakeCheck(remaining = null, release = true) { awake = true }
        compose.onNodeWithText("일어나셨죠?\n10초간 버튼을 눌러 주세요").assertExists()
        compose.onNodeWithText("일어났어요").assertExists()
        compose.onNodeWithTag(HOLD_BUTTON_TAG).performSemanticsAction(SemanticsActions.OnClick)
        compose.mainClock.advanceTimeBy(11_000)
        compose.waitForIdle()
        assertThat(awake).isTrue()
    }

    @Test
    fun checkDone_showsNextAsk() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                WakeCheckScreen(
                    dayPart = DayPart.Morning,
                    remainingMillis = null,
                    confirmed = true,
                    onAwake = {},
                    nextAskMinutes = 3,
                )
            }
        }
        compose.onNodeWithText("확인했어요").assertExists()
        compose.onNodeWithText("3분 뒤 다시 잠들었는지 확인할게요").assertExists()
    }

    @Test
    fun trickPreview_a11yOff_showsNotice() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                TrickPreviewScreen(
                    trick = null,
                    onClose = {},
                    trickOff = true,
                    date = LocalDate.of(2026, 11, 24),
                    time = LocalTime.of(7, 0),
                )
            }
        }
        // FB-17: 위 안내 문구는 뺐어요.
        compose.onNodeWithText("미리 해보기, 소리는 나지 않아요").assertDoesNotExist()
        compose.onNodeWithText("접근성 기능이 켜져 있어 움직이는 버튼이 꺼져요").assertExists()
    }
}
