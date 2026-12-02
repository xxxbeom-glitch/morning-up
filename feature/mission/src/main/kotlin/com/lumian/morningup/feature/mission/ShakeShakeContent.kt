package com.lumian.morningup.feature.mission

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Vibrate
import com.lumian.morningup.core.designsystem.component.RollDirection
import com.lumian.morningup.core.designsystem.component.RollingText
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.theme.MissionColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.mission.ShakeCounter
import com.lumian.morningup.feature.mission.play.MissionPlay
import kotlinx.coroutines.launch

/** 피그마 M4 `355:10569` shake count: Lucide vibrate 48, 남은 횟수 `Mission/Count` ExtraBold 120, 안내 `Mission/Hint` 16/18, 사이 8(ISS-104, 105). */
private val VibrateIconSize = 48.dp

/** 피그마 `icon/vibrate` 48 인스턴스는 선이 3이에요. Lucide 기본(24 칸에 선 2)을 48로 키우면 4가 되어서 24 칸 기준 1.5로 맞춰요(ISS-112). */
private const val VIBRATE_STROKE_IN_VIEWPORT = 1.5f
private val VibrateIcon: ImageVector by lazy { Lucide.Vibrate.withStroke(VIBRATE_STROKE_IN_VIEWPORT) }
private val CountGap = 8.dp
private const val COUNT_POP_SCALE = 1.12f
private val CountJiggle = 6.dp
private const val NANOS_PER_MILLI = 1_000_000L

/** 피그마 M4 안내 `1583:38343`~`38392`: 240 장면 안 Lucide smartphone 160(선 8), 오른쪽 흔들림 선, 아래 40 띄워 안내 `Mission/Label`(`1583:38368`). */
private val SceneSize = 240.dp
private val PhoneSize = 160.dp
private val PhoneStroke = 8.dp
private val MotionLinesSize = 56.dp
private val MotionLinesOffsetX = 108.dp
private val MotionLineStroke = 5.dp
private val IntroGap = 40.dp

/** 안내 장면 3장(-20°, 0°, +20°)을 차례로 오가는 한 바퀴 시간. */
private const val TILT_DEGREES = 20f
private const val TILT_STEP_MILLIS = 350

/** Lucide smartphone 원본 좌표(24 칸): 몸통 x 5, y 2, 14×20, 모서리 2, 점 (12, 18). */
private const val LUCIDE_GRID = 24f
private const val PHONE_X = 5f
private const val PHONE_Y = 2f
private const val PHONE_W = 14f
private const val PHONE_H = 20f
private const val PHONE_R = 2f
private const val PHONE_DOT_X = 12f
private const val PHONE_DOT_Y = 18f

/** 흔들림 선 두 개(안쪽, 바깥) 반지름 비율과 벌어진 각도. */
private const val INNER_LINE = 0.28f
private const val OUTER_LINE = 0.5f
private const val LINE_SWEEP = 70f

/** 남은 횟수 이름표(테스트용). */
const val SHAKE_COUNT_TAG = "shakeCount"

/** 처음 안내 장면 이름표(테스트용). */
const val SHAKE_INTRO_TAG = "shakeIntro"

/**
 * M4 Shake Shake 내용(TSK-393). 아직 한 번도 안 흔들었으면 처음 안내 장면(폰이 -20°, 0°, +20°로 기울며 '폰을 흔들어 주세요'),
 * 흔들기 시작하면 가운데 큰 남은 횟수(위 vibrate 아이콘, 아래 '폰을 세게 흔들어요')예요. 원형 Mission Ring은 없어요.
 * 흔들 때마다 숫자가 아래로 굴러 하나 줄고, 순간 커졌다 돌아오며 좌우로 같이 흔들려요(틱 진동).
 */
@Composable
internal fun ColumnScope.ShakeShakeContent(play: MissionPlay.Shake) {
    if (!play.started) {
        ShakeIntro()
        return
    }
    val view = LocalView.current
    val density = LocalDensity.current
    val reduceMotion = MorningTheme.reduceMotion
    val pop = remember { Animatable(1f) }
    val jiggle = remember { Animatable(0f) }
    LaunchedEffect(play.feedback?.id) {
        if (play.feedback == null) return@LaunchedEffect
        view.perform(MorningHaptic.Tick)
        if (reduceMotion) return@LaunchedEffect
        launch {
            pop.snapTo(COUNT_POP_SCALE)
            pop.animateTo(1f, MorningMotion.spatial(MorningMotion.SpatialFast, reduceMotion = false))
        }
        jiggle.shakeSideways(with(density) { CountJiggle.toPx() })
    }
    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = VibrateIcon,
                contentDescription = null,
                tint = MissionColors.Text,
                modifier = Modifier.size(VibrateIconSize),
            )
            Spacer(Modifier.height(CountGap))
            RollingText(
                text = play.game.remaining.toString(),
                style = MorningTheme.typography.missionCount,
                color = MissionColors.Text,
                direction = RollDirection.ByValue,
                modifier = Modifier
                    .testTag(SHAKE_COUNT_TAG)
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                        translationX = jiggle.value
                    },
            )
            Spacer(Modifier.height(CountGap))
            Text(
                text = stringResource(R.string.mission_shake_guide),
                style = MorningTheme.typography.missionHint,
                color = MissionColors.TextGuide,
            )
        }
    }
}

/** 처음 안내 장면. 움직임 줄이기면 똑바로 선 폰 한 장만 보여요. */
@Composable
private fun ColumnScope.ShakeIntro() {
    val reduceMotion = MorningTheme.reduceMotion
    // 흔들림 시계는 움직임 줄이기가 아닐 때만 돌아요(ISS-113).
    val angle = if (reduceMotion) 0f else shakeIntroAngle()
    Box(
        modifier = Modifier.weight(1f).fillMaxWidth().testTag(SHAKE_INTRO_TAG),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(SceneSize), contentAlignment = Alignment.Center) {
                Canvas(
                    Modifier
                        .size(PhoneSize)
                        .graphicsLayer { rotationZ = angle },
                ) { drawLucidePhone(MissionColors.Text, PhoneStroke.toPx()) }
                Canvas(
                    Modifier
                        .offset(x = MotionLinesOffsetX)
                        .size(MotionLinesSize),
                ) { drawMotionLines(MissionColors.Text, MotionLineStroke.toPx()) }
            }
            Spacer(Modifier.height(IntroGap))
            Text(
                text = stringResource(R.string.mission_shake_intro),
                style = MorningTheme.typography.missionLabel,
                color = MissionColors.Text,
            )
        }
    }
}

/**
 * Lucide smartphone 아이콘을 같은 좌표로 그려요. 라이브러리 아이콘은 선 굵기가 2칸으로 고정이라 160에서 선 8(피그마)을
 * 맞추려고 같은 모양을 굵기만 바꿔 그려요.
 */
private fun DrawScope.drawLucidePhone(color: Color, stroke: Float) {
    val unit = size.minDimension / LUCIDE_GRID
    val style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
        color = color,
        topLeft = Offset(PHONE_X * unit, PHONE_Y * unit),
        size = Size(PHONE_W * unit, PHONE_H * unit),
        cornerRadius = CornerRadius(PHONE_R * unit),
        style = style,
    )
    drawCircle(color = color, radius = stroke / 2f, center = Offset(PHONE_DOT_X * unit, PHONE_DOT_Y * unit))
}

/** 폰 오른쪽 흔들림 선 두 줄(피그마 `motion lines`). */
private fun DrawScope.drawMotionLines(color: Color, stroke: Float) {
    val style = Stroke(width = stroke, cap = StrokeCap.Round)
    listOf(INNER_LINE, OUTER_LINE).forEach { ratio ->
        val radius = size.minDimension * ratio
        val center = Offset(0f, size.height / 2f)
        drawArc(
            color = color,
            startAngle = -LINE_SWEEP / 2f,
            sweepAngle = LINE_SWEEP,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = style,
        )
    }
}

/**
 * 가속도 센서를 듣다가 한 번 흔들었다고 보면 [onShake]를 불러요(세기 기준과 0.25초 묶기는 [ShakeCounter]).
 * 화면에 있는 동안만 들어요.
 */
@Composable
internal fun ShakeSensor(onShake: () -> Unit) {
    val context = LocalContext.current
    val currentOnShake by rememberUpdatedState(onShake)
    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val counter = ShakeCounter()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
                if (counter.onSample(x, y, z, event.timestamp / NANOS_PER_MILLI)) currentOnShake()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (manager != null && sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { manager?.unregisterListener(listener) }
    }
}

/** 안내 장면 폰이 좌우로 기우는 각도. */
@Composable
private fun shakeIntroAngle(): Float {
    val tilt = rememberInfiniteTransition(label = "shakeIntro")
    val angle by tilt.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = TILT_STEP_MILLIS * 4
                0f at 0
                -TILT_DEGREES at TILT_STEP_MILLIS
                0f at TILT_STEP_MILLIS * 2
                TILT_DEGREES at TILT_STEP_MILLIS * 3
            },
        ),
        label = "tilt",
    )
    return angle
}

/** 모양은 그대로 두고 선 굵기만 [width](아이콘 칸 단위)로 바꾼 아이콘. */
private fun ImageVector.withStroke(width: Float): ImageVector {
    val builder = ImageVector.Builder(
        name = "${name}Stroke$width",
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight,
    )
    fun addAll(group: VectorGroup) {
        group.forEach { node ->
            when (node) {
                is VectorPath -> builder.addPath(
                    pathData = node.pathData,
                    pathFillType = node.pathFillType,
                    fill = node.fill,
                    stroke = node.stroke,
                    strokeLineWidth = width,
                    strokeLineCap = node.strokeLineCap,
                    strokeLineJoin = node.strokeLineJoin,
                )
                is VectorGroup -> addAll(node)
            }
        }
    }
    addAll(root)
    return builder.build()
}
