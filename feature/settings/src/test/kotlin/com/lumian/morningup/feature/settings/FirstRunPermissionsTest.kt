package com.lumian.morningup.feature.settings

import android.content.Context
import android.os.Build
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport
import com.lumian.morningup.core.ui.AlarmText
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(qualifiers = "w411dp-h891dp")
@RunWith(RobolectricTestRunner::class)
class FirstRunPermissionsTest {
    @get:Rule
    val compose = createComposeRule()

    private val sdk14 = Build.VERSION_CODES.UPSIDE_DOWN_CAKE
    private val sdk12 = Build.VERSION_CODES.S

    /** [off]만 꺼진 상태. */
    private fun report(vararg off: AlarmPermission) =
        PermissionReport(AlarmPermission.entries.associateWith { it !in off })

    @Test
    fun allOn_skipsPermissionPages() {
        assertThat(FirstRunPermissionStep.missing(report(), sdk14)).isEmpty()
    }

    @Test
    fun allOff_showsThreePagesInFigmaOrder() {
        val steps = FirstRunPermissionStep.missing(report(*AlarmPermission.entries.toTypedArray()), sdk14)
        assertThat(steps).containsExactly(
            FirstRunPermissionStep.FullScreen,
            FirstRunPermissionStep.Battery,
            FirstRunPermissionStep.Overlay,
        ).inOrder()
    }

    @Test
    fun notificationsAndPowerGuard_areNotPermissionPages() {
        // 알림은 O4-1a 카드에서만, 전원 종료 방지는 설정에서 켜요(피그마에 없음).
        val steps = FirstRunPermissionStep.missing(
            report(AlarmPermission.Notifications, AlarmPermission.PowerGuard, AlarmPermission.Location),
            sdk14,
        )
        assertThat(steps).isEmpty()
    }

    @Test
    fun exactAlarm_ridesOnFullScreenPage_onlyOnAndroid12() {
        val exactOff = report(AlarmPermission.ExactAlarm)
        assertThat(FirstRunPermissionStep.missing(exactOff, sdk12)).containsExactly(FirstRunPermissionStep.FullScreen)
        assertThat(FirstRunPermissionStep.FullScreen.nextToOpen(exactOff, sdk12)).isEqualTo(AlarmPermission.ExactAlarm)
        assertThat(FirstRunPermissionStep.missing(exactOff, sdk14)).isEmpty()
    }

    @Test
    fun page_showsFigmaCopy_andButtonsWork() {
        var allowed = 0
        var later = 0
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                FirstRunPermissionPage(
                    step = FirstRunPermissionStep.Battery,
                    onAllow = { allowed++ },
                    onLater = { later++ },
                )
            }
        }
        compose.onNodeWithText("배터리 사용 제한을\n해제해 주세요").assertExists()
        compose.onNodeWithText("절전 기능 때문에\n알람이 늦게 울릴 수 있어요").assertExists()
        compose.onNodeWithTag(FIRST_RUN_PICTURE_TAG_PREFIX + "Battery").assertExists()
        compose.onNodeWithText("배터리 사용 제한 해제하기").performClick()
        compose.onNodeWithText("나중에 하기").performClick()
        assertThat(allowed).isEqualTo(1)
        assertThat(later).isEqualTo(1)
    }

    @Test
    fun fullscreenMotion_endsOnRingScreenWithToday() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                FirstRunPermissionPage(step = FirstRunPermissionStep.FullScreen, onAllow = {}, onLater = {})
            }
        }
        // ISS-082: 움직임 끝 장면은 지금 울림 화면 모양이고 날짜는 오늘이에요(옛 '11월 18일 수요일' 고정 아님).
        val context = ApplicationProvider.getApplicationContext<Context>()
        val today = AlarmText.dateLong(context.resources, LocalDate.now())
        compose.onNodeWithText(today).assertExists()
        compose.onNodeWithText("11월 18일 수요일").assertDoesNotExist()
        compose.onNodeWithText("미션 시작").assertExists()
    }

    @Test
    fun overlayPage_showsAppNameInToggleCard() {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                FirstRunPermissionPage(step = FirstRunPermissionStep.Overlay, onAllow = {}, onLater = {})
            }
        }
        compose.onNodeWithText("다른 앱 위에 표시를\n허용해 주세요").assertExists()
        compose.onNodeWithText("이르나").assertExists()
        compose.onNodeWithText("다른 앱 위에 표시 허용하기").assertExists()
    }

    @Test
    fun notificationSheet_showsCopy_andLaterAndAllowWork() {
        var allowed = false
        var later = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                FirstRunNotificationSheet(onAllow = { allowed = true }, onLater = { later = true })
            }
        }
        compose.onNodeWithTag(FIRST_RUN_NOTIF_CARD_TAG).assertExists()
        compose.onNodeWithText("알림을 허용해 주세요").assertExists()
        compose.onNodeWithText("알림을 허용해야\n알람 화면이 제때 떠요").assertExists()
        compose.onNodeWithText("나중에").performClick()
        compose.onNodeWithText("허용하기").performClick()
        assertThat(later).isTrue()
        assertThat(allowed).isTrue()
    }
}
