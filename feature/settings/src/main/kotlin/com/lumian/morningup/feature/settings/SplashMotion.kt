package com.lumian.morningup.feature.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import kotlin.math.ceil
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * O1 스플래시 움직임(TSK-359, 결정함 D77). 견본은 `docs/exports/tsk-358-splash/index.html`,
 * 값은 `docs/design-system.md` '11-29 [디자인 61] O1 스플래시 움직임 견본' 절 그대로예요.
 * 바늘 십자 나타남 → 45도 회전 → 바깥으로 '샥'(튕김) → 번개 등장 → 화면 흔들림과 폰 진동 한 번.
 * 좌표는 피그마 단위(장면 가운데가 0,0)이고, 앱에서는 × 0.25 = dp예요.
 */
internal object SplashMotion {
    /** 움직임이 끝나는 시각(ms). */
    const val END_MILLIS = 1_560

    /** 다음 화면(O4-1)으로 넘어가는 시각(ms). 끝난 뒤 240ms 머물러요. */
    const val NEXT_MILLIS = 1_800

    // 장면별 시작과 길이(ms).
    const val APPEAR_START = 0
    const val APPEAR_MILLIS = 200
    const val ROTATE_START = 320
    const val ROTATE_MILLIS = 300
    const val OUT_START = 700
    const val OUT_MILLIS = 240
    const val BOLT_START = 860
    const val BOLT_MILLIS = 320
    const val BOLT_FADE_MILLIS = 110
    const val SHAKE_START = 1_180
    const val SHAKE_MILLIS = 380

    /** 장면 칸 한 변(피그마 단위). 180dp예요(11-29 확정 배율 0.375, ISS-108). */
    const val SCENE_UNITS = 480f

    /** 피그마 1단위 = 0.375dp(11-29 확정 규칙, ISS-108). */
    const val DP_PER_UNIT = 0.375f

    /** 바늘 SVG 왼쪽 위 모서리 자리(장면 3, 4의 바깥 끝 자리). */
    const val NEEDLE_LEFT = -220.335f
    const val NEEDLE_SIZE = 185f

    /** 장면 1, 2에서 바늘이 가운데 쪽으로 들어가 있는 거리(x, y 각각). 대각선으로 약 32dp예요. */
    const val NEEDLE_INSET = 59.4f

    /** 번개 SVG 왼쪽 위 모서리 자리와 크기. */
    const val BOLT_LEFT = -151.53f
    const val BOLT_TOP = -206.024f
    const val BOLT_WIDTH = 304f
    const val BOLT_HEIGHT = 413f

    /** 빛 번짐: 피그마 흐림 stdDeviation 32, 색 rgba(180,184,255,0.8). */
    const val GLOW_SIGMA_UNITS = 32f
    val GlowColor = Color(red = 180, green = 184, blue = 255, alpha = 204)

    /** 배경. 피그마 프레임 칠과 같아요. */
    val Background = Color(0xFF0D132C)

    private val AppearEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    private val RotateEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
    private val OutEasing = CubicBezierEasing(0.3f, 1.5f, 0.5f, 1f)
    private val BoltEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

    /** 흔들림 키프레임: (진행 비율, x dp, y dp, 도). 단계마다 linear. */
    val SHAKE_KEYFRAMES = listOf(
        ShakeKey(0f, 0f, 0f, 0f),
        ShakeKey(0.08f, -12f, 2f, -1.2f),
        ShakeKey(0.20f, 11f, -2f, 1f),
        ShakeKey(0.33f, -9f, 1f, -0.8f),
        ShakeKey(0.46f, 7f, -1f, 0.6f),
        ShakeKey(0.60f, -5f, 1f, -0.4f),
        ShakeKey(0.74f, 3f, 0f, 0.2f),
        ShakeKey(0.88f, -1.5f, 0f, 0f),
        ShakeKey(1f, 0f, 0f, 0f),
    )

    /** 폰 진동(장면 5 시작에 한 번, 반복 없음). 쉼과 울림 번갈아, 모두 320ms. */
    val VIBRATION_TIMINGS = longArrayOf(0, 70, 40, 60, 40, 110)
    val VIBRATION_AMPLITUDES = intArrayOf(0, 255, 0, 255, 0, 180)

    data class ShakeKey(val at: Float, val x: Float, val y: Float, val degrees: Float)

    /** 한 시각의 모습. */
    data class Frame(
        val needleAlpha: Float,
        val needleScale: Float,
        val needleRotation: Float,
        /** 바늘이 가운데 쪽으로 들어가 있는 거리(피그마 단위). 튕길 때는 잠깐 음수(바깥)가 돼요. */
        val needleInset: Float,
        val boltAlpha: Float,
        val boltScale: Float,
        val shakeX: Float,
        val shakeY: Float,
        val shakeDegrees: Float,
    )

    /** 다 끝난 모습(움직임 줄이기에서 바로 보여 줘요). */
    val Final: Frame get() = frameAt(END_MILLIS.toFloat())

    /** [millis] 시각의 모습. CSS 견본의 `animation-fill-mode: both`처럼 시작 전은 첫 값, 끝난 뒤는 끝 값이에요. */
    fun frameAt(millis: Float): Frame {
        val appear = AppearEasing.transform(progress(millis, APPEAR_START, APPEAR_MILLIS))
        val rotate = RotateEasing.transform(progress(millis, ROTATE_START, ROTATE_MILLIS))
        val out = OutEasing.transform(progress(millis, OUT_START, OUT_MILLIS))
        val bolt = BoltEasing.transform(progress(millis, BOLT_START, BOLT_MILLIS))
        val shake = shakeAt(progress(millis, SHAKE_START, SHAKE_MILLIS))
        return Frame(
            needleAlpha = appear.coerceIn(0f, 1f),
            needleScale = lerp(NEEDLE_SCALE_FROM, 1f, appear),
            needleRotation = lerp(ROTATE_FROM, 0f, rotate),
            needleInset = lerp(NEEDLE_INSET, 0f, out),
            boltAlpha = progress(millis, BOLT_START, BOLT_FADE_MILLIS),
            boltScale = lerp(BOLT_SCALE_FROM, 1f, bolt),
            shakeX = shake.x,
            shakeY = shake.y,
            shakeDegrees = shake.degrees,
        )
    }

    /** 흔들림 진행 비율 [p](0~1)의 값. 키프레임 사이는 linear. */
    fun shakeAt(p: Float): ShakeKey {
        val keys = SHAKE_KEYFRAMES
        val next = keys.indexOfFirst { it.at >= p }.coerceAtLeast(1)
        val a = keys[next - 1]
        val b = keys[next]
        val t = ((p - a.at) / (b.at - a.at)).coerceIn(0f, 1f)
        return ShakeKey(p, lerp(a.x, b.x, t), lerp(a.y, b.y, t), lerp(a.degrees, b.degrees, t))
    }

    private fun progress(millis: Float, start: Int, length: Int): Float =
        ((millis - start) / length).coerceIn(0f, 1f)

    private fun lerp(from: Float, to: Float, t: Float): Float = from + (to - from) * t

    private const val NEEDLE_SCALE_FROM = 0.7f
    private const val ROTATE_FROM = -45f
    private const val BOLT_SCALE_FROM = 0.3f
}

/** 장면 칸 한 변. 피그마 480 × 0.375. */
private val SceneSize: Dp = 180.dp

/**
 * 바늘 넷과 번개를 그리고 움직여요. 흔들림이 시작할 때 폰을 한 번 울려요.
 * 움직임 줄이기를 켜거나 [still]이면 다 끝난 모습만 보여 주고 울리지 않아요.
 */
@Composable
internal fun SplashMotionLogo(modifier: Modifier = Modifier, still: Boolean = false) {
    // still: 콜드 스타트 스플래시(TSK-434)는 움직임과 진동 없이 다 끝난 모습만 보여요.
    val reduceMotion = MorningTheme.reduceMotion || still
    val context = LocalContext.current
    val unitPx = with(LocalDensity.current) { SceneSize.toPx() } / SplashMotion.SCENE_UNITS
    val needle = remember(unitPx) {
        GlowArt.of(context, R.drawable.splash_needle, SplashMotion.NEEDLE_SIZE, SplashMotion.NEEDLE_SIZE, unitPx)
    }
    val bolt = remember(unitPx) {
        GlowArt.of(context, R.drawable.splash_bolt, SplashMotion.BOLT_WIDTH, SplashMotion.BOLT_HEIGHT, unitPx)
    }
    val end = SplashMotion.END_MILLIS.toFloat()
    val elapsed = remember { Animatable(if (reduceMotion) end else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) return@LaunchedEffect
        // 흔들림 시작에 맞춰 한 번만 울려요.
        val buzz = launch {
            snapshotFlow { elapsed.value >= SplashMotion.SHAKE_START }.first { it }
            vibrateSplash(context)
        }
        elapsed.animateTo(end, tween(SplashMotion.END_MILLIS, easing = LinearEasing))
        buzz.join()
    }
    Canvas(modifier) {
        val frame = if (reduceMotion) SplashMotion.Final else SplashMotion.frameAt(elapsed.value)
        drawSplash(frame, unitPx, needle, bolt)
    }
}

private fun DrawScope.drawSplash(frame: SplashMotion.Frame, u: Float, needle: GlowArt, bolt: GlowArt) {
    val dp = u / SplashMotion.DP_PER_UNIT
    translate(center.x + frame.shakeX * dp, center.y + frame.shakeY * dp) {
        rotate(frame.shakeDegrees, pivot = Offset.Zero) {
            // 바늘 넷: 십자 전체를 키우고 돌린 뒤, 바늘마다 90도씩 돌려 제 대각선으로 밀어요.
            scale(frame.needleScale, pivot = Offset.Zero) {
                rotate(frame.needleRotation, pivot = Offset.Zero) {
                    repeat(NEEDLE_COUNT) { i ->
                        rotate(QUARTER_TURN * i, pivot = Offset.Zero) {
                            val left = (SplashMotion.NEEDLE_LEFT + frame.needleInset) * u
                            needle.draw(this, left, left, frame.needleAlpha)
                        }
                    }
                }
            }
            if (frame.boltAlpha > 0f) {
                scale(frame.boltScale, pivot = Offset.Zero) {
                    bolt.draw(this, SplashMotion.BOLT_LEFT * u, SplashMotion.BOLT_TOP * u, frame.boltAlpha)
                }
            }
        }
    }
}

private const val NEEDLE_COUNT = 4
private const val QUARTER_TURN = 90f

/**
 * 피그마에서 내보낸 그림 하나(벡터 드로어블)와 그 빛 번짐. 벡터 드로어블은 흐림을 담지 못해서
 * 같은 그림의 모양(알파)을 흐려 빛 번짐 그림을 한 번 만들어 두고, 그 위에 원래 그림을 그려요.
 * 피그마 필터처럼 빛 번짐은 SVG 칸 밖으로 넘치지 않게 잘라요.
 */
private class GlowArt(
    private val art: Drawable,
    private val glow: Bitmap,
    private val glowOffsetX: Float,
    private val glowOffsetY: Float,
    private val widthPx: Int,
    private val heightPx: Int,
) {
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun draw(scope: DrawScope, left: Float, top: Float, alpha: Float) {
        val a = (alpha.coerceIn(0f, 1f) * FULL_ALPHA).toInt()
        if (a == 0) return
        scope.drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            native.save()
            native.translate(left, top)
            native.clipRect(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
            glowPaint.color = SplashMotion.GlowColor.toArgb()
            glowPaint.alpha = glowPaint.alpha * a / FULL_ALPHA
            native.drawBitmap(glow, glowOffsetX, glowOffsetY, glowPaint)
            art.alpha = a
            art.draw(native)
            native.restore()
        }
    }

    companion object {
        private const val FULL_ALPHA = 255

        /** Skia가 흐림 반경을 시그마로 바꾸는 식(sigma = 0.57735 × r + 0.5)을 거꾸로 써요. */
        private const val SKIA_BLUR_SIGMA_SCALE = 0.57735f
        private const val SKIA_BLUR_SIGMA_BIAS = 0.5f

        /** [widthUnits] × [heightUnits]는 SVG 칸 크기(피그마 단위)예요. */
        fun of(context: Context, @DrawableRes id: Int, widthUnits: Float, heightUnits: Float, unitPx: Float): GlowArt {
            val art = requireNotNull(ContextCompat.getDrawable(context, id)).mutate()
            val w = ceil(widthUnits * unitPx).toInt().coerceAtLeast(1)
            val h = ceil(heightUnits * unitPx).toInt().coerceAtLeast(1)
            art.setBounds(0, 0, w, h)
            val shape = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            art.draw(android.graphics.Canvas(shape))
            val sigma = SplashMotion.GLOW_SIGMA_UNITS * unitPx
            val radius = ((sigma - SKIA_BLUR_SIGMA_BIAS) / SKIA_BLUR_SIGMA_SCALE).coerceAtLeast(1f)
            val blur = Paint().apply { maskFilter = BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL) }
            val offset = IntArray(2)
            val glow = shape.extractAlpha(blur, offset)
            shape.recycle()
            return GlowArt(art, glow, offset[0].toFloat(), offset[1].toFloat(), w, h)
        }
    }
}

/** 장면 5 진동을 한 번 울려요. 세기 조절이 안 되는 폰은 같은 길이로만 울려요. */
private fun vibrateSplash(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    } ?: return
    if (!vibrator.hasVibrator()) return
    val effect = if (vibrator.hasAmplitudeControl()) {
        VibrationEffect.createWaveform(SplashMotion.VIBRATION_TIMINGS, SplashMotion.VIBRATION_AMPLITUDES, NO_REPEAT)
    } else {
        VibrationEffect.createWaveform(SplashMotion.VIBRATION_TIMINGS, NO_REPEAT)
    }
    try {
        vibrator.vibrate(effect)
    } catch (e: SecurityException) {
        Timber.w(e, "splash vibrate denied")
    }
}

private const val NO_REPEAT = -1
