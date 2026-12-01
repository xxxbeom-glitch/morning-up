package com.lumian.morningup.feature.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private fun report(vararg off: AlarmPermission) =
        PermissionReport(AlarmPermission.entries.associateWith { it !in off })

    private fun setT1(
        report: PermissionReport,
        onOpen: () -> Unit = {},
        onSubscribe: () -> Unit = {},
        onAppInfo: () -> Unit = {},
    ) {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                SettingsScreen(
                    report = report,
                    onOpenPermissions = onOpen,
                    onSubscribe = onSubscribe,
                    onAppInfo = onAppInfo,
                )
            }
        }
    }

    /** TSK-270: 출시 앱처럼 '화면 모드(임시)' 줄은 화면에 없어요. 화면 모드는 디버그 adb THEME 명령으로 바꿔요. */
    @Test
    fun themeModeRow_absent() {
        setT1(report())
        compose.onNodeWithText("화면 모드(임시)").assertDoesNotExist()
    }

    @Test
    fun t1_requiredOff_needsAttention_andOpensPermissionPage() {
        var opened = false
        setT1(report(AlarmPermission.Overlay), onOpen = { opened = true })
        compose.onNodeWithText("확인이 필요해요").assertExists()
        compose.onNodeWithText("알람 권한 체크하기").performClick()
        assertThat(opened).isTrue()
    }

    @Test
    fun t1_optionalOff_noValue() {
        setT1(report(AlarmPermission.Battery, AlarmPermission.Location, AlarmPermission.AlarmVolume))
        compose.onNodeWithText("확인이 필요해요").assertDoesNotExist()
    }

    @Test
    fun t1_silenced_needsAttention() {
        setT1(report().copy(alarmsSilenced = true))
        compose.onNodeWithText("확인이 필요해요").assertExists()
    }

    /** ISS-077: 확정안 1455:34400. 배너, 카드 셋, 줄 이름만. 옛 묶음 이름과 뺀 줄은 없어요. */
    @Test
    fun t1_confirmedLayout() {
        setT1(report())
        listOf(
            "더 짜증나는 기상미션",
            "시작하기",
            "알람 권한 체크하기",
            "전원 종료 방지",
            "다음 알람 항상 표시",
            "외부 스피커, 이어폰으로 출력하기",
            "자주 묻는 질문",
            "앱 정보",
        ).forEach { compose.onNodeWithText(it).assertExists() }
        listOf(
            "알람이 잘 울리게",
            "미션 중",
            "도움",
            "방해 금지 모드에서 허용하기",
            "알람 미리 울려 보기",
            "한 주 시작 요일",
            "알람 자동 해제",
            "언어",
            "문의하기",
            "버전",
            "실험실",
        ).forEach { compose.onNodeWithText(it).assertDoesNotExist() }
    }

    @Test
    fun t1_bannerOpensSubscribe_andAppInfoRow() {
        var subscribe = false
        var info = false
        setT1(report(), onSubscribe = { subscribe = true }, onAppInfo = { info = true })
        compose.onNodeWithText("시작하기").performClick()
        compose.onNodeWithText("앱 정보").performScrollTo().performClick()
        assertThat(subscribe).isTrue()
        assertThat(info).isTrue()
    }

    /** T1-5 앱 정보: 라이선스, 문의하기, 버전. 약관 주소가 없으면 두 줄을 숨겨요. */
    @Test
    fun appInfo_rows() {
        var support = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                AppInfoPage(versionName = "1.0.0", onBack = {}, onLicenses = {}, onSupport = { support = true })
            }
        }
        compose.onNodeWithText("오픈소스 라이선스").assertExists()
        compose.onNodeWithText("1.0.0").assertExists()
        compose.onNodeWithText("이용약관").assertDoesNotExist()
        compose.onNodeWithText("개인정보 처리방침").assertDoesNotExist()
        compose.onNodeWithText("문의하기").performClick()
        assertThat(support).isTrue()
    }

    /** T1-9 구독하기: 화면 글과 버튼이 보이고 닫기가 돼요. 결제는 하지 않아요. */
    @Test
    fun subscribe_page() {
        var closed = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                SubscribePage(onClose = { closed = true })
            }
        }
        listOf("구독하기", "월 구독", "14일 무료 체험", "100원", "다음 달부터 월 4,900원", "연 구독", "준비 중입니다")
            .forEach { compose.onNodeWithText(it).assertExists() }
        compose.onNodeWithText("14일 무료 체험 시작하기").assertExists()
        compose.onNodeWithContentDescription("닫기").performClick()
        assertThat(closed).isTrue()
    }

    private fun setPage(
        report: PermissionReport,
        samsung: Boolean,
        exactAlarm: Boolean = false,
        onOpenSupport: (() -> Unit)? = null,
        onOpen: (AlarmPermission) -> Unit = {},
    ) {
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                PermissionPage(
                    report = report,
                    showSamsungSleep = samsung,
                    onBack = {},
                    onOpen = onOpen,
                    onOpenSamsungSleep = {},
                    showExactAlarm = exactAlarm,
                    onOpenSupport = onOpenSupport,
                )
            }
        }
    }

    /** TSK-294: T2 맨 아래 '그래도 알람이 안 울리면 문의하기'. 길이 없으면 줄도 없어요. */
    @Test
    fun page_bottomSupportRow_opensSupport() {
        var opened = 0
        setPage(report(AlarmPermission.Battery), samsung = false, onOpenSupport = { opened++ })
        compose.onNodeWithText("그래도 알람이 안 울리면 문의하기").performScrollTo().performClick()
        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun page_withoutSupport_hidesSupportRow() {
        setPage(report(AlarmPermission.Battery), samsung = false)
        compose.onNodeWithText("그래도 알람이 안 울리면 문의하기").assertDoesNotExist()
    }

    @Test
    fun page_android12_showsExactAlarmRow() {
        var opened: AlarmPermission? = null
        setPage(report(AlarmPermission.ExactAlarm), samsung = false, exactAlarm = true) { opened = it }
        compose.onNodeWithText("정확한 알람").assertExists().performClick()
        assertThat(opened).isEqualTo(AlarmPermission.ExactAlarm)
    }

    @Test
    fun exactAlarmRow_onlyAndroid12() {
        assertThat(listOf(30, 31, 32, 33).map(::exactAlarmRowVisible))
            .containsExactly(false, true, true, false).inOrder()
    }

    @Test
    fun page_threeCards_noExactAlarm() {
        setPage(report(AlarmPermission.ExactAlarm), samsung = true)
        compose.onNodeWithText("필수 권한").assertExists()
        compose.onNodeWithText("선택 권한").assertExists()
        compose.onNodeWithText("기타").performScrollTo().assertExists()
        compose.onNodeWithText("다른 앱 위에 표시").assertExists()
        compose.onNodeWithText("위치").assertExists()
        compose.onNodeWithText("절전 예외 앱에 추가").performScrollTo().assertExists()
        compose.onNodeWithText("정확한 알람").assertDoesNotExist()
    }

    @Test
    fun page_rowsOpenTheirSetting() {
        val opened = mutableListOf<AlarmPermission>()
        setPage(report(), samsung = false) { opened += it }
        compose.onNodeWithText("절전 예외 앱에 추가").assertDoesNotExist()
        compose.onNodeWithText("배터리 사용 제한 없음").performScrollTo().performClick()
        compose.onNodeWithText("알람 음량").performScrollTo().performClick()
        assertThat(opened).containsExactly(AlarmPermission.Battery, AlarmPermission.AlarmVolume).inOrder()
    }
}
