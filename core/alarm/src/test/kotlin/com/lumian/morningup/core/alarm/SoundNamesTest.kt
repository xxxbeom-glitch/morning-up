package com.lumian.morningup.core.alarm

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.Ringtones
import com.lumian.morningup.core.model.SleepTracks
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** TSK-273: 목록의 모든 id, key에 화면 이름 리소스가 있어요. */
@RunWith(RobolectricTestRunner::class)
class SoundNamesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun everyIdHasName() {
        assertThat(SoundNames.ringtoneIds).containsExactlyElementsIn(Ringtones.all.map { it.id })
        assertThat(SoundNames.ringtoneGroupKeys).containsExactlyElementsIn(Ringtones.groups.map { it.key })
        assertThat(SoundNames.ringtoneEmojiKeys).containsExactlyElementsIn(Ringtones.groups.map { it.key })
        assertThat(SoundNames.sleepTrackIds).containsExactlyElementsIn(SleepTracks.all.map { it.id })
        assertThat(SoundNames.sleepGroupKeys).containsExactlyElementsIn(SleepTracks.groups.map { it.key })
    }

    @Test
    fun koreanNames() {
        // TSK-453: 곡 이름은 newsounds 파일 이름 그대로, 모르는 id는 기본 알람음(기본벨 '봄')이에요.
        assertThat(context.getString(SoundNames.ringtoneGroup("laurel"))).isEqualTo("라우럴")
        assertThat(SoundNames.ringtoneGroupEmoji("laurel")).isEqualTo("\uD83D\uDCE2")
        assertThat(context.getString(SoundNames.ringtone(Alarm.DEFAULT_SOUND_ID))).isEqualTo("봄")
        assertThat(context.getString(SoundNames.ringtone("orchestra_2"))).isEqualTo("새로운 왕비는 과연 누구인가")
        assertThat(context.getString(SoundNames.ringtone("jazz_3"))).isEqualTo("Closer, Dear")
        assertThat(context.getString(SoundNames.ringtone("douceur"))).isEqualTo("봄")
        assertThat(context.getString(SoundNames.sleepGroup("hard_to_sleep"))).isEqualTo("잠에 들기 어려울 때")
    }
}
