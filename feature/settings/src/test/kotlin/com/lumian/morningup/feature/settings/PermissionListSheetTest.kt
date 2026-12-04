package com.lumian.morningup.feature.settings

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** H2-11 꺼진 권한 목록 시트(피그마 1540:12679, TSK-452). */
@RunWith(RobolectricTestRunner::class)
class PermissionListSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private var rows = listOf(AlarmPermission.Battery, AlarmPermission.ExactAlarm, AlarmPermission.DoNotDisturb)
    private var tapped: AlarmPermission? = null
    private var next = 0

    private fun show(report: PermissionReport) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = true) {
            PermissionListContent(rows, report, onRow = { tapped = it }, onNext = { next++ })
        }
    }

    @Test
    fun offRows_showFigmaTexts_nextDisabled() {
        show(
            PermissionReport(
                AlarmPermission.entries.associateWith {
                    it != AlarmPermission.Battery && it != AlarmPermission.ExactAlarm
                },
                alarmsSilenced = true,
            ),
        )
        compose.onNodeWithText("배터리 사용 제한 해제").assertExists()
        compose.onNodeWithText("정확한 알람").assertExists()
        compose.onNodeWithText("방해 금지 모드 예외").performClick()
        assertThat(tapped).isEqualTo(AlarmPermission.DoNotDisturb)
        compose.onNodeWithTag(PL_LIST_NEXT_TAG).assertIsNotEnabled()
    }

    @Test
    fun allFixed_nextCloses() {
        // 시험 화면 높이 안에 버튼이 들어오게 한 줄만 둬요.
        rows = listOf(AlarmPermission.Battery)
        show(PermissionReport(AlarmPermission.entries.associateWith { true }))
        compose.onNodeWithTag(PL_LIST_NEXT_TAG).assertIsEnabled().performClick()
        assertThat(next).isEqualTo(1)
    }
}
