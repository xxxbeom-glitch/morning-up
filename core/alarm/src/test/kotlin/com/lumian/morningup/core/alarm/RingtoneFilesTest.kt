package com.lumian.morningup.core.alarm

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.ring.RingtoneFiles
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.Ringtones
import org.junit.Test

/** 목록의 모든 알람음에 소리 파일이 붙어 있고, 모르는 소리는 기본 알람음(기본벨 '봄')이에요. */
class RingtoneFilesTest {
    @Test
    fun everyListedSound_hasOwnFile() {
        val listed = Ringtones.all.map { it.id }
        assertThat(RingtoneFiles.ids).containsExactlyElementsIn(listed)
        assertThat(listed.map { RingtoneFiles.rawFor(it) }).containsNoDuplicates()
        assertThat(RingtoneFiles.rawFor("hiphop_6")).isEqualTo(R.raw.ringtone_hiphop_6)
    }

    @Test
    fun unknownOldOrSilent_usesDefault() {
        val default = R.raw.ringtone_bell_1
        assertThat(RingtoneFiles.rawFor(Alarm.DEFAULT_SOUND_ID)).isEqualTo(default)
        listOf(null, "deleted_sound", Alarm.RANDOM_SOUND_ID, "default", "douceur", Alarm.SILENT_SOUND_ID).forEach {
            assertThat(RingtoneFiles.rawFor(it)).isEqualTo(default)
        }
    }
}
