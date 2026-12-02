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

/** P5 날씨 테마 위치 권한 시트(확정 장 1418:71916)와 움직임 칸(Motion Slot 1515:15850, TSK-437). */
@RunWith(RobolectricTestRunner::class)
class MotionSheetsTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun showLocationSheet(reduceMotion: Boolean) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = reduceMotion) {
            Column {
                MotionSheetBody(
                    title = "날씨 테마를 켤까요?",
                    message = "지금 있는 곳의 날씨로 하늘을 바꾸려면\n위치 권한이 필요해요.",
                    confirmLabel = "위치 권한 허용",
                    onConfirm = { calls += "allow" },
                    onClose = { calls += "close" },
                ) { LocationPermissionMotion() }
            }
        }
    }

    @Test
    fun locationSheet_stillScene_showsMockDialog_andButtons() {
        showLocationSheet(reduceMotion = true)
        compose.onNodeWithText("앱 사용 중에만 허용").assertExists()
        compose.onNodeWithText("허용 안 함").assertExists()
        compose.onNodeWithText("위치 권한 허용").performClick()
        compose.onNodeWithContentDescription("닫기").performClick()
        assertThat(calls).containsExactly("allow", "close").inOrder()
    }

    @Test
    fun locationSheet_animates_withoutCrash() {
        showLocationSheet(reduceMotion = false)
        compose.mainClock.advanceTimeBy(2_400)
        compose.onNodeWithText("날씨 테마를 켤까요?").assertExists()
    }
}
