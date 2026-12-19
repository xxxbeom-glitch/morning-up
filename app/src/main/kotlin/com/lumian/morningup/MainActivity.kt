package com.lumian.morningup

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import com.lumian.morningup.core.alarm.AlarmIntents
import com.lumian.morningup.core.alarm.BatteryReminder
import com.lumian.morningup.core.alarm.ForceStopTrace
import com.lumian.morningup.core.alarm.NextAlarmNotice
import com.lumian.morningup.core.alarm.NowProvider
import com.lumian.morningup.core.alarm.PreRingCheck
import com.lumian.morningup.core.alarm.SilencedRingLog
import com.lumian.morningup.core.alarm.ring.AlarmDndOverride
import com.lumian.morningup.core.alarm.ring.AlarmVolumeGuard
import com.lumian.morningup.core.alarm.ring.RingController
import com.lumian.morningup.core.alarm.ring.RingNotifications
import com.lumian.morningup.core.alarm.ring.RingScreenPresence
import com.lumian.morningup.core.data.session.RingSessionStore
import com.lumian.morningup.core.designsystem.component.MorningOverlayRoot
import com.lumian.morningup.core.designsystem.theme.FitDesignWidth
import com.lumian.morningup.core.designsystem.theme.rememberThemeMode
import com.lumian.morningup.core.model.PermissionChecker
import com.lumian.morningup.core.model.PermissionStep
import com.lumian.morningup.core.model.engine.AlarmRescheduler
import com.lumian.morningup.feature.settings.OnboardingStore
import com.lumian.morningup.ring.RingActivity
import com.lumian.morningup.ui.AppTheme
import com.lumian.morningup.ui.ColdStartSplash
import com.lumian.morningup.ui.MorningNavHost
import com.lumian.morningup.ui.isNightAt
import com.lumian.morningup.ui.rememberNightByClock
import com.lumian.morningup.ui.shouldShowColdStartSplash
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var rescheduler: AlarmRescheduler

    @Inject lateinit var now: NowProvider

    @Inject lateinit var sessions: RingSessionStore

    @Inject lateinit var notifications: RingNotifications

    @Inject lateinit var diagnostics: AlarmDiagnostics

    @Inject lateinit var permissions: PermissionChecker

    @Inject lateinit var onboarding: OnboardingStore

    @Inject lateinit var batteryReminder: BatteryReminder

    @Inject lateinit var preRing: PreRingCheck

    @Inject lateinit var nextAlarmNotice: NextAlarmNotice

    @Inject lateinit var dndOverride: AlarmDndOverride

    @Inject lateinit var volumeGuard: AlarmVolumeGuard

    @Inject lateinit var forceStop: ForceStopTrace

    @Inject lateinit var silencedRings: SilencedRingLog

    @Inject lateinit var ringController: RingController

    /** 돌아온 뒤 권한을 다시 읽는 일(ISS-192). */
    private var recheckPermissions: Job? = null

    /** 지난 알람이 방해 금지 때문에 소리 없이 울렸으면 true(TSK-177 R2). 홈이 창을 한 번 띄우고 비워요. */
    private val silencedRingNotice = MutableStateFlow(false)

    /** 열어 달라는 편집 화면의 알람 id. 화면 길이 받아 열면 비워요. */
    private val editRequests = MutableStateFlow<Long?>(null)

    /** 배터리 전날 밤 알림으로 열렸을 때 열어 달라는 권한 시트 단계. 화면 길이 받아 열면 비워요. */
    private val permissionRequests = MutableStateFlow<PermissionStep?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // 버튼식 내비게이션 바 뒤에도 흰 막을 깔지 않고 화면 바탕색이 이어지게 해요.
        // 아이콘 색은 폰 다크 모드가 아니라 화면과 같이 시각을 따라요(결정 279). now는 super.onCreate에서 들어와 그 뒤에 불러요.
        super.onCreate(savedInstanceState)
        val barStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isNightAt(now.now()) }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
        // 안드로이드 12+ 시스템 시작 화면은 나가는 애니메이션 없이 바로 걷어요(11-19 사용자 지시).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) splashScreen.setOnExitAnimationListener { it.remove() }
        // 미션 확인용 앱(11-20 사용자 지시)은 알람 예약, 울림 이어가기, 배터리 알림, 온보딩을 하지 않아요.
        if (!BuildConfig.MISSION_ONLY) startAlarmUpkeep()
        val opensEditor = AlarmIntents.isInternal(this, intent) &&
            (intent?.getLongExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID, NO_ALARM) ?: NO_ALARM) != NO_ALARM
        if (savedInstanceState == null && !BuildConfig.MISSION_ONLY) readEditRequest(intent)
        // 첫 실행이면 온보딩부터(결정 131). 한 번 정하면 화면을 다시 그려도 바꾸지 않아요.
        // 온보딩 전용 확인 앱(11-19 사용자 지시)은 켤 때마다 온보딩만 보여요.
        val showOnboarding = !BuildConfig.MISSION_ONLY && (BuildConfig.ONBOARDING_ONLY || !onboarding.isDone)
        // 런처로 새로 켤 때마다 짧은 스플래시(TSK-434). 회전, 알림에서 편집, 울림 화면에서 홈으로는 보이지 않아요.
        val coldSplash = !BuildConfig.MISSION_ONLY && shouldShowColdStartSplash(
            restored = savedInstanceState != null,
            showOnboarding = showOnboarding,
            action = intent?.action,
            categories = intent?.categories,
            opensEditor = opensEditor,
        )
        // 다음에 켤 때 시스템 시작 화면 바탕: 온보딩이 남았으면 O1 남색, 아니면 창 바탕(TSK-359, values-v33).
        chooseSplashTheme(onboardingNext = showOnboarding)
        setContent {
            FitDesignWidth {
                // 테마는 폰 다크 모드 설정이 아니라 시각을 따라요(결정 279, TSK-530). 4:00~17:59 라이트, 18:00~3:59 다크.
                // 온보딩, 미션, 울림, 라운지, 구독은 밤에도 라이트예요(결정 276, LightOnly).
                // 온보딩 전용 확인 앱만 라이트 한 바퀴, 다크 한 바퀴를 차례로 보여요(11-20 사용자 요청).
                var demoDark by rememberSaveable { mutableStateOf(false) }
                val nightByClock = rememberNightByClock(now::now)
                // 디버그 빌드는 adb THEME 명령으로 라이트, 다크를 고정할 수 있어요(TSK-166, TSK-270).
                val themeMode = rememberThemeMode(enabled = BuildConfig.DEBUG)
                val night = if (BuildConfig.ONBOARDING_ONLY) demoDark else themeMode.isDark(nightByClock)
                AppTheme(night = night) {
                    // 결정 시트(전원 종료 방지 등)를 하단 메뉴와 시스템 바 뒤까지 덮어 그리는 자리.
                    MorningOverlayRoot {
                        MorningNavHost(
                            editRequests = editRequests,
                            onEditRequestHandled = { editRequests.value = null },
                            permissionRequests = permissionRequests,
                            onPermissionRequestHandled = { permissionRequests.value = null },
                            silencedRingNotice = silencedRingNotice,
                            onSilencedRingNoticeHandled = { silencedRingNotice.value = false },
                            showOnboarding = showOnboarding,
                            onOnboardingFinished = {
                                onboarding.markDone()
                                if (!BuildConfig.ONBOARDING_ONLY) chooseSplashTheme(onboardingNext = false)
                                // 다크 바퀴까지 마치면 라이트 스플래시부터 다시 시작해요.
                                demoDark = false
                            },
                            onboardingOnly = BuildConfig.ONBOARDING_ONLY,
                            onOnboardingLightRoundFinished = if (BuildConfig.ONBOARDING_ONLY) {
                                { demoDark = true }
                            } else {
                                null
                            },
                            missionOnly = BuildConfig.MISSION_ONLY,
                        )
                    }
                    ColdStartSplash(show = coldSplash)
                }
            }
        }
    }

    /**
     * 안드로이드 13+ 시스템 시작 화면 테마를 골라요(다음 실행부터 적용). 처음 깔면 매니페스트 테마(O1 남색)라
     * 첫 실행 O1 스플래시와 바로 이어지고, 온보딩을 마치면 창 바탕과 같은 테마로 바꿔 눈에 안 보이게 해요.
     */
    private fun chooseSplashTheme(onboardingNext: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val theme = if (onboardingNext) R.style.Theme_MorningUp else R.style.Theme_MorningUp_PlainSplash
        splashScreen.setSplashScreenTheme(theme)
    }

    /** 원래 앱이 켤 때 하는 알람 관리: 울리던 알람 이어가기, 예약 맞추기, 배터리 알림 예약, 권한 진단. */
    private fun startAlarmUpkeep() {
        lifecycleScope.launch {
            // 울리는 중인 알람이 있으면 끌 수 있는 울림 화면으로 보내요(알림을 못 띄운 경우의 길).
            if (sessions.load() != null) {
                startActivity(Intent(this@MainActivity, RingActivity::class.java))
            } else {
                // 울리는 알람이 없는데 남은 울림, 기다림 알림이 있으면 지워요(앱을 새로 깐 뒤 등).
                notifications.cancelRinging()
            }
            // 앱을 열 때마다 예약을 맞춰요. 시스템 신호를 놓쳤거나 예약이 지워진 경우를 메워요.
            // 강제 종료로 예약이 지워졌으면 다시 맞춘 뒤 한 번 알려요(TSK-177 답 6).
            val forced = forceStop.begin()
            rescheduler.rescheduleAll(now.now())
            forceStop.finish(forced)
            // 울리기 10분 전 방해 금지 점검을 다음 알람에 맞춰 잡아요(TSK-177 답 2).
            preRing.schedule()
            // '다음 알람 늘 보이기'를 켰으면 알림을 다음 알람에 맞춰 늘 고쳐요(결정 179).
            nextAlarmNotice.start()
            // 강제 종료로 못 돌린 방해 금지를 돌려요(ISS-057).
            dndOverride.recoverLeftover()
            // 울리는 중 강제 종료돼 올라간 채 남은 알람 음량도 돌려요(ISS-237).
            volumeGuard.recoverLeftover()
        }
        // 배터리 전날 밤 확인을 예약해요(결정 113, 119). 밤마다 스스로 다음 날을 다시 잡아요.
        // 온보딩 전용 확인 앱은 배터리 알림을 보내지 않아요(원래 앱과 겹치지 않게).
        if (!BuildConfig.ONBOARDING_ONLY) batteryReminder.schedule()
        checkAlertPermissions()
    }

    override fun onStart() {
        super.onStart()
        HomeVisibility.started()
    }

    override fun onPause() {
        recheckPermissions?.cancel()
        super.onPause()
    }

    override fun onStop() {
        HomeVisibility.stopped()
        super.onStop()
    }

    /** 기기 설정에서 권한을 바꾸고 돌아오면 바로 다시 확인해요(3번 흐름 표 14). */
    override fun onResume() {
        super.onResume()
        if (!BuildConfig.MISSION_ONLY) openRingScreenIfRinging()
        permissions.refresh()
        // ISS-192: 폰 설정에서 권한을 켜고 바로 돌아오면 폰이 아직 옛 값을 줄 때가 있어(다른 앱 위 표시, 전체 화면 알림 등)
        // 띠가 남았어요. 돌아온 뒤 잠시 몇 번 더 읽어 띠를 바로 걷어요. 화면을 떠나면 그만둬요.
        recheckPermissions?.cancel()
        recheckPermissions = lifecycleScope.launch {
            PERMISSION_RECHECK_DELAYS.forEach { wait ->
                delay(wait)
                permissions.refresh()
            }
        }
        // 방해 금지 접근 권한을 켜고 돌아오면 남아 있던 '알람만 허용'을 바로 꺼요(ISS-059). 앱을 새로 열 때만 하던 일이에요.
        dndOverride.recoverLeftover()
        if (!BuildConfig.MISSION_ONLY && silencedRings.takePending()) silencedRingNotice.value = true
    }

    /**
     * ISS-188: 권한이 없어 울림 화면이 못 떴어도, 울리는 중에 앱을 열면(다시 앞으로 오거나 화면을 켜 홈이 보이면)
     * 끌 수 있는 울림 화면으로 보내요. 처음 켤 때(onCreate)만 하던 일이라 떠 있던 홈으로 돌아오면 그대로였어요.
     */
    private fun openRingScreenIfRinging() {
        val session = ringController.session.value
        if (!RingScreenPresence.needsScreen(session)) return
        diagnostics.record("ring_screen_from_app", session?.plan?.alarmId, session?.phase?.name.orEmpty())
        startActivity(Intent(this, RingActivity::class.java))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readEditRequest(intent)
    }

    /**
     * 상태 표시줄 알람 아이콘으로 열렸으면 그 알람의 편집 화면을, 배터리 전날 밤 알림으로 열렸으면
     * 나중용 권한 시트 2단계를 열어 달라고 남겨요.
     * 첫 화면은 런처 입구라 다른 앱도 열 수 있어서, 우리 앱 알림에서 온 표시가 있을 때만 받아요(TSK-517).
     * 표시가 없으면 두 값을 지우고 그냥 홈을 열어요.
     */
    private fun readEditRequest(intent: Intent?) {
        if (intent != null && !AlarmIntents.isInternal(this, intent)) {
            intent.removeExtra(AlarmIntents.EXTRA_OPEN_BATTERY_SHEET)
            intent.removeExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID)
            return
        }
        if (intent?.getBooleanExtra(AlarmIntents.EXTRA_OPEN_BATTERY_SHEET, false) == true) {
            permissionRequests.value = PermissionStep.Optional
            intent.removeExtra(AlarmIntents.EXTRA_OPEN_BATTERY_SHEET)
        }
        val id = intent?.getLongExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID, NO_ALARM) ?: NO_ALARM
        if (id != NO_ALARM) {
            editRequests.value = id
            intent?.removeExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID)
        }
    }

    /**
     * 앱을 열 때는 권한 창을 띄우지 않아요(F21). 첫 알람을 저장할 때 한 번 묻고, 나머지는 H2 배너와 설정으로 안내해요.
     * 여기서는 전체 화면 권한이 꺼진 것만 진단 기록에 남겨요.
     */
    private fun checkAlertPermissions() {
        if (!notifications.canShowFullScreen()) diagnostics.record("full_screen_intent_denied")
    }

    private companion object {
        const val NO_ALARM = -1L

        /** 돌아온 뒤 권한을 다시 읽는 간격(합쳐서 약 3초). */
        val PERMISSION_RECHECK_DELAYS = listOf(400L, 600L, 1_000L, 1_000L)
    }
}
