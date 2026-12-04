package com.lumian.morningup.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** S5 알람음 목록 정의(TSK-453: newsounds 9묶음 46곡). */
class RingtonesTest {
    @Test
    fun nineGroups_fortySixTones_inFigmaOrder() {
        assertThat(Ringtones.groups.map { it.key }).containsExactly(
            "bell", "laurel", "musical", "upbeat", "orchestra", "jazz", "christmas", "calm", "hiphop",
        ).inOrder()
        assertThat(Ringtones.groups.map { it.ringtones.size }).containsExactly(6, 5, 4, 6, 4, 5, 5, 5, 6).inOrder()
        assertThat(Ringtones.all).hasSize(46)
    }

    @Test
    fun default_isFirstBell_andNewAlarmStartsWithIt() {
        assertThat(Alarm.DEFAULT_SOUND_ID).isEqualTo("bell_1")
        assertThat(Ringtones.all.first().id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Alarm(time = java.time.LocalTime.of(7, 0)).soundId).isEqualTo(Alarm.DEFAULT_SOUND_ID)
    }

    @Test
    fun oldSounds_areGone() {
        listOf(Alarm.RANDOM_SOUND_ID, "default", "douceur", "petits_rebonds", "morning").forEach {
            assertThat(Ringtones.contains(it)).isFalse()
        }
    }

    @Test
    fun ids_areUnique_andGroupsNotEmpty() {
        assertThat(Ringtones.all.map { it.id }).containsNoDuplicates()
        assertThat(Ringtones.groups.all { it.ringtones.isNotEmpty() }).isTrue()
    }

    @Test
    fun find_unknownOrOldId_fallsBackToDefault() {
        assertThat(Ringtones.find("deleted_sound").id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Ringtones.find(null).id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Ringtones.find(Alarm.SILENT_SOUND_ID).id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Ringtones.find(Alarm.RANDOM_SOUND_ID).id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Ringtones.find("douceur").id).isEqualTo(Alarm.DEFAULT_SOUND_ID)
        assertThat(Ringtones.find("jazz_3").id).isEqualTo("jazz_3")
    }
}
