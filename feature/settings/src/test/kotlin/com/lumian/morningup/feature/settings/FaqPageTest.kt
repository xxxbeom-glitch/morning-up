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

/** T6 자주 묻는 질문(결정 267, 12-05): 머리 줄 아래 노션 FAQ를 앱 안에서 열어요. */
@RunWith(RobolectricTestRunner::class)
class FaqPageTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun page_showsHeaderWithoutAccordion_andBackWorks() {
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

    @Test
    fun offline_showsOneLine() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) { FaqOffline() }
        }
        compose.onNodeWithText("인터넷에 연결하면 볼 수 있어요").assertExists()
    }

    @Test
    fun faqUrl_isPublicNotionPage() {
        assertThat(FAQ_URL).startsWith("https://")
        assertThat(FAQ_URL).contains("notion.site")
    }
}
