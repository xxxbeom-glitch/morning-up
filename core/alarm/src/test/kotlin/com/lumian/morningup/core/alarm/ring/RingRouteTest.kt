package com.lumian.morningup.core.alarm.ring

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * ISS-232: '이어폰, 블루투스로 울리기'를 켜고 이어폰을 꽂으면 이어폰과 폰 스피커 둘 다 울렸어요.
 * 이어폰이 있으면 이어폰으로만(미디어 통로), 없으면 폰 스피커, 안전장치는 [SpeakerFallback] 그대로인지 봐요.
 */
class RingRouteTest {
    @Test
    fun `설정이 꺼져 있으면 이어폰이 있어도 지금 동작 그대로`() {
        assertThat(RingRoute.choose(enabled = false, hasEarphone = true, restsDone = 0, lastRing = false))
            .isEqualTo(RingRoute.System)
        assertThat(RingRoute.choose(enabled = false, hasEarphone = false, restsDone = 3, lastRing = true))
            .isEqualTo(RingRoute.System)
    }

    @Test
    fun `이어폰이 있으면 이어폰으로만 울려요`() {
        assertThat(RingRoute.choose(enabled = true, hasEarphone = true, restsDone = 0, lastRing = false))
            .isEqualTo(RingRoute.Earphone(null))
        assertThat(RingRoute.choose(enabled = true, hasEarphone = true, restsDone = 1, lastRing = false))
            .isEqualTo(RingRoute.Earphone(null))
    }

    @Test
    fun `이어폰이 없으면 폰 스피커`() {
        assertThat(RingRoute.choose(enabled = true, hasEarphone = false, restsDone = 0, lastRing = false))
            .isEqualTo(RingRoute.Speaker)
        assertThat(RingRoute.choose(enabled = true, hasEarphone = false, restsDone = 0, lastRing = true))
            .isEqualTo(RingRoute.Speaker)
    }

    @Test
    fun `다시 울림 두 번째부터는 이어폰이 있어도 폰 스피커`() {
        assertThat(RingRoute.choose(enabled = true, hasEarphone = true, restsDone = 2, lastRing = false))
            .isEqualTo(RingRoute.Speaker)
        assertThat(RingRoute.choose(enabled = true, hasEarphone = true, restsDone = 5, lastRing = true))
            .isEqualTo(RingRoute.Speaker)
    }

    @Test
    fun `마지막 울림은 이어폰으로 시작해 잠시 뒤 폰 스피커로`() {
        assertThat(RingRoute.choose(enabled = true, hasEarphone = true, restsDone = 0, lastRing = true))
            .isEqualTo(RingRoute.Earphone(SpeakerFallback.SPEAKER_AFTER_MILLIS))
    }

    @Test
    fun `유선 이어폰이 블루투스보다 먼저, 통화용 블루투스 길은 고르지 않아요`() {
        val speaker = 2
        val a2dp = EarphonePick.TYPE_BLUETOOTH_A2DP
        val sco = EarphonePick.TYPE_BLUETOOTH_SCO
        assertThat(EarphonePick.indexOf(listOf(speaker, a2dp, EarphonePick.TYPE_WIRED_HEADSET)))
            .isEqualTo(2)
        assertThat(EarphonePick.indexOf(listOf(speaker, sco, a2dp)))
            .isEqualTo(2)
        assertThat(EarphonePick.indexOf(listOf(speaker, EarphonePick.TYPE_BLE_HEADSET))).isEqualTo(1)
        assertThat(EarphonePick.indexOf(listOf(speaker, EarphonePick.TYPE_USB_HEADSET))).isEqualTo(1)
        assertThat(EarphonePick.indexOf(listOf(speaker, sco))).isNull()
        assertThat(EarphonePick.indexOf(listOf(speaker))).isNull()
        assertThat(EarphonePick.indexOf(emptyList())).isNull()
    }

    @Test
    fun `이어폰 볼륨은 알람 볼륨과 같은 비율, 가장 작아도 1칸`() {
        assertThat(EarphonePick.mediaVolumeFor(alarm = 7, alarmMax = 7, mediaMax = 15)).isEqualTo(15)
        assertThat(EarphonePick.mediaVolumeFor(alarm = 4, alarmMax = 8, mediaMax = 16)).isEqualTo(8)
        assertThat(EarphonePick.mediaVolumeFor(alarm = 0, alarmMax = 7, mediaMax = 15)).isEqualTo(1)
        assertThat(EarphonePick.mediaVolumeFor(alarm = 1, alarmMax = 0, mediaMax = 15)).isEqualTo(15)
        assertThat(EarphonePick.mediaVolumeFor(alarm = 3, alarmMax = 7, mediaMax = 0)).isEqualTo(0)
    }
}
