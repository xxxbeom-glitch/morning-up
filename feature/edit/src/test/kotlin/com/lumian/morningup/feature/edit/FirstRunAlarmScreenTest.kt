package com.lumian.morningup.feature.edit

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.MissionType
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp")
@RunWith(RobolectricTestRunner::class)
class FirstRunAlarmScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(state: FirstRunUiState, actions: FirstRunActions = FirstRunActions()) {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) { FirstRunAlarmScreen(state, actions) }
        }
    }

    @Test
    fun timeStep_showsPlanCopy_noBackNoProgress_andNextAndSkipWork() {
        var next = false
        var skipped = false
        show(FirstRunUiState(), FirstRunActions(onNext = { next = true }, onSkip = { skipped = true }))
        compose.onNodeWithText("몇 시에 깨워 드릴까요?").assertExists()
        // 피그마 O4-1: 아래 안내 글, 위 뒤로가기와 단계 막대가 없어요(D75).
        compose.onNodeWithText("매일 울려요. 요일은 나중에 바꿀 수 있어요").assertDoesNotExist()
        compose.onNodeWithContentDescription("뒤로").assertDoesNotExist()
        compose.onNodeWithText("다음").performClick()
        compose.onNodeWithText("건너뛰기").assertExists()
        compose.onNodeWithTag(FIRST_RUN_SKIP_TAG).performClick()
        assertThat(next).isTrue()
        assertThat(skipped).isTrue()
    }

    @Test
    fun soundStep_jukeboxShowsFocusedTone_andTappingNeighbourPicksIt() {
        var picked: String? = null
        show(FirstRunUiState(step = FirstRunStep.Sound), FirstRunActions(onSound = { picked = it }))
        compose.onNodeWithText("어떤 소리로 깨워 드릴까요?").assertExists()
        compose.onNodeWithTag(FIRST_RUN_JUKEBOX_TAG).assertExists()
        compose.onNodeWithTag(FIRST_RUN_JUKEBOX_PLAY_TAG).assertExists()
        // 12-04 메모 1: 첫 실행 목록에는 '랜덤'이 없고 처음 곡은 기본 알람음이에요.
        compose.onNodeWithText("랜덤").assertDoesNotExist()
        compose.onNodeWithText("고요한 새벽빛").performClick()
        compose.waitForIdle()
        assertThat(picked).isEqualTo("aube_paisible")
    }

    @Test
    fun missionStep_doneButton_andPicksOneOrNone() {
        var picked: MissionType? = MissionType.QuickMath
        var done = false
        show(
            FirstRunUiState(step = FirstRunStep.Mission, missionPicked = true),
            FirstRunActions(onMission = { picked = it }, onNext = { done = true }),
        )
        compose.onNodeWithText("어떤 미션으로 깨워 드릴까요?").assertExists()
        compose.onNodeWithTag(FIRST_RUN_MISSION_NONE_TAG).performClick()
        assertThat(picked).isNull()
        compose.onNodeWithTag("${MISSION_CARD_TAG}PopQuiz").performClick()
        assertThat(picked).isEqualTo(MissionType.PopQuiz)
        compose.onNodeWithText("완료").performClick()
        assertThat(done).isTrue()
    }

    @Test
    fun missionStep_startsWithNothingPicked_andDoneIsDisabled() {
        var done = false
        show(FirstRunUiState(step = FirstRunStep.Mission), FirstRunActions(onNext = { done = true }))
        // ISS-083: 피그마 확정처럼 다섯 카드 모두 빈 원, '완료'는 흐리고 못 눌러요. '건너뛰기'는 그대로.
        compose.onNodeWithTag(FIRST_RUN_MISSION_NONE_TAG).assertIsNotSelected()
        compose.onNodeWithTag(FIRST_RUN_NEXT_TAG).assertIsNotEnabled()
        compose.onNodeWithTag(FIRST_RUN_NEXT_TAG).performClick()
        assertThat(done).isFalse()
        compose.onNodeWithTag(FIRST_RUN_SKIP_TAG).assertIsEnabled()
    }

    @Test
    fun missionStep_withoutShakeSensor_doesNotPickShake() {
        var picked: MissionType? = null
        show(
            FirstRunUiState(step = FirstRunStep.Mission, shakeAvailable = false),
            FirstRunActions(onMission = { picked = it }),
        )
        compose.onNodeWithText("Shake Shake").performClick()
        assertThat(picked).isNull()
    }
}
