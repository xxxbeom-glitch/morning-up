package com.lumian.morningup.feature.settings

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** TSK-527: 앱 정보 '개인정보 처리방침'은 공개 방침을 폰 기본 브라우저로 열어요. */
@RunWith(RobolectricTestRunner::class)
class PrivacyLinkTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun opensPublicPolicyInBrowser() {
        openPrivacyExternally(app)
        val started = shadowOf(app).nextStartedActivity
        assertThat(started.action).isEqualTo(Intent.ACTION_VIEW)
        assertThat(started.dataString).isEqualTo("https://irna-plz.cc/privacy/")
        assertThat(started.flags and Intent.FLAG_ACTIVITY_NEW_TASK).isNotEqualTo(0)
    }

    /** 브라우저가 없는 폰: 여는 앱이 없으면 시스템이 예외를 내요. 앱은 죽지 않아요. */
    @Test
    fun withoutBrowser_doesNotCrash() {
        shadowOf(app).checkActivities(true)
        openPrivacyExternally(app)
        assertThat(shadowOf(app).nextStartedActivity).isNull()
    }
}
