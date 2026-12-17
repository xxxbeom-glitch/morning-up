package com.lumian.morningup.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 맨 위 자리에 그리는 시트도 부른 화면의 테마를 따라요(결정 276, ISS-235: 다크 폰에서 온보딩 시트는 라이트). */
@RunWith(RobolectricTestRunner::class)
class MorningOverlayThemeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun blockingSheet_inLightScreenOnDarkApp_staysLight() {
        var sheetDark: Boolean? = null
        compose.setContent {
            MorningTheme(darkTheme = true, reduceMotion = true) {
                MorningOverlayRoot {
                    MorningTheme(darkTheme = false, reduceMotion = true) {
                        MorningBlockingSheet(onBack = {}, tag = "sheet") {
                            sheetDark = MorningTheme.colors.isDark
                            Text("시트 안")
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("시트 안").assertExists()
        assertEquals(false, sheetDark)
    }

    @Test
    fun blockingSheet_inDarkScreen_staysDark() {
        var sheetDark: Boolean? = null
        compose.setContent {
            MorningTheme(darkTheme = true, reduceMotion = true) {
                MorningOverlayRoot {
                    MorningBlockingSheet(onBack = {}, tag = "sheet") {
                        sheetDark = MorningTheme.colors.isDark
                        Text("시트 안")
                    }
                }
            }
        }
        compose.onNodeWithText("시트 안").assertExists()
        assertEquals(true, sheetDark)
    }
}
