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

    @Test
    fun `W2, W3 알림음과 미리듣기는 설정이 켜져 있고 이어폰이 있을 때만 이어폰으로`() {
        assertThat(RingRoute.earphoneOnly(enabled = true, hasEarphone = true)).isEqualTo(RingRoute.Earphone(null))
        assertThat(RingRoute.earphoneOnly(enabled = true, hasEarphone = false)).isEqualTo(RingRoute.System)
        assertThat(RingRoute.earphoneOnly(enabled = false, hasEarphone = true)).isEqualTo(RingRoute.System)
        assertThat(RingRoute.earphoneOnly(enabled = false, hasEarphone = false)).isEqualTo(RingRoute.System)
    }

    @Test
    fun `다 울리면 이어폰 미디어 볼륨을 원래 값으로`() {
        val book = MediaVolumeBook()
        assertThat(book.hold("wired", current = 0, target = 10)).isEqualTo(10)
        assertThat(book.release(stillConnected = true, current = 10)).isEqualTo(0)
        assertThat(book.pending).isNull()
    }

    @Test
    fun `울리는 동안 사용자가 볼륨을 바꿨으면 그대로 둬요`() {
        val book = MediaVolumeBook()
        book.hold("wired", current = 3, target = 10)
        assertThat(book.release(stillConnected = true, current = 6)).isNull()
    }

    @Test
    fun `볼륨이 이미 같으면 바꾸지도 돌려놓지도 않아요`() {
        val book = MediaVolumeBook()
        assertThat(book.hold("wired", current = 10, target = 10)).isNull()
        assertThat(book.release(stillConnected = true, current = 10)).isNull()
    }

    @Test
    fun `알람과 알림음이 같이 잡으면 모두 놓을 때 돌려놔요`() {
        val book = MediaVolumeBook()
        book.hold("bt", current = 2, target = 9)
        assertThat(book.hold("bt", current = 9, target = 9)).isNull()
        assertThat(book.release(stillConnected = true, current = 9)).isNull()
        assertThat(book.release(stillConnected = true, current = 9)).isEqualTo(2)
        assertThat(book.release(stillConnected = true, current = 2)).isNull()
    }

    @Test
    fun `도중에 이어폰이 끊기면 스피커 볼륨은 두고 다시 연결될 때 돌려놔요`() {
        val book = MediaVolumeBook()
        book.hold("bt", current = 2, target = 9)
        assertThat(book.release(stillConnected = false, current = 9)).isNull()
        assertThat(book.pending).isEqualTo(MediaVolumeBook.Held("bt", from = 2, to = 9))
        assertThat(book.onConnected("wired", current = 9)).isNull()
        assertThat(book.onConnected("bt", current = 9)).isEqualTo(2)
        assertThat(book.pending).isNull()
    }

    @Test
    fun `다시 연결됐을 때 사용자가 바꿔 둔 볼륨이면 그대로 둬요`() {
        val book = MediaVolumeBook(MediaVolumeBook.Held("bt", from = 2, to = 9))
        assertThat(book.onConnected("bt", current = 5)).isNull()
        assertThat(book.pending).isNull()
    }

    @Test
    fun `끊긴 이어폰으로 다시 울리면 처음 값을 원래 값으로 써요`() {
        val book = MediaVolumeBook(MediaVolumeBook.Held("bt", from = 2, to = 9))
        assertThat(book.hold("bt", current = 9, target = 9)).isNull()
        assertThat(book.pending).isNull()
        assertThat(book.release(stillConnected = true, current = 9)).isEqualTo(2)
    }

    @Test
    fun `끊긴 이어폰 볼륨이 다시 울릴 비율과 같으면 그 값으로 맞추고 끝`() {
        val book = MediaVolumeBook(MediaVolumeBook.Held("bt", from = 4, to = 9))
        assertThat(book.hold("bt", current = 9, target = 4)).isEqualTo(4)
        assertThat(book.release(stillConnected = true, current = 4)).isNull()
    }

    @Test
    fun `블루투스 A2DP를 LE보다 먼저, 미디어가 실제로 나가는 장치를 알면 그 안에서만`() {
        val ble = EarphonePick.TYPE_BLE_HEADSET
        val a2dp = EarphonePick.TYPE_BLUETOOTH_A2DP
        assertThat(EarphonePick.indexOf(listOf(2, ble, a2dp))).isEqualTo(2)
        assertThat(EarphonePick.useActive(listOf(ble))).isTrue()
        assertThat(EarphonePick.useActive(emptyList())).isFalse()
    }
}
