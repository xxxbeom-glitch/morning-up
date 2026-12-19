package com.lumian.morningup.feature.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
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
        setT1(report(AlarmPermission.Battery, AlarmPermission.AlarmVolume))
        compose.onNodeWithText("확인이 필요해요").assertDoesNotExist()
    }

    @Test
    fun t1_silenced_needsAttention() {
        setT1(report().copy(alarmsSilenced = true))
        compose.onNodeWithText("확인이 필요해요").assertExists()
    }

    /** 확정안 T1 `1974:40643`(결정 273): 구독 배너 없이 카드 셋, 줄 이름만. 옛 묶음 이름과 뺀 줄은 없어요. */
    @Test
    fun t1_confirmedLayout() {
        setT1(report())
        listOf(
            "알람 권한 체크하기",
            "전원 종료 방지",
            "다음 알람 항상 표시",
            "외부 스피커, 이어폰으로 출력하기",
            "자주 묻는 질문",
            "앱 정보",
        ).forEach { compose.onNodeWithText(it).assertExists() }
        listOf(
            "더 짜증나는 기상미션",
            "시작하기",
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
    fun t1_noSubscriptionBanner_andAppInfoRow() {
        // 결정 271, 273(피그마 T1 `1974:40643`): 1차 출시는 무료라 구독 카드가 없어요.
        var info = false
        setT1(report(), onAppInfo = { info = true })
        compose.onNodeWithText("시작하기").assertDoesNotExist()
        compose.onNodeWithText("앱 정보").performScrollTo().performClick()
        assertThat(info).isTrue()
    }

    /** T1-5 앱 정보(FB-28-2): 머리에 버전, 문의하기와 라이선스 카드. 이을 곳이 없는 줄(약관, 방침, 저작권)은 숨겨요. */
    @Test
    fun appInfo_rows_hidesUnlinkedRows() {
        var support = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                AppInfoPage(versionName = "1.0.0", onBack = {}, onLicenses = {}, onSupport = { support = true })
            }
        }
        compose.onNodeWithText("오픈소스 라이선스").assertExists()
        compose.onNodeWithText("버전 1.0.0").assertExists()
        compose.onNodeWithText("이용약관").assertDoesNotExist()
        compose.onNodeWithText("개인정보 처리방침").assertDoesNotExist()
        compose.onNodeWithText("문의하기").performClick()
        assertThat(support).isTrue()
    }

    /** TSK-527: 방침을 이으면 '개인정보 처리방침' 줄이 보이고 눌려요. 이용약관은 주소가 없어 그대로 숨겨요. */
    @Test
    fun appInfo_privacyRow_opensPrivacy() {
        var privacy = 0
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                AppInfoPage(
                    versionName = "1.0.0",
                    onBack = {},
                    onLicenses = {},
                    onSupport = {},
                    onPrivacy = { privacy++ },
                )
            }
        }
        compose.onNodeWithText("이용약관").assertDoesNotExist()
        compose.onNodeWithText("개인정보 처리방침").performScrollTo().performClick()
        assertThat(privacy).isEqualTo(1)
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

    /** TSK-294: T2 맨 아래 '문의하기'(피그마 contact). 길이 없으면 버튼도 없어요. */
    @Test
    fun page_bottomSupportRow_opensSupport() {
        var opened = 0
        setPage(report(AlarmPermission.Battery), samsung = false, onOpenSupport = { opened++ })
        compose.onNodeWithText("문의하기").performScrollTo().performClick()
        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun page_withoutSupport_hidesSupportRow() {
        setPage(report(AlarmPermission.Battery), samsung = false)
        compose.onNodeWithText("문의하기").assertDoesNotExist()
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

    /** TSK-440: 피그마 T2(1583:20251) 접는 카드 순서. 처음엔 필수 카드만 펼쳐져 있어요. 위치 줄은 없어요. */
    @Test
    fun page_accordionCards_requiredOpenFirst() {
        setPage(report(AlarmPermission.ExactAlarm), samsung = true)
        compose.onNodeWithText("알람 권한 체크하기").assertExists()
        listOf(
            "알람 필수 권한",
            "방해 금지 모드에서 허용하기",
            "수면 모드 앱 사용 제한에 추가하기",
            "배터리 사용 제한 해제하기",
            "알람 음량 확인하기",
        ).forEach { compose.onNodeWithText(it).performScrollTo().assertExists() }
        // TSK-494: 절전 예외 앱 카드는 뺐어요(카드 5개).
        compose.onNodeWithText("절전 예외 앱에 추가하기").assertDoesNotExist()
        compose.onNodeWithText("다른 앱 위에 표시").assertExists()
        compose.onNodeWithText("위치").assertDoesNotExist()
        compose.onNodeWithText("정확한 알람").assertDoesNotExist()
        // 다른 카드 안내는 접혀 있어요.
        compose.onNodeWithText("배터리 설정 열기").assertDoesNotExist()
    }

    /** TSK-494: 방해 금지 카드는 접근 권한이 아니라 '알람이 막히는지'로 완료를 정해요(ISS-198). */
    @Test
    fun page_dndCard_doneWhenAlarmsNotSilenced() {
        setPage(report(AlarmPermission.DoNotDisturb), samsung = false)
        compose.onNodeWithTag("${PERMISSION_STATUS_TAG}Needed", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun page_dndCard_neededWhenAlarmsSilenced() {
        setPage(report().copy(alarmsSilenced = true), samsung = false)
        compose.onNodeWithTag("${PERMISSION_STATUS_TAG}Needed", useUnmergedTree = true).assertExists()
    }

    /** TSK-494: 수면 모드 카드에 '수면 모드 열기' 버튼과 한 줄 설명이 있어요. */
    @Test
    fun page_sleepCard_hasOpenButtonAndNote() {
        var opened = 0
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = true) {
                PermissionPage(
                    report = report(),
                    showSamsungSleep = true,
                    onBack = {},
                    onOpen = {},
                    onOpenSamsungSleep = { opened++ },
                )
            }
        }
        compose.onNodeWithText("수면 모드 앱 사용 제한에 추가하기").performScrollTo().performClick()
        compose.onNodeWithText("'앱 사용 제한'이 없으면 쓰지 않는 거라 괜찮아요.").performScrollTo().assertExists()
        compose.onNodeWithText("수면 모드 열기").performScrollTo().performClick()
        assertThat(opened).isEqualTo(1)
    }

    /** 삼성 폰이 아니면 수면 모드와 절전 예외 카드가 없어요. */
    @Test
    fun page_notSamsung_hidesSamsungCards() {
        setPage(report(), samsung = false)
        compose.onNodeWithText("수면 모드 앱 사용 제한에 추가하기").assertDoesNotExist()
        compose.onNodeWithText("절전 예외 앱에 추가하기").assertDoesNotExist()
    }

    /** 카드를 펼치면 다른 카드는 접히고, 안내 버튼이 그 권한의 설정을 열어요. */
    @Test
    fun page_cardsOpenOneAtATime_buttonsOpenTheirSetting() {
        val opened = mutableListOf<AlarmPermission>()
        setPage(report(), samsung = false) { opened += it }
        compose.onNodeWithText("배터리 사용 제한 해제하기").performScrollTo().performClick()
        compose.onNodeWithText("다른 앱 위에 표시").assertDoesNotExist()
        compose.onNodeWithText("배터리 설정 열기").performScrollTo().performClick()
        compose.onNodeWithText("알람 음량 확인하기").performScrollTo().performClick()
        compose.onNodeWithText("배터리 설정 열기").assertDoesNotExist()
        compose.onNodeWithText("소리 및 진동 열기").performScrollTo().performClick()
        compose.onNodeWithText("방해 금지 모드에서 허용하기").performScrollTo().performClick()
        compose.onNodeWithText("방해 금지 설정 열기").performScrollTo().performClick()
        assertThat(opened)
            .containsExactly(AlarmPermission.Battery, AlarmPermission.AlarmVolume, AlarmPermission.DoNotDisturb)
            .inOrder()
    }

    /** 펼친 카드 머리를 다시 누르면 접혀요. */
    @Test
    fun page_tapOpenCard_collapses() {
        setPage(report(), samsung = false)
        compose.onNodeWithText("다른 앱 위에 표시").assertExists()
        compose.onNodeWithText("알람 필수 권한").performClick()
        compose.onNodeWithText("다른 앱 위에 표시").assertDoesNotExist()
    }

    /** ISS-129: 꺼진 필수 권한을 누르면 T2-2 안내 시트가 먼저 뜨고, 시트 버튼을 누르면 그때 설정을 열어요. */
    @Test
    fun page_requiredOff_showsStepSheetThenOpens() {
        val opened = mutableListOf<AlarmPermission>()
        setPage(report(AlarmPermission.Overlay), samsung = false) { opened += it }
        compose.onNodeWithText("다른 앱 위에 표시").performClick()
        assertThat(opened).isEmpty()
        compose.onNodeWithTag(STEP_SHEET_TAG).assertExists()
        compose.onNodeWithText("목록에서 '이르나'를 켜 주세요.").assertExists()
        compose.onNodeWithText("설정 열기").performClick()
        assertThat(opened).containsExactly(AlarmPermission.Overlay)
        compose.onNodeWithTag(STEP_SHEET_TAG).assertDoesNotExist()
    }

    /** 이미 켜진 필수 권한은 시트 없이 바로 열어요. 시트 닫기 X는 아무것도 열지 않아요. */
    @Test
    fun page_requiredOn_opensDirectly_sheetCloseOpensNothing() {
        val opened = mutableListOf<AlarmPermission>()
        setPage(report(AlarmPermission.Notifications), samsung = false) { opened += it }
        compose.onNodeWithText("전체 화면 알림").performClick()
        assertThat(opened).containsExactly(AlarmPermission.FullScreen)
        compose.onNodeWithText("알림").performClick()
        compose.onNodeWithText("허용하기").assertExists()
        compose.onNodeWithContentDescription("닫기").performClick()
        assertThat(opened).containsExactly(AlarmPermission.FullScreen)
    }
}
