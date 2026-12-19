package com.lumian.morningup.core.model

import com.google.common.truth.Truth.assertThat
import java.time.LocalTime
import org.junit.Test

class DayPartTest {
    @Test
    fun boundaries() {
        assertThat(DayPart.of(LocalTime.of(3, 59))).isEqualTo(DayPart.Night)
        assertThat(DayPart.of(LocalTime.of(4, 0))).isEqualTo(DayPart.Morning)
        assertThat(DayPart.of(LocalTime.of(6, 30))).isEqualTo(DayPart.Morning)
        assertThat(DayPart.of(LocalTime.of(17, 59))).isEqualTo(DayPart.Morning)
        assertThat(DayPart.of(LocalTime.of(18, 0))).isEqualTo(DayPart.Night)
        assertThat(DayPart.of(LocalTime.MIDNIGHT)).isEqualTo(DayPart.Night)
    }

    /** 울림 화면과 버튼 속이기 미리보기는 밤에도 아침(라이트)이에요(TSK-463, 결정 279). */
    @Test
    fun ringStaysMorning() {
        DayPart.entries.forEach { assertThat(DayPart.forRing(it)).isEqualTo(DayPart.Morning) }
    }
}
