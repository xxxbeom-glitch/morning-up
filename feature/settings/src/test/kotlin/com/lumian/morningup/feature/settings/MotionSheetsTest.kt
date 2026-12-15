package com.lumian.morningup.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 움직임 칸 시트 바탕([MotionSheetBody]). P5 위치 권한 시트는 날씨와 함께 뺐어요(결정 278).
 * 남은 T3-4 '미션 포기' 시트 움직임 칸으로 확인해요.
 */
@RunWith(RobolectricTestRunner::class)
class MotionSheetsTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun showEscapeSheet(reduceMotion: Boolean) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = reduceMotion) {
            Column {
                MotionSheetBody(
                    title = "시트 제목",
                    message = "시트 설명",
                    confirmLabel = "끄기",
                    onConfirm = { calls += "confirm" },
                    onClose = { calls += "close" },
                ) { EscapeBannerMotion() }
            }
        }
    }

    @Test
    fun sheet_stillScene_buttonsWork() {
        showEscapeSheet(reduceMotion = true)
        compose.onNodeWithText("끄기").performClick()
        compose.onNodeWithContentDescription("닫기").performClick()
        assertThat(calls).containsExactly("confirm", "close").inOrder()
    }

    @Test
    fun sheet_animates_withoutCrash() {
        showEscapeSheet(reduceMotion = false)
        compose.mainClock.advanceTimeBy(2_400)
        compose.onNodeWithText("시트 제목").assertExists()
    }
}
