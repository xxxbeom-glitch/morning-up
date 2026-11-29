package com.lumian.morningup.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** O1 스플래시 움직임 값이 견본(TSK-358, design-system.md 11-29 절)과 같은지 봐요. */
class SplashMotionTest {
    private val eps = 0.01f

    @Test
    fun timing_endsAt1560_andMovesOnAt1800() {
        assertEquals(1_560, SplashMotion.SHAKE_START + SplashMotion.SHAKE_MILLIS)
        assertEquals(1_800, SplashMotion.NEXT_MILLIS)
    }

    @Test
    fun scene1_startsSmallAndHidden_asTiltedCross() {
        val f = SplashMotion.frameAt(0f)
        assertEquals(0f, f.needleAlpha, eps)
        assertEquals(0.7f, f.needleScale, eps)
        assertEquals(-45f, f.needleRotation, eps)
        assertEquals(SplashMotion.NEEDLE_INSET, f.needleInset, eps)
        assertEquals(0f, f.boltAlpha, eps)
    }

    @Test
    fun scene2_rotatesClockwiseTo0_by620() {
        assertEquals(-45f, SplashMotion.frameAt(320f).needleRotation, eps)
        val mid = SplashMotion.frameAt(470f).needleRotation
        assertTrue(mid > -45f && mid < 0f)
        assertEquals(0f, SplashMotion.frameAt(620f).needleRotation, eps)
    }

    @Test
    fun scene3_needlesShootOutward_overshootThenSettle() {
        assertEquals(SplashMotion.NEEDLE_INSET, SplashMotion.frameAt(700f).needleInset, eps)
        val overshoot = (700..940).minOf { SplashMotion.frameAt(it.toFloat()).needleInset }
        assertTrue("바깥으로 튕겨야 해요: $overshoot", overshoot < 0f)
        assertEquals(0f, SplashMotion.frameAt(940f).needleInset, eps)
    }

    @Test
    fun scene4_boltGrowsFrom03_andFadesInFor110() {
        assertEquals(0f, SplashMotion.frameAt(859f).boltAlpha, eps)
        assertEquals(0.3f, SplashMotion.frameAt(860f).boltScale, eps)
        assertEquals(1f, SplashMotion.frameAt(970f).boltAlpha, eps)
        val peak = (860..1180).maxOf { SplashMotion.frameAt(it.toFloat()).boltScale }
        assertTrue(peak > 1f)
        assertEquals(1f, SplashMotion.frameAt(1180f).boltScale, eps)
    }

    @Test
    fun scene5_shakeKeyframesMatchSample() {
        val k = SplashMotion.shakeAt(0.08f)
        assertEquals(-12f, k.x, eps)
        assertEquals(2f, k.y, eps)
        assertEquals(-1.2f, k.degrees, eps)
        val f = SplashMotion.frameAt(SplashMotion.SHAKE_START + 0.20f * SplashMotion.SHAKE_MILLIS)
        assertEquals(11f, f.shakeX, eps)
        assertEquals(1f, f.shakeDegrees, eps)
        val end = SplashMotion.Final
        assertEquals(0f, end.shakeX, eps)
        assertEquals(0f, end.shakeY, eps)
        assertEquals(0f, end.shakeDegrees, eps)
        assertEquals(1f, end.needleAlpha, eps)
        assertEquals(0f, end.needleInset, eps)
        assertEquals(1f, end.boltScale, eps)
    }

    @Test
    fun vibration_isOneShot320ms() {
        assertEquals(320L, SplashMotion.VIBRATION_TIMINGS.sum())
        assertEquals(SplashMotion.VIBRATION_TIMINGS.size, SplashMotion.VIBRATION_AMPLITUDES.size)
        assertTrue(SplashMotion.VIBRATION_TIMINGS.sum() < SplashMotion.SHAKE_MILLIS)
    }
}
