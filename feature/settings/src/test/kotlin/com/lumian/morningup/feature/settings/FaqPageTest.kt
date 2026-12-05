package com.lumian.morningup.feature.settings

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** T6 자주 묻는 질문(12-05): 앱 안 화면 없이 노션 FAQ를 폰 기본 브라우저(ACTION_VIEW)로 열어요. */
@RunWith(RobolectricTestRunner::class)
class FaqPageTest {
    @Test
    fun faqUrl_isPublicNotionPage() {
        assertThat(FAQ_URL).startsWith("https://")
        assertThat(FAQ_URL).contains("notion.site")
    }

    @Test
    fun openFaqExternally_startsActionViewWithFaqUrl() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        openFaqExternally(app)
        val started = shadowOf(app).nextStartedActivity
        assertThat(started.action).isEqualTo(Intent.ACTION_VIEW)
        assertThat(started.dataString).isEqualTo(FAQ_URL)
        assertThat(started.flags and Intent.FLAG_ACTIVITY_NEW_TASK).isNotEqualTo(0)
    }
}
