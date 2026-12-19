package com.lumian.morningup.feature.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.component.MorningOverlayRoot
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ISS-235: 온보딩 알림 권한 시트 제목이 폰 라이트, 다크 모두에서 보여요.
 * 실제로 그린 그림에서 제목 글자와 바탕의 명암비를 재요. 온보딩은 늘 라이트예요(결정 276).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class FirstRunNotificationSheetThemeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun titleContrast(phoneDark: Boolean): Float {
        lateinit var view: View
        compose.setContent {
            view = LocalView.current.rootView
            MorningTheme(darkTheme = phoneDark, reduceMotion = true) {
                MorningOverlayRoot {
                    MorningTheme(darkTheme = false, reduceMotion = true) {
                        FirstRunNotificationSheet(onAllow = {}, onLater = {})
                    }
                }
            }
        }
        val title = ApplicationProvider.getApplicationContext<android.content.Context>()
            .getString(R.string.first_run_notif_title)
        val node = compose.onNodeWithText(title).assertIsDisplayed()
        val box = node.fetchSemanticsNode().boundsInRoot
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnIdle { view.draw(Canvas(bitmap)) }
        val width = box.width.toInt()
        val height = box.height.toInt()
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, box.left.toInt(), box.top.toInt(), width, height)
        val lights = pixels.map { Color(it).luminance() }
        // 온보딩은 라이트라 시트 바탕은 밝고 글자는 어두워요.
        assertThat(lights.max()).isGreaterThan(LIGHT_SURFACE)
        return (lights.max() + CONTRAST_OFFSET) / (lights.min() + CONTRAST_OFFSET)
    }

    @Test
    fun title_visible_onLightPhone() {
        assertThat(titleContrast(phoneDark = false)).isGreaterThan(MIN_CONTRAST)
    }

    @Test
    fun title_visible_onDarkPhone() {
        assertThat(titleContrast(phoneDark = true)).isGreaterThan(MIN_CONTRAST)
    }

    private companion object {
        const val MIN_CONTRAST = 4.5f
        const val LIGHT_SURFACE = 0.8f
        const val CONTRAST_OFFSET = 0.05f
    }
}
