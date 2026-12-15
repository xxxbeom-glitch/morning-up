package com.lumian.morningup.core.alarm

import com.google.common.truth.Truth.assertThat
import com.lumian.morningup.core.alarm.weather.WeatherBackoff
import org.junit.Test

/** TSK-518: 날씨 받기 실패 뒤 5분, 15분, 30분으로 점점 길게 쉬고, 성공하면 처음으로 돌아가요. */
class WeatherBackoffTest {
    private val minute = 60_000L

    @Test
    fun waitAfter_growsThenStaysAt30Minutes() {
        assertThat(WeatherBackoff.waitAfter(0)).isEqualTo(0L)
        assertThat(WeatherBackoff.waitAfter(1)).isEqualTo(5 * minute)
        assertThat(WeatherBackoff.waitAfter(2)).isEqualTo(15 * minute)
        assertThat(WeatherBackoff.waitAfter(3)).isEqualTo(30 * minute)
        assertThat(WeatherBackoff.waitAfter(10)).isEqualTo(30 * minute)
    }

    @Test
    fun noFailure_canTryAnytime() {
        assertThat(WeatherBackoff().canTry(0L)).isTrue()
    }

    @Test
    fun afterFailures_waitsLongerEachTime() {
        val backoff = WeatherBackoff()
        backoff.onFailure(0L)
        assertThat(backoff.canTry(5 * minute - 1)).isFalse()
        assertThat(backoff.canTry(5 * minute)).isTrue()

        backoff.onFailure(5 * minute)
        assertThat(backoff.canTry(5 * minute + 15 * minute - 1)).isFalse()
        assertThat(backoff.canTry(20 * minute)).isTrue()

        backoff.onFailure(20 * minute)
        assertThat(backoff.canTry(20 * minute + 30 * minute - 1)).isFalse()
        assertThat(backoff.canTry(50 * minute)).isTrue()
    }

    @Test
    fun success_resets() {
        val backoff = WeatherBackoff()
        backoff.onFailure(0L)
        backoff.onFailure(1L)
        backoff.onSuccess()
        assertThat(backoff.canTry(2L)).isTrue()
        backoff.onFailure(2L)
        // 처음부터 다시 5분.
        assertThat(backoff.canTry(2L + 5 * minute)).isTrue()
    }
}
