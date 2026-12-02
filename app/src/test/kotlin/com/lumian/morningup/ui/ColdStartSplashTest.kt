package com.lumian.morningup.ui

import android.content.Intent
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** 앱을 새로 켤 때 짧은 스플래시를 보일지(TSK-434). */
class ColdStartSplashTest {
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
}
