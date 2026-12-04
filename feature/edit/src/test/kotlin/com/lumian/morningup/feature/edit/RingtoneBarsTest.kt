package com.lumian.morningup.feature.edit

import com.google.common.collect.Range
import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.model.Ringtones
import org.junit.Test

class RingtoneBarsTest {
    @Test
    fun everyRingtone_hasFortyOneBarsBetweenFloorAndOne() {
        Ringtones.all.forEach { tone ->
            val bars = RingtoneBars.of(tone.id)
            assertThat(bars).isNotNull()
            assertThat(bars!!.size).isEqualTo(RingtoneBars.COUNT)
            bars.forEach { assertThat(it).isIn(Range.closed(0.12f, 1f)) }
        }
    }

    @Test
    fun oldRingtones_haveNoBars() {
        assertThat(RingtoneBars.of("douceur")).isNull()
    }
}
