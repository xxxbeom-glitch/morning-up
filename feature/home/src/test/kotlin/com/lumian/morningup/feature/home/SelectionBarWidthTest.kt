package com.lumian.morningup.feature.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertWithMessage
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** ISS-146: 폭 360 화면에서 선택 바 버튼 다섯 개가 다 나와도 글이 잘리지 않아요. 글 폭은 실제 글꼴로 재요. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class SelectionBarWidthTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun fiveButtons_fitIn360() {
        val on = Alarm(id = 1, time = LocalTime.of(6, 30), repeatDays = setOf(DayOfWeek.SATURDAY))
        val off = Alarm(id = 2, time = LocalTime.of(7, 30), enabled = false)
        lateinit var view: View
        compose.setContent {
            view = LocalView.current.rootView
            MorningTheme(darkTheme = false, reduceMotion = true) {
                HomeScreen(
                    state = HomeUiState(
                        loading = false,
                        alarms = listOf(on, off),
                        today = LocalDate.of(2026, 11, 16),
                        selection = setOf(1L, 2L),
                        restable = setOf(1L),
                    ),
                    onAdd = {},
                    onOpen = {},
                    onToggle = { _, _ -> },
                    onLongPress = {},
                    onUndo = {},
                    onDismissMessage = {},
                )
            }
        }
        val shot = File("build/iss-146-360.png").apply { parentFile?.mkdirs() }
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnIdle { view.draw(Canvas(bitmap)) }
        shot.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        var lastRight = 0.dp
        listOf("켜기", "끄기", "이번만 쉬기", "복제", "삭제").forEach { label ->
            val node = compose.onNodeWithText(label, useUnmergedTree = true)
            val layouts = mutableListOf<TextLayoutResult>()
            node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            val layout = layouts.single()
            val bounds = node.getUnclippedBoundsInRoot()
            // 칸이 좁으면 글이 놓인 폭이 글 전체 폭보다 작아져요.
            assertWithMessage("$label 잘림").that(layout.size.width.toFloat())
                .isAtLeast(layout.multiParagraph.maxIntrinsicWidth)
            assertWithMessage("$label 한 줄").that(layout.lineCount).isEqualTo(1)
            assertWithMessage("$label 겹침").that(bounds.left).isAtLeast(lastRight)
            assertWithMessage("$label 화면 밖").that(bounds.right).isAtMost(340.dp)
            lastRight = bounds.right
        }
    }
}
