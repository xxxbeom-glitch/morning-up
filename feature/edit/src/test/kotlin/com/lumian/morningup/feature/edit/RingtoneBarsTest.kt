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
            bars.forEach { assertThat(it).isIn(Range.closed(RingtoneBars.FLOOR, 1f)) }
        }
    }

    @Test
    fun everyRingtone_showsHighsAndLows() {
        // TSK-463: 곡마다 따로 눈금이라 가장 큰 막대는 0.8 이상, 높낮이 차이는 0.3 넘게 보여요(평평한 파형 막기).
        Ringtones.all.forEach { tone ->
            val bars = RingtoneBars.of(tone.id)!!
            assertThat(bars.max()).isAtLeast(0.8f)
            assertThat(bars.max() - bars.min()).isGreaterThan(0.3f)
        }
    }

    @Test
    fun oldRingtones_haveNoBars() {
        assertThat(RingtoneBars.of("douceur")).isNull()
    }
}
