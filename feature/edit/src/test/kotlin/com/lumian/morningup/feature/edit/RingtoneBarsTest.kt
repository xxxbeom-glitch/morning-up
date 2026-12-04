package com.lumian.morningup.feature.edit

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.Ringtones
import org.junit.Test

class RingtoneBarsTest {
    @Test
    fun everyRingtoneExceptRandom_hasFortyOneBarsBetweenFloorAndOne() {
        Ringtones.all.filter { it.id != Alarm.RANDOM_SOUND_ID }.forEach { tone ->
            val bars = RingtoneBars.of(tone.id)
            assertThat(bars).isNotNull()
            assertThat(bars!!.size).isEqualTo(RingtoneBars.COUNT)
            bars.forEach { assertThat(it).isIn(com.google.common.collect.Range.closed(0.12f, 1f)) }
        }
    }
}
