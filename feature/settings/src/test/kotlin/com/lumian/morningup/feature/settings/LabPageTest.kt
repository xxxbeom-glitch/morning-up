package com.lumian.morningup.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.LabSettings
import com.lumian.morningup.core.model.TrickSpeed
import com.lumian.morningup.core.testing.MainDispatcherRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 실험실 T1 카드, T3, T3-1(결정 146 1절, 시안 TSK-171, 여러 번 묻기는 결정 177로 없앰), T3 미션 포기 숨기기와 T3-4(결정 151, 시안 TSK-181). */
@RunWith(RobolectricTestRunner::class)
class LabPageTest {
    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val main = MainDispatcherRule()

    private val calls = mutableListOf<String>()

    private fun showPage(lab: LabSettings = LabSettings(), trickOff: Boolean = false) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = true) {
            LabScreen(
                lab = lab,
                onBack = { calls += "back" },
                onTrick = { calls += "trick:$it" },
                onTrickSpeed = { calls += "speed:${it.key}" },
                onPreview = { calls += "preview" },
                onEscapeHidden = { calls += "escape:$it" },
                trickOff = trickOff,
                onRecheck = { calls += "recheck:$it" },
            )
        }
    }

    @Test
    fun t1Card_showsOff_orTurnedOnNames() {
        var lab by mutableStateOf(LabSettings())
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) { LabCardContent(lab) { calls += "open" } }
        }
        compose.onNodeWithText("실험실").assertExists()
        compose.onNodeWithText("꺼짐").assertExists()
        lab = LabSettings(trickEnabled = true)
        compose.onNodeWithText("움직이는 버튼").performClick()
        assertThat(calls).containsExactly("open")
        // 결정 184: 켠 것 이름을 이어서 보여요.
        lab = LabSettings(trickEnabled = true, recheckEnabled = true)
        compose.onNodeWithText("움직이는 버튼, 좀비모드").assertExists()
    }

    @Test
    fun t3_recheckCard_startsOff_andToggles() {
        showPage()
        compose.onNodeWithText("좀비모드").performScrollTo().performClick()
        compose.onNodeWithText("모든 미션을 완료했더라도 원하는 만큼 알람을 다시 반복할 수 있어요").assertExists()
        assertThat(calls).containsExactly("recheck:true")
    }

    @Test
    fun t3_off_showsIntroRowsAndNote() {
        showPage()
        compose.onNodeWithText("Crazy Mode").assertExists()
        compose.onNodeWithText("확실히 잠깨기").assertDoesNotExist()
        compose.onNodeWithText("꺼짐").assertExists()
        compose.onNodeWithText("여러 번 묻기").assertDoesNotExist()
        compose.onNodeWithText("톡백 같은 접근성 기능을 쓰는 중에는 움직이는 버튼이 자동으로 꺼져요.").assertExists()
    }

    @Test
    fun t3_on_showsSpeed_noTimeLimit() {
        // 결정 190: 울리는 내내 튕겨서 '20초 동안'은 없어요.
        showPage(LabSettings(trickEnabled = true))
        compose.onNodeWithText("속도 1250ms").assertExists()
    }

    @Test
    fun trickSheet_picksSpeed_andOpensPreview() {
        showPage(LabSettings(trickEnabled = true, trickSpeed = TrickSpeed.Fast))
        compose.onNodeWithText("움직이는 버튼").performClick()
        compose.onNodeWithTag(LAB_TRICK_SHEET_TAG).assertExists()
        // 결정 155로 강도 칩은 없어졌어요.
        compose.onNodeWithText("똑같은 가짜 버튼이 섞여요").assertDoesNotExist()
        compose.onNodeWithText("약하게").assertDoesNotExist()
        // 결정 181: 슬라이더 대신 ms 숫자 칸. 옛 빠르게(909ms)에서 300ms로, 범위 밖은 끝값으로 맞춰요.
        compose.onNodeWithText("끝에서 끝까지 걸리는 시간").assertExists()
        compose.onNodeWithTag(LAB_TRICK_SPEED_TAG).assertTextEquals("909")
        compose.onNodeWithTag(LAB_TRICK_SPEED_TAG).performTextReplacement("300")
        compose.onNodeWithTag(LAB_TRICK_SPEED_TAG).performTextReplacement("9000")
        compose.onNodeWithText("미리 해보기").performClick()
        assertThat(calls).containsExactly("speed:300", "speed:5000", "preview").inOrder()
    }

    @Test
    fun escapeCard_showsRowAndNote() {
        showPage()
        compose.onNodeWithText("미션 포기 사용하기").performScrollTo().assertExists()
        compose.onNodeWithText("미션을 못 할 때 뜨는 알림이에요").assertExists()
        compose.onNodeWithText("사용하지 않아도 흔들기 센서가 없는 폰이나 마지막 다시 울림에서는 떠요.").assertExists()
    }

    @Test
    fun escapeHide_needsConfirm_thenHides() {
        showPage()
        compose.onNodeWithText("미션 포기 사용하기").performScrollTo().performClick()
        compose.onNodeWithTag(LAB_ESCAPE_SHEET_TAG).assertExists()
        compose.onNodeWithText("'미션 포기'를 끌까요?").assertExists()
        compose.onNodeWithText("끄면 미션을 못 할 때도 알람을 끌 수 없어요").assertExists()
        compose.onNodeWithText("미션을 포기하시겠어요?").assertExists()
        assertThat(calls).isEmpty()
        compose.onNodeWithText("끄기").performClick()
        assertThat(calls).containsExactly("escape:true")
        compose.onNodeWithTag(LAB_ESCAPE_SHEET_TAG).assertDoesNotExist()
    }

    @Test
    fun escapeHide_cancel_keepsShowing() {
        showPage()
        compose.onNodeWithText("미션 포기 사용하기").performScrollTo().performClick()
        compose.onNodeWithContentDescription("닫기").performClick()
        compose.onNodeWithTag(LAB_ESCAPE_SHEET_TAG).assertDoesNotExist()
        assertThat(calls).isEmpty()
    }

    @Test
    fun escapeShow_turnsOffAtOnce() {
        showPage(LabSettings(escapeHidden = true))
        compose.onNodeWithText("미션 포기 사용하기").performScrollTo().performClick()
        compose.onNodeWithTag(LAB_ESCAPE_SHEET_TAG).assertDoesNotExist()
        assertThat(calls).containsExactly("escape:false")
    }

    @Test
    fun trickRow_a11yOff_showsNotice() {
        showPage(LabSettings(trickEnabled = true), trickOff = true)
        compose.onNodeWithText("접근성 기능이 켜져 있어 움직이는 버튼이 꺼져요").assertExists()
    }
}
