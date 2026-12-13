package com.lumian.morningup.feature.ring

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.google.common.truth.Truth.assertThat
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.random.Random
import org.junit.Test

/** 공처럼 튕기기(결정 155): 같은 빠르기로 곧게 가다가 벽에서 반사, ±15도 틀기, 축에서 15도 이상 떨어지기. */
class TrickBounceTest {
    private val area = Size(1080f, 2200f)
    private val half = 60f
    private val speed = 0.7f * 1080f

    /** 수평에서 잰 각도(0~90도). */
    private fun axisAngle(v: Offset): Double = Math.toDegrees(atan2(abs(v.y), abs(v.x)).toDouble())

    @Test
    fun start_keepsSpeed_andAvoidsAxes() {
        repeat(500) { seed ->
            val b = TrickBounce.start(Offset(500f, 1000f), speed, Random(seed))
            assertThat(hypot(b.velocity.x, b.velocity.y)).isWithin(0.5f).of(speed)
            assertThat(axisAngle(b.velocity)).isAtLeast(TrickBounce.AXIS_GAP_DEGREES - 1e-3)
            assertThat(axisAngle(b.velocity)).isAtMost(90 - TrickBounce.AXIS_GAP_DEGREES + 1e-3)
        }
    }

    @Test
    fun start_goesEveryWay() {
        val ways = (0 until 200).map {
            val v = TrickBounce.start(Offset.Zero, speed, Random(it)).velocity
            (v.x > 0) to (v.y > 0)
        }.toSet()
        assertThat(ways).hasSize(4)
    }

    @Test
    fun step_withoutWall_goesStraight() {
        val b = Bounce(Offset(500f, 1000f), Offset(300f, -400f))
        val next = TrickBounce.step(b, 0.1f, area, half, Random(1))
        assertThat(next.center).isEqualTo(Offset(530f, 960f))
        assertThat(next.velocity).isEqualTo(b.velocity)
    }

    @Test
    fun step_reflectsOnRightWall_andTurnsAtMost15() {
        repeat(200) { seed ->
            val b = Bounce(Offset(area.width - half - 10f, 1000f), Offset(400f, 300f))
            val next = TrickBounce.step(b, 0.1f, area, half, Random(seed))
            // 오른쪽 벽에 닿아 x가 거울처럼 돌아오고 왼쪽으로 가요. 아래로 가던 건 그대로예요.
            assertThat(next.center.x).isWithin(0.01f).of(area.width - half - 30f)
            assertThat(next.velocity.x).isLessThan(0f)
            assertThat(next.velocity.y).isGreaterThan(0f)
            assertThat(hypot(next.velocity.x, next.velocity.y)).isWithin(0.5f).of(500f)
            val before = axisAngle(b.velocity)
            assertThat(abs(axisAngle(next.velocity) - before)).isAtMost(TrickBounce.JITTER_DEGREES + 1e-3)
        }
    }

    @Test
    fun step_reflectsInCorner_onBothAxes() {
        val b = Bounce(Offset(half + 5f, half + 5f), Offset(-300f, -300f))
        val next = TrickBounce.step(b, 0.1f, area, half, Random(3))
        assertThat(next.velocity.x).isGreaterThan(0f)
        assertThat(next.velocity.y).isGreaterThan(0f)
    }

    @Test
    fun step_nearAxis_isPushedOut() {
        // 거의 수평으로 가다 벽에 닿으면 틀어도 수평에서 15도 이상 떨어져요.
        repeat(200) { seed ->
            val b = Bounce(Offset(area.width - half - 1f, 1000f), Offset(500f, 5f))
            val next = TrickBounce.step(b, 0.05f, area, half, Random(seed))
            assertThat(axisAngle(next.velocity)).isAtLeast(TrickBounce.AXIS_GAP_DEGREES - 1e-3)
        }
    }

    @Test
    fun longRun_staysInside_andKeepsSpeed() {
        val random = Random(7)
        var b = TrickBounce.start(TrickBounce.randomCenter(area, half, random), speed, random)
        repeat(20 * 60) {
            b = TrickBounce.step(b, 1f / 60, area, half, random)
            assertThat(b.center.x).isIn(com.google.common.collect.Range.closed(half, area.width - half))
            assertThat(b.center.y).isIn(com.google.common.collect.Range.closed(half, area.height - half))
            assertThat(hypot(b.velocity.x, b.velocity.y)).isWithin(0.5f).of(speed)
        }
    }

    @Test
    fun randomCenter_staysInside_evenWhenAreaIsTiny() {
        repeat(100) {
            val c = TrickBounce.randomCenter(area, half, Random(it))
            assertThat(c.x).isAtLeast(half)
            assertThat(c.x).isAtMost(area.width - half)
        }
        val tiny = TrickBounce.randomCenter(Size(80f, 80f), half, Random(1))
        assertThat(tiny).isEqualTo(Offset(40f, 40f))
    }

    @Test
    fun pill_staysInside_withWideHalf() {
        // FB-17-2 A안: 알약(가로가 긴 버튼)은 가로세로 반 크기를 따로 봐요.
        val pill = Size(312f, 90f)
        val random = Random(11)
        var b = TrickBounce.start(TrickBounce.randomCenter(area, pill, random), speed, random)
        repeat(20 * 60) {
            b = TrickBounce.step(b, 1f / 60, area, pill, random)
            assertThat(b.center.x).isIn(com.google.common.collect.Range.closed(pill.width, area.width - pill.width))
            assertThat(b.center.y).isIn(com.google.common.collect.Range.closed(pill.height, area.height - pill.height))
        }
    }

    // TSK-507 굴리기. 알약 208×60을 3배(px)로 본 크기예요.
    private val roller = Size(624f, 180f)

    @Test
    fun rolledHalf_followsPillShape() {
        val flat = TrickBounce.rolledHalf(roller, 0f)
        assertThat(flat.width).isWithin(0.01f).of(312f)
        assertThat(flat.height).isWithin(0.01f).of(90f)
        // 세로로 서면 반높이가 알약 가로의 반(208×60이면 104)이에요.
        val up = TrickBounce.rolledHalf(roller, (Math.PI / 2).toFloat())
        assertThat(up.width).isWithin(0.01f).of(90f)
        assertThat(up.height).isWithin(0.01f).of(312f)
        val tilted = TrickBounce.rolledHalf(roller, (Math.PI / 4).toFloat())
        val expected = (222f * Math.sqrt(0.5)).toFloat() + 90f
        assertThat(tilted.width).isWithin(0.01f).of(expected)
        assertThat(tilted.height).isWithin(0.01f).of(expected)
    }

    @Test
    fun roll_turnsByDistanceOverRadius() {
        // 빠르기 500px/초로 0.1초면 50px, 반지름 90이면 50/90 라디안이에요.
        val b = Bounce(Offset(540f, 1100f), Offset(300f, 400f), angle = 0f, spin = 1f)
        val next = TrickBounce.roll(b, 0.1f, area, roller, Random(1))
        assertThat(next.angle).isWithin(0.0001f).of(50f / 90f)
        assertThat(next.spin).isEqualTo(1f)
        val back = TrickBounce.roll(b.copy(spin = -1f), 0.1f, area, roller, Random(1))
        assertThat(back.angle).isWithin(0.0001f).of((2 * Math.PI).toFloat() - 50f / 90f)
    }

    @Test
    fun roll_reversesSpinOnWall() {
        val b = Bounce(Offset(area.width - 312f - 5f, 1100f), Offset(400f, 300f), angle = 0f, spin = 1f)
        val next = TrickBounce.roll(b, 0.1f, area, roller, Random(2))
        assertThat(next.velocity.x).isLessThan(0f)
        assertThat(next.spin).isEqualTo(-1f)
    }

    @Test
    fun startSpin_followsHorizontalDirection() {
        assertThat(TrickBounce.startSpin(Offset(10f, -5f))).isEqualTo(1f)
        assertThat(TrickBounce.startSpin(Offset(-10f, 5f))).isEqualTo(-1f)
    }

    @Test
    fun roll_longRun_keepsRotatedPillInside() {
        // 세로로 서도 알약 끝이 통 밖으로 나가지 않아요(옛 벽 판정은 반높이 90만 봐서 312까지 삐져나갔어요).
        val random = Random(7)
        val flat = TrickBounce.rolledHalf(roller, 0f)
        val start = TrickBounce.start(TrickBounce.randomCenter(area, flat, random), speed, random)
        var b = start.copy(spin = TrickBounce.startSpin(start.velocity))
        var maxHalfHeight = 0f
        repeat(30 * 60) {
            b = TrickBounce.roll(b, 1f / 60, area, roller, random)
            val h = TrickBounce.rolledHalf(roller, b.angle)
            maxHalfHeight = maxOf(maxHalfHeight, h.height)
            assertThat(b.center.x - h.width).isAtLeast(-0.01f)
            assertThat(b.center.x + h.width).isAtMost(area.width + 0.01f)
            assertThat(b.center.y - h.height).isAtLeast(-0.01f)
            assertThat(b.center.y + h.height).isAtMost(area.height + 0.01f)
            assertThat(hypot(b.velocity.x, b.velocity.y)).isWithin(0.5f).of(speed)
        }
        // 실제로 세로 가까이 서 봤어요.
        assertThat(maxHalfHeight).isGreaterThan(300f)
    }

    @Test
    fun insidePill_onlyCountsPillShape() {
        assertThat(TrickBounce.insidePill(Offset(312f, 90f), roller)).isTrue()
        // 네모 모서리는 알약 밖이에요.
        assertThat(TrickBounce.insidePill(Offset(5f, 5f), roller)).isFalse()
        assertThat(TrickBounce.insidePill(Offset(619f, 175f), roller)).isFalse()
        // 둥근 끝 가운데와 긴 변 가장자리는 안이에요.
        assertThat(TrickBounce.insidePill(Offset(2f, 90f), roller)).isTrue()
        assertThat(TrickBounce.insidePill(Offset(312f, 1f), roller)).isTrue()
    }
}
