package com.lumian.morningup.feature.settings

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

/** T6 자주 묻는 질문(결정 267): 아코디언 없이 머리 줄만 있는 빈 화면. */
@RunWith(RobolectricTestRunner::class)
class FaqPageTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun emptyPage_showsOnlyHeader_andBackWorks() {
        var back = 0
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) { FaqPage(onBack = { back++ }) }
        }
        compose.onNodeWithText("자주 묻는 질문").assertExists()
        compose.onNodeWithText("알람 문제").assertDoesNotExist()
        compose.onNodeWithText("답을 못 찾았어요").assertDoesNotExist()
        compose.onNodeWithContentDescription("뒤로").performClick()
        assertThat(back).isEqualTo(1)
    }
}
