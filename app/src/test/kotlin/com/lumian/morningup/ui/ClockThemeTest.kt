package com.lumian.morningup.ui

import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * 결정 279: 앱 화면과 홈 하늘은 폰 다크 모드가 아니라 시각을 따라요(4:00~17:59 라이트, 18:00~3:59 다크).
 * 홈 하늘이 라이트면 한낮, 다크면 밤인 것은 `:core:ui`의 HomeSkySceneModeTest가 봐요.
 */
@RunWith(RobolectricTestRunner::class)
class ClockThemeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var clock = at(12, 0)
    private var onboarding by mutableStateOf(false)
    private var homeDark: Boolean? = null
    private var lightOnlyDark: Boolean? = null
    private var background = 0

    private fun at(hour: Int, minute: Int, second: Int = 0): ZonedDateTime =
        ZonedDateTime.of(2026, 12, 19, hour, minute, second, 0, ZoneId.of("Asia/Seoul"))

    /** MainActivity와 같은 순서로 그려요. */
    private fun show(time: ZonedDateTime) {
        clock = time
        compose.setContent {
            AppTheme(night = rememberNightByClock { clock }) {
                homeDark = MorningTheme.colors.isDark
                background = MorningTheme.colors.backgroundBase.toArgb()
                if (onboarding) {
                    LightOnly {
                        lightOnlyDark = MorningTheme.colors.isDark
                        Text("온보딩")
                    }
                } else {
                    Text("홈")
                }
            }
        }
    }

    private fun assertNight(night: Boolean, step: String) {
        compose.waitForIdle()
        assertWithMessage("$step 화면").that(homeDark).isEqualTo(night)
        assertBarIcons(dark = !night, step = step)
        val window = compose.activity.window.decorView.background as ColorDrawable
        assertWithMessage("$step 창 바탕").that(window.color).isEqualTo(background)
    }

    private fun assertBarIcons(dark: Boolean, step: String) {
        val window = compose.activity.window
        val bars = WindowCompat.getInsetsController(window, window.decorView)
        assertWithMessage("$step 시스템 버튼").that(bars.isAppearanceLightNavigationBars).isEqualTo(dark)
        assertWithMessage("$step 상태 표시줄").that(bars.isAppearanceLightStatusBars).isEqualTo(dark)
    }

    private fun assertPhoneDark(expected: Boolean) {
        val mode = compose.activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        assertThat(mode == Configuration.UI_MODE_NIGHT_YES).isEqualTo(expected)
    }

    @Test
    fun boundaries() {
        assertThat(isNightAt(at(3, 59, 59))).isTrue()
        assertThat(isNightAt(at(4, 0))).isFalse()
        assertThat(isNightAt(at(17, 59, 59))).isFalse()
        assertThat(isNightAt(at(18, 0))).isTrue()
        assertThat(isNightAt(at(0, 0))).isTrue()
    }

    @Test
    @Config(qualifiers = "night")
    fun phoneDark_atNoon_isLight() {
        show(at(12, 0))
        assertPhoneDark(true)
        assertNight(false, "폰 다크, 낮")
    }

    @Test
    @Config(qualifiers = "notnight")
    fun phoneLight_atNight_isDark() {
        show(at(22, 0))
        assertPhoneDark(false)
        assertNight(true, "폰 라이트, 밤")
    }

    @Test
    fun keptOpen_changesExactlyAtEvening() = keptOpen(from = at(17, 58, 30), to = at(18, 0), night = true)

    @Test
    fun keptOpen_changesExactlyAtDawn() = keptOpen(from = at(3, 58, 30), to = at(4, 0), night = false)

    /** 1분 반 전에 켜 두고, 경계 1초 전까지는 그대로, 경계가 되면 바뀌는지 봐요. */
    private fun keptOpen(from: ZonedDateTime, to: ZonedDateTime, night: Boolean) {
        compose.mainClock.autoAdvance = false
        show(from)
        compose.mainClock.advanceTimeByFrame()
        assertNight(!night, "켠 직후")
        while (clock < to.minusSeconds(1)) passOneSecond()
        assertNight(!night, "경계 1초 전")
        // 시험 시계는 한 프레임(16ms) 단위라 조금 넉넉히 흘려요.
        repeat(2) { passOneSecond() }
        assertNight(night, "경계 뒤")
    }

    private fun passOneSecond() {
        clock = clock.plusSeconds(1)
        compose.mainClock.advanceTimeBy(1_000)
    }

    @Test
    fun comingBack_readsTheClockAgain() {
        compose.mainClock.autoAdvance = false
        show(at(17, 0))
        compose.mainClock.advanceTimeByFrame()
        assertNight(false, "뒤로 가기 전")
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        clock = at(23, 0)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        assertNight(true, "돌아온 뒤")
    }

    @Test
    fun phoneClockOrZoneChanged_readsTheClockAgain() {
        compose.mainClock.autoAdvance = false
        show(at(12, 0))
        compose.mainClock.advanceTimeByFrame()
        assertNight(false, "바꾸기 전")
        clock = at(20, 0)
        send(Intent.ACTION_TIME_CHANGED)
        assertNight(true, "시각을 바꾼 뒤")
        clock = at(20, 0).withZoneSameInstant(ZoneId.of("Europe/London"))
        send(Intent.ACTION_TIMEZONE_CHANGED)
        assertNight(false, "시간대를 바꾼 뒤")
    }

    /** 이 화면이 등록한 수신기에만 보내요. 매니페스트의 알람 수신기는 Hilt 앱이 있어야 돌아요. */
    private fun send(action: String) {
        val mine = shadowOf(compose.activity.application).registeredReceivers
            .filter { it.intentFilter.hasAction(action) && it.broadcastReceiver.javaClass.name.contains("ClockTheme") }
        assertThat(mine).hasSize(1)
        mine.single().broadcastReceiver.onReceive(compose.activity, Intent(action))
        // 바뀐 값이 화면에 알려지게 밀린 일을 먼저 돌려요.
        shadowOf(compose.activity.mainLooper).idle()
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
    }

    @Test
    fun onboarding_staysLightAtNight() {
        onboarding = true
        show(at(22, 0))
        compose.waitForIdle()
        assertThat(lightOnlyDark).isFalse()
        assertBarIcons(dark = true, step = "밤 온보딩")
        onboarding = false
        assertNight(true, "온보딩 뒤 홈")
    }
}
