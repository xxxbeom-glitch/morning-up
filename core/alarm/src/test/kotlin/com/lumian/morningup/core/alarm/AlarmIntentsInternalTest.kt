package com.lumian.morningup.core.alarm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * TSK-517: 첫 화면(런처 입구)은 다른 앱도 열 수 있어요. 알람 편집, 배터리 시트를 여는 값은
 * 우리 앱이 만든 표시가 있을 때만 받아요.
 */
@RunWith(RobolectricTestRunner::class)
class AlarmIntentsInternalTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun markedIntent_isInternal() {
        val intent = AlarmIntents.markInternal(context, Intent(Intent.ACTION_MAIN))
            .putExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID, 3L)
        assertThat(AlarmIntents.isInternal(context, intent)).isTrue()
    }

    @Test
    fun extrasWithoutMark_areNotInternal() {
        // 다른 앱이 값만 넣어 연 경우.
        val intent = Intent(Intent.ACTION_MAIN)
            .putExtra(AlarmIntents.EXTRA_EDIT_ALARM_ID, 3L)
            .putExtra(AlarmIntents.EXTRA_OPEN_BATTERY_SHEET, true)
        assertThat(AlarmIntents.isInternal(context, intent)).isFalse()
        assertThat(AlarmIntents.isInternal(context, null)).isFalse()
    }

    @Test
    fun markOfWrongType_isNotInternal() {
        val intent = Intent(Intent.ACTION_MAIN).putExtra(AlarmIntents.EXTRA_INTERNAL_TOKEN, "fake")
        assertThat(AlarmIntents.isInternal(context, intent)).isFalse()
    }

    @Test
    fun markMadeByOtherApp_isNotInternal() {
        // 다른 앱 이름으로 만든 PendingIntent는 받지 않아요.
        val token = PendingIntent.getBroadcast(
            context,
            0,
            Intent("x").setPackage("com.example.other"),
            PendingIntent.FLAG_IMMUTABLE,
        )
        shadowOf(token).setCreatorPackage("com.example.other")
        val intent = Intent(Intent.ACTION_MAIN).putExtra(AlarmIntents.EXTRA_INTERNAL_TOKEN, token)
        assertThat(AlarmIntents.isInternal(context, intent)).isFalse()
    }
}
