package com.lumian.morningup.ui

import android.content.Intent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 앱을 새로 켤 때 스플래시를 보일지(TSK-434), 보이면 O1과 같은 움직임 판인지(TSK-504). */
@RunWith(RobolectricTestRunner::class)
class ColdStartSplashTest {
    @get:Rule
    val compose = createComposeRule()

    private val launcher = setOf(Intent.CATEGORY_LAUNCHER)

    private fun show(
        restored: Boolean = false,
        onboarding: Boolean = false,
        action: String? = Intent.ACTION_MAIN,
        categories: Set<String>? = launcher,
        editor: Boolean = false,
    ) = shouldShowColdStartSplash(restored, onboarding, action, categories, editor)

    @Test
    fun launcherStart_showsSplash() {
        assertThat(show()).isTrue()
    }

    @Test
    fun rotationOrRecreate_doesNotShow() {
        assertThat(show(restored = true)).isFalse()
    }

    @Test
    fun firstRunOnboarding_keepsO1Only() {
        assertThat(show(onboarding = true)).isFalse()
    }

    @Test
    fun notificationOrRingScreenIntent_doesNotShow() {
        // 알림에서 편집, 울림 화면에서 홈으로는 런처 intent가 아니에요.
        assertThat(show(action = null, categories = null)).isFalse()
        assertThat(show(editor = true)).isFalse()
    }

    private fun runSplash(show: Boolean, reduceMotion: Boolean) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            MorningTheme(darkTheme = false, reduceMotion = reduceMotion) { ColdStartSplash(show = show) }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun logo() = compose.onNodeWithContentDescription(SPLASH_DESC)

    /** 콜드 스타트는 O1과 같은 움직임 판(1.8초)이라 정지 판 길이(1.2초)가 지나도 남아 있고, 끝나면 홈으로 사라져요. */
    @Test
    fun coldStart_usesO1AnimatedSplash_thenGoesHome() {
        runSplash(show = true, reduceMotion = false)
        logo().assertExists()
        compose.mainClock.advanceTimeBy(STILL_MILLIS + FADE_MARGIN)
        logo().assertExists()
        compose.mainClock.advanceTimeBy(ANIMATED_MILLIS - STILL_MILLIS + FADE_MARGIN)
        logo().assertDoesNotExist()
    }

    /** 움직임 줄이기를 켠 폰은 O1처럼 다 끝난 로고만 짧게 보여요. */
    @Test
    fun coldStart_reduceMotion_keepsShortStillSplash() {
        runSplash(show = true, reduceMotion = true)
        logo().assertExists()
        compose.mainClock.advanceTimeBy(STILL_MILLIS + FADE_MARGIN)
        logo().assertDoesNotExist()
    }

    /** 회전, 알림에서 편집, 울림 화면에서 홈 등 스플래시가 없는 경우는 그대로 안 보여요. */
    @Test
    fun noSplashCase_showsNothing() {
        runSplash(show = false, reduceMotion = false)
        logo().assertDoesNotExist()
    }

    private companion object {
        const val SPLASH_DESC = "이르나"
        const val ANIMATED_MILLIS = 1_800L
        const val STILL_MILLIS = 1_200L
        const val FADE_MARGIN = 300L
    }
}
