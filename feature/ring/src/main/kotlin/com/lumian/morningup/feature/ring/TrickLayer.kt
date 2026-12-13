package com.lumian.morningup.feature.ring

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.systemBarsPadding
import com.lumian.morningup.core.designsystem.component.MorningPillButtonSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.ButtonTrick
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/** 누르는 영역은 이 크기 이상이에요(버튼은 결정 155 고침으로 112dp 고정이라 지금은 늘 넘어요). */
private val TrickTouchMin = 48.dp

/** 한 프레임에 셀 시간 상한(초). 화면이 잠깐 멈췄다 돌아와도 버튼이 벽을 뚫고 튀지 않게 해요. */
private const val MAX_FRAME_SECONDS = 0.1f

private const val MILLIS_PER_SECOND = 1_000L
private const val NANOS_PER_SECOND = 1_000_000_000f

/** 버튼 속이기 한 번 동안 일어난 일. 울림 화면은 기록을 남기고, 미리 해보기는 아무것도 하지 않아요. */
interface TrickListener {
    /** 화면을 처음 만졌어요. */
    fun onStart() {}

    /** 버튼을 눌렀어요. [seconds]는 처음 만진 때부터 누를 때까지예요. */
    fun onEnd(seconds: Int) {}

    companion object {
        val None = object : TrickListener {}
    }
}

/**
 * 튕기는 버튼의 가운데(px)와 속도(px/초). [angle]은 굴러간 각도(라디안, 시계 방향 +), [spin]은 도는 방향(+1 시계, -1 반대).
 * 굴리기를 쓰지 않는 곳은 두 값을 그대로 둬요.
 */
data class Bounce(val center: Offset, val velocity: Offset, val angle: Float = 0f, val spin: Float = 1f)

/**
 * 공처럼 튕기기(결정 155). 버튼은 같은 빠르기로 곧게 가다가 벽에 닿으면 반사해요.
 * 반사할 때 방향을 ±[JITTER_DEGREES]도 무작위로 틀고, 수평이나 수직에서 [AXIS_GAP_DEGREES]도 안쪽이면 그만큼 밀어
 * 벽을 따라 미끄러지지 않게 해요. 모든 값은 통(울림 화면 안쪽) 기준 px예요.
 */
object TrickBounce {
    const val JITTER_DEGREES = 15.0
    const val AXIS_GAP_DEGREES = 15.0
    private const val RIGHT_ANGLE = 90.0
    private const val FULL_TURN = 360.0

    /** 처음 방향: 무작위인데 수평이나 수직에서 15도 안쪽이면 고쳐요. */
    fun start(center: Offset, speed: Float, random: Random): Bounce {
        val degrees = random.nextDouble() * FULL_TURN
        val radians = Math.toRadians(degrees)
        val raw = Offset((cos(radians) * speed).toFloat(), (sin(radians) * speed).toFloat())
        return Bounce(center, aim(raw, speed, 0.0))
    }

    /** [seconds]만큼 움직여요. 벽([half]만큼 안쪽)에 닿으면 반사하고 방향을 조금 틀어요. */
    fun step(state: Bounce, seconds: Float, area: Size, half: Float, random: Random): Bounce =
        step(state, seconds, area, Size(half, half), random)

    /** 가로세로 반 크기가 다른 버튼(알약)용이에요. */
    fun step(state: Bounce, seconds: Float, area: Size, half: Size, random: Random): Bounce =
        move(state, seconds, area, half, random).first

    /**
     * 굴리기(TSK-507, 결정 275). 알약이 굴러가듯 간 거리 / 반지름(알약 높이의 반) 라디안만큼 가운데를 축으로 돌아요.
     * 벽에 튕기면 도는 방향도 반대로 바뀌어요. 벽 판정은 돌아간 알약의 실제 가로세로 반([rolledHalf])으로 해서
     * 세로로 서도 화면 밖으로 삐져나가지 않아요. [size]는 누르는 영역(알약) 크기예요.
     */
    fun roll(state: Bounce, seconds: Float, area: Size, size: Size, random: Random): Bounce {
        val radius = size.height / 2
        val distance = hypot(state.velocity.x, state.velocity.y) * seconds
        val angle = if (radius > 0f) wrap(state.angle + state.spin * distance / radius) else state.angle
        val (next, bounced) = move(state, seconds, area, rolledHalf(size, angle), random)
        return next.copy(angle = angle, spin = if (bounced) -state.spin else state.spin)
    }

    /** 처음 도는 방향: 오른쪽으로 가면 시계 방향, 왼쪽이면 반대(바닥을 구르는 바퀴처럼). */
    fun startSpin(velocity: Offset): Float = if (velocity.x < 0f) -1f else 1f

    /**
     * [size](가로가 긴 알약)를 [radians]만큼 돌렸을 때 감싸는 가로세로 반. 알약은 길이 (가로-세로)인 선분을 반지름 세로/2로
     * 감싼 모양이라, 반폭 = 선분 반 × |cos| + 반지름, 반높이 = 선분 반 × |sin| + 반지름이에요(208×60이 서면 반높이 104).
     */
    fun rolledHalf(size: Size, radians: Float): Size {
        val radius = minOf(size.width, size.height) / 2
        val reach = abs(size.width - size.height) / 2
        val c = abs(cos(radians))
        val s = abs(sin(radians))
        return if (size.width >= size.height) {
            Size(reach * c + radius, reach * s + radius)
        } else {
            Size(reach * s + radius, reach * c + radius)
        }
    }

    /** 돌아간 알약 안쪽인지. [local]은 돌리기 전 알약 기준 좌표(왼쪽 위 0,0)예요. */
    fun insidePill(local: Offset, size: Size): Boolean {
        val radius = minOf(size.width, size.height) / 2
        val reach = abs(size.width - size.height) / 2
        val dx = local.x - size.width / 2
        val dy = local.y - size.height / 2
        // 가운데 선분에서 가장 가까운 점까지 거리가 반지름 안이면 알약 안이에요.
        val (along, across) = if (size.width >= size.height) dx to dy else dy to dx
        val nearest = along.coerceIn(-reach, reach)
        return hypot(along - nearest, across) <= radius
    }

    private fun wrap(radians: Float): Float {
        val full = (2 * Math.PI).toFloat()
        val r = radians % full
        return if (r < 0f) r + full else r
    }

    private fun move(state: Bounce, seconds: Float, area: Size, half: Size, random: Random): Pair<Bounce, Boolean> {
        var x = state.center.x + state.velocity.x * seconds
        var y = state.center.y + state.velocity.y * seconds
        var vx = state.velocity.x
        var vy = state.velocity.y
        var bounced = false
        val (minX, maxX) = range(half.width, area.width)
        val (minY, maxY) = range(half.height, area.height)
        if (x < minX) {
            x = minX + (minX - x)
            vx = abs(vx)
            bounced = true
        } else if (x > maxX) {
            x = maxX - (x - maxX)
            vx = -abs(vx)
            bounced = true
        }
        if (y < minY) {
            y = minY + (minY - y)
            vy = abs(vy)
            bounced = true
        } else if (y > maxY) {
            y = maxY - (y - maxY)
            vy = -abs(vy)
            bounced = true
        }
        val center = Offset(x.coerceIn(minX, maxX), y.coerceIn(minY, maxY))
        val velocity = Offset(vx, vy)
        if (!bounced) return state.copy(center = center, velocity = velocity) to false
        val speed = hypot(vx, vy)
        val turn = (random.nextDouble() * 2 - 1) * JITTER_DEGREES
        return state.copy(center = center, velocity = aim(velocity, speed, turn)) to true
    }

    /** [velocity]가 가는 사분면은 그대로 두고, 각도를 [turn]만큼 튼 뒤 축에서 15도 이상 떨어지게 해요. */
    private fun aim(velocity: Offset, speed: Float, turn: Double): Offset {
        val sx = if (velocity.x < 0) -1f else 1f
        val sy = if (velocity.y < 0) -1f else 1f
        val degrees = (Math.toDegrees(atan2(abs(velocity.y), abs(velocity.x)).toDouble()) + turn)
            .coerceIn(AXIS_GAP_DEGREES, RIGHT_ANGLE - AXIS_GAP_DEGREES)
        val radians = Math.toRadians(degrees)
        return Offset(sx * (cos(radians) * speed).toFloat(), sy * (sin(radians) * speed).toFloat())
    }

    private fun range(half: Float, length: Float): Pair<Float, Float> =
        if (length - half < half) length / 2 to length / 2 else half to length - half

    /** 통 안 무작위 자리(누르는 영역이 밖으로 나가지 않게). */
    fun randomCenter(area: Size, half: Float, random: Random): Offset = randomCenter(area, Size(half, half), random)

    /** 가로세로 반 크기가 다른 버튼(알약)용이에요. */
    fun randomCenter(area: Size, half: Size, random: Random): Offset {
        val (minX, maxX) = range(half.width, area.width)
        val (minY, maxY) = range(half.height, area.height)
        return Offset(minX + random.nextFloat() * (maxX - minX), minY + random.nextFloat() * (maxY - minY))
    }
}

/**
 * 울림 화면이 한 번 뜰 동안의 버튼 속이기(결정 146, 155). 화면이 새로 뜨면 새로 만들어 처음부터 다시 걸려요.
 * - [firstTouchAt]: 화면을 처음 만진 때. 누르기까지 걸린 시간을 재요.
 * - 버튼은 울리는 내내 튕겨요(결정 190, 옛 20초 제한을 없앰). 누를 때까지 멈추지 않아요.
 */
@Stable
class TrickRun(val trick: ButtonTrick, internal val random: Random = Random.Default) {
    internal var firstTouchAt by mutableStateOf<Long?>(null)
    private var ended = false

    /** 버튼 가운데(통 기준 px), 보이는 크기(px). 크기는 처음 자리 잡을 때 한 번 정해요. */
    internal val center = Animatable(Offset.Zero, Offset.VectorConverter)
    internal var size by mutableStateOf(Size.Zero)
    internal var velocity = Offset.Zero
    internal var placed = false

    /** 굴러간 각도(라디안, 시계 방향 +)와 도는 방향(TSK-507). 각도는 그릴 때만 읽어요. */
    internal var angle by mutableFloatStateOf(0f)
    internal var spin = 1f

    /** 통(울림 화면에서 상태 표시줄과 내비게이션 바 안쪽, 화면 기준 px). */
    internal var area by mutableStateOf<Rect?>(null)

    /** 버튼에 손가락이 닿았어요. 움직이는 중이어도 인정해요. */
    internal fun tap(listener: TrickListener, onReal: (Offset) -> Unit) {
        val box = area ?: return
        if (!placed) return
        finish(listener)
        onReal(center.value + box.topLeft)
    }

    internal fun touched(listener: TrickListener) {
        if (firstTouchAt != null) return
        firstTouchAt = SystemClock.elapsedRealtime()
        listener.onStart()
    }

    /** 버튼을 눌렀어요. 한 번만 알려요. */
    fun finish(listener: TrickListener) {
        if (ended) return
        ended = true
        val seconds = firstTouchAt?.let { ((SystemClock.elapsedRealtime() - it) / MILLIS_PER_SECOND).toInt() } ?: 0
        listener.onEnd(seconds)
    }
}

/**
 * 화면 어디든 처음 닿은 때를 알려요(속이기 시작 기록). 울림 화면 내용을 감싼 부모에 달아요.
 * 부모에서 앞 단계(Initial)로 보기만 하고 소비하지 않아서, 아래 미루기 버튼과 움직이는 버튼이 그대로 눌려요(ISS-066).
 */
fun Modifier.trickTouchWatch(run: TrickRun, listener: () -> TrickListener): Modifier = pointerInput(run) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        run.touched(listener())
    }
}

/**
 * 버튼 속이기 층. 울림 화면 위에 꽉 차게 놓고 버튼 하나를 그려요(하늘, 날짜, 시각 위로도 지나가요).
 * 층 자체는 터치를 받지 않고 버튼 자리만 받아요. 그래서 버튼이 없는 곳의 미루기 버튼이 눌려요(ISS-066).
 * 원래 버튼 자리는 비워 두고, 버튼은 울리는 내내 튕겨요(결정 190).
 * 움직임은 프레임마다(애니메이션 시계) 계산해요. 빠르기는 1초에 통 너비의 [ButtonTrick.speed] 배예요.
 */
@Composable
fun TrickLayer(
    run: TrickRun,
    label: String,
    listener: TrickListener,
    lock: TrickLock? = null,
    onReal: (center: Offset) -> Unit,
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val currentListener by rememberUpdatedState(listener)
    val currentOnReal by rememberUpdatedState(onReal)
    val pill = with(density) { Size(MorningPillButtonSize.width.toPx(), MorningPillButtonSize.height.toPx()) }
    val touchMin = with(density) { TrickTouchMin.toPx() }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .onGloballyPositioned { run.area = it.boundsInRoot() },
        ) {
            val shake = rememberLockShake()
            val currentLock by rememberUpdatedState(lock)
            TrickFace(run, label, touchMin, lock, shake) {
                // 지연 해제와 같이 켜면 잠긴 버튼도 날아다니고, 잠긴 동안 누르면 떨기만 해요(FB-07 1-1 표).
                if (currentLock != null) {
                    shake.play()
                } else {
                    run.tap(currentListener) { center ->
                        view.perform(MorningHaptic.Confirm)
                        currentOnReal(center)
                    }
                }
            }
        }
    }

    // 결정 190: 울리는 내내 튕겨요. 누르거나 울림 화면이 닫힐 때까지 멈추지 않아요.
    val area = run.area
    LaunchedEffect(run, area?.size) {
        if (area == null) return@LaunchedEffect
        run.bounce(area.size, pill, touchMin)
    }
}

/** 처음이면 자리와 방향을 정하고, 그 뒤로는 프레임마다 움직여요. 크기는 D0 알약(208×60) 그대로예요(FB-17-2 A안). */
private suspend fun TrickRun.bounce(area: Size, visible: Size, touchMin: Float) {
    val speed = trick.speed.widthsPerSecond * area.width
    if (!placed) {
        size = visible
        val first = TrickBounce.randomCenter(area, touchHalf(visible, touchMin), random)
        val start = TrickBounce.start(first, speed, random)
        center.snapTo(start.center)
        velocity = start.velocity
        spin = TrickBounce.startSpin(start.velocity)
        placed = true
    }
    val touch = touchSize(size, touchMin)
    var last = withFrameNanos { it }
    while (currentCoroutineContext().isActive) {
        val now = withFrameNanos { it }
        val seconds = ((now - last) / NANOS_PER_SECOND).coerceIn(0f, MAX_FRAME_SECONDS)
        last = now
        val next = TrickBounce.roll(Bounce(center.value, velocity, angle, spin), seconds, area, touch, random)
        velocity = next.velocity
        angle = next.angle
        spin = next.spin
        center.snapTo(next.center)
    }
}

/** 누르는 영역(보이는 크기와 [touchMin] 중 큰 쪽)의 가로세로 반. */
private fun touchHalf(visible: Size, touchMin: Float) =
    Size(max(visible.width, touchMin) / 2, max(visible.height, touchMin) / 2)

/** 누르는 영역 크기. */
private fun touchSize(visible: Size, touchMin: Float) =
    Size(max(visible.width, touchMin), max(visible.height, touchMin))

/**
 * 버튼 하나. 12-06 FB-17-2 A안(피그마 `1883:39788`): D0 '미션 시작'과 같은 알약 208×60, 모서리 `radius/full`,
 * 같은 색과 글이에요. 누르는 영역은 보이는 크기와 [touchMin] 중 큰 쪽이에요. 누르는 순간(손가락이 닿을 때) 인정해요.
 * TSK-507: 가운데를 축으로 굴러가듯 돌아요(글자도 같이). 누르기는 돌아간 알약 모양 안쪽일 때만 인정해요.
 */
@Composable
private fun TrickFace(
    run: TrickRun,
    label: String,
    touchMin: Float,
    lock: TrickLock?,
    shake: LockShake,
    onTap: () -> Unit,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val currentOnTap by rememberUpdatedState(onTap)
    Box(
        modifier = Modifier
            .offset {
                val half = touchHalf(run.size, touchMin)
                val c = run.center.value
                IntOffset((c.x - half.width).roundToInt() + shake.offsetPx(), (c.y - half.height).roundToInt())
            }
            .layout { measurable, _ ->
                val half = touchHalf(run.size, touchMin)
                val w = (half.width * 2).roundToInt()
                val h = (half.height * 2).roundToInt()
                val placeable = measurable.measure(Constraints.fixed(w, h))
                layout(w, h) { placeable.place(0, 0) }
            }
            // 돌리기 층 뒤에서 받는 터치는 돌리기 전 좌표로 와요. 그래서 알약 모양 안인지 바로 볼 수 있어요.
            .graphicsLayer { rotationZ = Math.toDegrees(run.angle.toDouble()).toFloat() }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val box = Size(size.width.toFloat(), size.height.toFloat())
                    if (TrickBounce.insidePill(down.position, box)) currentOnTap()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .requiredSize(MorningPillButtonSize)
                .clip(CircleShape)
                .background(if (lock != null) colors.controlTrackOff else colors.primaryDefault),
            contentAlignment = Alignment.Center,
        ) {
            if (lock == null) {
                Text(
                    text = label,
                    style = typography.titleMedium,
                    color = colors.primaryOn,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = MorningDimens.space16),
                )
            } else {
                // 잠긴 알약: 바탕 track-off 위에 아래에서 차오르는 대신 D0 알약처럼 왼쪽부터 차오르는 칠과 남은 초.
                val wait = releaseWaitLabel(lock.hasMissions, lock.lock.leftSeconds(lock.now))
                val progress = lock.lock.progress(lock.now)
                Box(
                    Modifier
                        .matchParentSize()
                        .drawBehind {
                            drawRect(colors.primaryDefault, size = size.copy(width = size.width * progress))
                        },
                )
                Text(
                    text = wait,
                    style = typography.titleMedium,
                    color = if (progress > HALF) colors.primaryOn else colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = MorningDimens.space16),
                )
            }
        }
    }
}

/** 캐치미와 지연 해제를 같이 켰을 때 날아다니는 버튼에 걸 잠금(FB-07). */
@Stable
class TrickLock(val lock: ReleaseLock, val now: Long, val hasMissions: Boolean)

private const val HALF = 0.5f
