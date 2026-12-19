package com.lumian.morningup.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.WindowCompat
import com.google.common.truth.Truth.assertWithMessage
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 폰이 다크여도 라이트 고정 화면(온보딩 등)에서는 시스템 버튼과 상태 표시줄 아이콘이 어두워야 해요(ISS-239). */
@RunWith(RobolectricTestRunner::class)
class LightOnlyBarsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var dark by mutableStateOf(true)
    private var lightScreen by mutableStateOf(true)

    /** MainActivity와 같은 순서: 앱 테마에 아이콘을 맞춘 뒤 안쪽에서 라이트 고정 화면을 그려요. */
    private fun show() = compose.setContent {
        MorningTheme(darkTheme = dark, reduceMotion = true) {
            SystemBarIcons(dark = dark)
            if (lightScreen) LightOnly { Text("온보딩") } else Text("홈")
        }
    }

    private fun assertDarkIcons(expected: Boolean, step: String) {
        compose.waitForIdle()
        val window = compose.activity.window
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        assertWithMessage("$step 시스템 버튼").that(bars.isAppearanceLightNavigationBars).isEqualTo(expected)
        assertWithMessage("$step 상태 표시줄").that(bars.isAppearanceLightStatusBars).isEqualTo(expected)
    }

    @Test
    fun darkPhone_lightOnlyScreen_hasDarkIcons_thenHomeGetsWhiteIcons() {
        show()
        assertDarkIcons(true, "다크 폰 온보딩")
        lightScreen = false
        assertDarkIcons(false, "다크 홈")
    }

    @Test
    fun phoneModeChanged_whileLightOnlyShown_keepsDarkIcons() {
        dark = false
        show()
        assertDarkIcons(true, "라이트 폰 온보딩")
        dark = true
        assertDarkIcons(true, "다크로 바꾼 온보딩")
        lightScreen = false
        assertDarkIcons(false, "다크 홈")
    }
}
