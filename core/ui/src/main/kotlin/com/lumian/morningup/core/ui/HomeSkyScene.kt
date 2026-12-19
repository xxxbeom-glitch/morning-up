package com.lumian.morningup.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningColors
import com.lumian.morningup.core.designsystem.theme.lightMorningColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.WeatherKind
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/*
 * 홈 하늘 장면(피그마 `디자인 시스템` 페이지 `Sky Scene` 구역 `400:1040`의 `Home Sky` `227:8849`,
 * `Home Weather Front` `227:8850`). 홈(H0)과 울린 뒤 W1 바탕이 같이 써요(ISS-124, ISS-125).
 * 피그마 칸 360x420 기준 숫자예요.
 */

/** H0 하늘 장면. 해와 달은 시각을 따라 바뀌어요(날씨는 9단계). */
enum class SkyScene { Dawn, Noon, Dusk, Night }

/**
 * 홈 장면. 장면은 화면 테마만 따라요(TSK-489). 라이트면 '한낮', 다크면 '밤'(달, 별)이고,
 * 테마는 앱이 시각으로 정해요(결정 279). (TSK-514: 피그마 홈 Dark 장은 모두 Home Sky `Scene=밤`). 아침, 노을 장면은 홈에서 쓰지 않아요.
 */
@Suppress("UNUSED_PARAMETER") // time: 부르는 쪽 모양을 지키려고 남겨 둬요.
fun skySceneAt(time: LocalTime, dark: Boolean): SkyScene = if (dark) SkyScene.Night else SkyScene.Noon

/** 해 대신 달을 띄울지. 다크 화면 밤 하늘에만 달이에요(결정 277, 279). */
@Suppress("UNUSED_PARAMETER")
fun showsMoon(time: LocalTime, dark: Boolean): Boolean = dark


/** 피그마 Home Sky 칸 크기. 빛 덩어리와 별 자리를 이 비율로 옮겨요. */
private const val SKY_W = 360f
private const val SKY_H = 420f

/** Sky Background: 위 0, 아래색 0.50, `background/base` 1.00. */
private const val SKY_MID_STOP = 0.5f

/** Sky Background `glow`: 320x168, x20 y210, 장면 glow 색 80%, 레이어 흐림 60(`119:1233`). */
private const val GLOW_X = 20f
private const val GLOW_Y = 210f
private const val GLOW_W = 320f
private const val GLOW_H = 168f
private const val GLOW_ALPHA = 0.8f
private val GlowBlur = 60.dp

/** Sky Orbit `fade mask`: 0~0.55 불투명, 0.90 투명. 해, 달, 별만 가려요. */
private const val FADE_SOLID = 0.55f
private const val FADE_CLEAR = 0.9f

private val SunCore = 140.dp
private val SunInner = 184.dp
private val SunHalo = 240.dp
private val SunHaloBlur = 40.dp
private val SunInnerBlur = 18.dp
private const val SUN_CORE_MID = 0.7f
private val MoonCore = 130.dp
private val MoonHalo = 240.dp
private val MoonHaloBlur = 40.dp
private const val MOON_MID = 0.75f

/** 달 본체 방사형 가운데(본체 칸 비율). 피그마 gradientTransform 이동 -0.15, -0.2. */
private const val MOON_LIGHT_X = 0.65f
private const val MOON_LIGHT_Y = 0.7f

/** 해, 달 가운데의 세로 위치(본체 아래 30%만 화면 안). Sun A x60 y-148, 240. */
private val BodyCenterY = (-28).dp

/** 떠오름 시작 자리(낮 떠오름 celestial y214). */
private val RiseFrom = 214.dp
private val FloatRange = 6.dp

/** 피그마 H0 궤도 장면 사이 smart animate 2.4초 EASE_IN_AND_OUT, 둥실 위↔아래 3.5초 EASE_IN_AND_OUT(ISS-138). */
private const val RISE_MILLIS = 2_400
private const val FLOAT_MILLIS = 3_500

/** 별 반짝임 한 바퀴. 별마다 주기(3~6초)가 이 시간을 나눠떨어지게 해서 되풀이가 끊기지 않아요. */
private const val TWINKLE_LOOP_MILLIS = 60_000
private val TwinklePeriods = intArrayOf(3, 4, 5, 6)

/** 피그마 `star field` 34개(360x280), 지름 1~4, 파란 별 3개. 자리는 열 때마다 무작위예요(결정 173). */
private const val STAR_COUNT = 34
private const val STAR_BLUE_SHARE = 3f / 34f
private const val STAR_MIN_ALPHA = 0.35f
private const val STAR_AREA = 280f / SKY_H

/** 지름 2 이상 별의 빛 번짐: 그림자 흐림 = 지름 x 2, `#D9E5FF` 70%(피그마 원색). */
private const val STAR_GLOW_MIN_DIAMETER = 2f
private const val STAR_GLOW_BLUR_PER_DIAMETER = 2f
private val StarGlow = Color(0xB3D9E5FF)
private const val BODY_X = 0.5f

/**
 * 별 하나. [alpha]는 '애니메이션 줄이기'일 때 멈춰 보이는 밝기예요.
 * 반짝일 때는 [periodSeconds]초마다 투명도 0%에서 100%로, 다시 0%로 바뀌고, [phase]만큼 어긋나서 시작해요.
 */
data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val blue: Boolean,
    val periodSeconds: Int,
    val phase: Float,
)

/**
 * 홈 위쪽 하늘(Home Sky 360x420). 하늘 그라데이션 위에 빛 덩어리, 그 위에 별과 해나 달이 있고,
 * 해, 달, 별은 아래 55%부터 90%까지 서서히 가려져요(fade mask).
 * 처음 보일 때 해나 달이 아래에서 2.4초 동안 올라오고, 그 뒤 위아래 6dp로 둥실거려요.
 * 밤(다크 모드)에는 별 자리가 열 때마다 무작위이고, 별마다 따로 천천히 나타났다 사라져요(결정 173).
 * '애니메이션 줄이기'가 켜져 있으면 제자리에 멈춘 장면이에요.
 */
@Composable
fun HomeSkyScene(
    time: LocalTime,
    height: Dp,
    modifier: Modifier = Modifier,
    weather: WeatherKind? = null,
    nightInDark: Boolean = false,
) {
    // TSK-489: 낮 하늘은 늘 라이트 색 묶음이에요. 다크 묶음은 '아침' 하늘 색(sky/2, sky/5)도 밤처럼 어두워서,
    // 다크 화면에서는 어두운 하늘 위에 해가 그려졌어요. 아래 끝만 화면 바탕으로 이어요.
    // 결정 277(TSK-514): [nightInDark]면(홈) 다크 화면에서 밤 하늘(달, 별), 비, 눈도 밤 모양이에요.
    // 밤 색(sky/night-*, sky/star, celestial/moon-*, weather/*-night-*)은 라이트, 다크 묶음 값이 같아요.
    // 울린 뒤 W1은 [nightInDark]를 넘기지 않아 그대로 낮 하늘이에요. 날씨 받기는 뺐고(결정 278) [weather]는 지금 아무도 넘기지 않아요.
    val colors = remember { lightMorningColors() }
    val reduceMotion = MorningTheme.reduceMotion
    val dark = nightInDark && MorningTheme.colors.isDark
    val scene = skySceneAt(time, dark)
    val moon = showsMoon(time, dark)
    val rise = remember { Animatable(if (reduceMotion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!reduceMotion) rise.animateTo(0f, tween(RISE_MILLIS, easing = MorningMotion.EaseInOut))
    }
    val float = floatState(reduceMotion)
    val falling = weather == WeatherKind.Rain || weather == WeatherKind.Snow
    val twinkle = twinkleState(reduceMotion || scene != SkyScene.Night || falling)
    val stars = remember { randomStars(Random.Default) }
    // 12-06 메모 20, TSK-489, 결정 277: 비, 눈 하늘도 맑은 날과 같은 규칙이에요(라이트는 낮, 다크 홈은 밤 비, 밤 눈).
    val sky = if (falling) weatherColors(weather, dark, colors) else sceneColors(scene, colors)
    val fall = fallState(reduceMotion || !falling, weather == WeatherKind.Snow)
    val particles = remember(weather) { particles(weather) }
    val soft = rememberSoftOvals()
    val base = MorningTheme.colors.backgroundBase
    Canvas(modifier.fillMaxWidth().height(height)) {
        drawRect(Brush.verticalGradient(0f to sky.top, SKY_MID_STOP to sky.bottom, 1f to base))
        // ISS-157: 낮 장면(해)의 노란 glow는 피그마 홈 장(H6 `138:358`, H8-4 `269:9013`)에서 거의 보이지 않는데
        // 앱에서는 카드 위 가운데에 흐린 노란 덩어리로 남아서, 해가 뜬 맑은 하늘에서는 그리지 않아요. 밤, 비, 눈은 그대로.
        if (moon || falling || scene == SkyScene.Night) {
            soft.draw(
                this,
                sky.glow,
                Offset(size.width * GLOW_X / SKY_W, size.height * GLOW_Y / SKY_H),
                Size(size.width * GLOW_W / SKY_W, size.height * GLOW_H / SKY_H),
                GlowBlur.toPx(),
                GLOW_ALPHA,
            )
        }
        // 비, 눈이 오면 해, 달, 별을 숨기고 빗줄기나 눈송이만 내려요(피그마 비, 눈 장면은 해, 달 투명도 0).
        if (falling) {
            drawFalling(particles, fall.value, weather == WeatherKind.Snow, dark, colors, soft)
        } else {
            drawOrbit {
                if (scene == SkyScene.Night) drawStars(stars, twinkle?.value, colors, soft)
                val center = Offset(
                    size.width * BODY_X,
                    BodyCenterY.toPx() + rise.value * RiseFrom.toPx() + float.value * FloatRange.toPx(),
                )
                if (moon) drawMoon(center, colors, soft) else drawSun(center, colors, soft)
            }
        }
    }
}

/** Sky Orbit: 안을 그린 뒤 fade mask로 아래쪽을 지워요. */
private inline fun DrawScope.drawOrbit(content: DrawScope.() -> Unit) {
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(Offset.Zero, size), Paint())
    content()
    drawRect(
        Brush.verticalGradient(0f to Color.Black, FADE_SOLID to Color.Black, FADE_CLEAR to Color.Transparent),
        blendMode = BlendMode.DstIn,
    )
    canvas.restore()
}

@Composable
private fun floatState(still: Boolean): State<Float> {
    if (still) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(FLOAT_MILLIS, easing = MorningMotion.EaseInOut), RepeatMode.Reverse),
        label = "floatY",
    )
}

/** 반짝임 시계(초). 멈춘 장면이면 null이라 별은 저마다의 고정 밝기로 그려요. */
@Composable
private fun twinkleState(still: Boolean): State<Float>? {
    if (still) return null
    return rememberInfiniteTransition(label = "twinkle").animateFloat(
        initialValue = 0f,
        targetValue = TWINKLE_LOOP_MILLIS / MILLIS_PER_SECOND,
        animationSpec = infiniteRepeatable(tween(TWINKLE_LOOP_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "twinkleSeconds",
    )
}

private const val MILLIS_PER_SECOND = 1_000f

/** 장면 하늘: 위, 아래, 빛 덩어리 색. */
private class SkyColors(val top: Color, val bottom: Color, val glow: Color)

private fun sceneColors(scene: SkyScene, c: MorningColors): SkyColors = when (scene) {
    SkyScene.Dawn -> SkyColors(c.sky2, c.sky5, c.sky4)
    SkyScene.Noon -> SkyColors(c.skyNoonTop, c.skyNoonBottom, c.skyNoonGlow)
    SkyScene.Dusk -> SkyColors(c.skyDuskTop, c.skyDuskBottom, c.skyDuskGlow)
    SkyScene.Night -> SkyColors(c.skyNightTop, c.skyNightBottom, c.skyNightGlow)
}

/** 별 34개의 자리, 크기, 반짝임 주기와 어긋남을 모두 [random]으로 정해요. */
fun randomStars(random: Random): List<Star> =
    List(STAR_COUNT) {
        Star(
            x = random.nextFloat(),
            y = random.nextFloat() * STAR_AREA,
            radius = 0.5f + random.nextFloat() * 1.5f,
            alpha = STAR_MIN_ALPHA + random.nextFloat() * (1f - STAR_MIN_ALPHA),
            blue = random.nextFloat() < STAR_BLUE_SHARE,
            periodSeconds = TwinklePeriods[random.nextInt(TwinklePeriods.size)],
            phase = random.nextFloat(),
        )
    }

/** [seconds]초일 때 별 투명도(0~1). 0에서 1로, 다시 0으로 부드럽게 되풀이해요. */
fun starTwinkleAlpha(star: Star, seconds: Float): Float {
    val turn = seconds / star.periodSeconds + star.phase
    return (1f - cos(turn * 2f * PI.toFloat())) / 2f
}

private fun DrawScope.drawStars(stars: List<Star>, seconds: Float?, c: MorningColors, soft: SoftOvals) {
    stars.forEach { s ->
        val center = Offset(s.x * size.width, s.y * size.height)
        val alpha = if (seconds == null) s.alpha else starTwinkleAlpha(s, seconds)
        val diameter = s.radius * 2
        if (diameter >= STAR_GLOW_MIN_DIAMETER) {
            soft.drawCircle(
                this,
                StarGlow,
                center,
                diameter.dp.toPx(),
                (diameter * STAR_GLOW_BLUR_PER_DIAMETER).dp.toPx(),
                alpha,
            )
        }
        drawCircle(
            color = if (s.blue) c.skyStarBlue else c.skyStar,
            radius = s.radius.dp.toPx(),
            center = center,
            alpha = alpha,
        )
    }
}

/** Sky Sun: halo 100% 흐림 40, inner glow 100% 흐림 18, core 방사형 0 / 0.70 / 1.00(`194:80`). */
private fun DrawScope.drawSun(center: Offset, c: MorningColors, soft: SoftOvals) {
    soft.drawCircle(this, c.celestialSunHalo, center, SunHalo.toPx(), SunHaloBlur.toPx())
    soft.drawCircle(this, c.celestialSunInnerGlow, center, SunInner.toPx(), SunInnerBlur.toPx())
    drawCircle(
        brush = Brush.radialGradient(
            0f to c.celestialSunCore1,
            SUN_CORE_MID to c.celestialSunCore2,
            1f to c.celestialSunCore3,
            center = center,
            radius = SunCore.toPx() / 2,
        ),
        radius = SunCore.toPx() / 2,
        center = center,
    )
}

/** 달 바다(본체 130 칸 기준 왼쪽 위 x, y, 폭, 높이). 모두 왼쪽 위를 축으로 시계 방향 12도, 흐림 6(`203:1081`~). */
private val Mares = listOf(
    floatArrayOf(18f, 22f, 46f, 38f),
    floatArrayOf(64f, 50f, 40f, 34f),
    floatArrayOf(30f, 72f, 52f, 36f),
    floatArrayOf(80f, 88f, 30f, 24f),
)
private const val MARE_ROTATION = 12f
private val MareBlur = 6.dp

/** 크레이터 9개(본체 130 칸 기준 왼쪽 위 x, y, 지름). */
private val Craters = listOf(
    floatArrayOf(24f, 58f, 14f),
    floatArrayOf(56f, 30f, 10f),
    floatArrayOf(88f, 40f, 18f),
    floatArrayOf(44f, 96f, 16f),
    floatArrayOf(94f, 76f, 11f),
    floatArrayOf(70f, 104f, 9f),
    floatArrayOf(16f, 90f, 8f),
    floatArrayOf(104f, 58f, 7f),
    floatArrayOf(60f, 70f, 6f),
)

/** 크레이터 안쪽 그림자(1, 1.5, 흐림 2, `#6B6185` 55%)와 왼쪽 위 테두리빛(-0.5, -0.5, 흰 50%). 피그마 원색. */
private val CraterShadow = Color(0x8C6B6185)
private val CraterShadowOffset = Offset(1f, 1.5f)
private val CraterShadowBlur = 2.dp
private val CraterRim = Color(0x80FFFFFF)
private const val CRATER_RIM_OFFSET = -0.5f

/** Sky Moon: halo 240 100% 흐림 40, 본체 방사형 0 / 0.75 / 1.00, 바다 4개, 크레이터 9개(`203:1080`). */
private fun DrawScope.drawMoon(center: Offset, c: MorningColors, soft: SoftOvals) {
    soft.drawCircle(this, c.celestialMoonHalo, center, MoonHalo.toPx(), MoonHaloBlur.toPx())
    val r = MoonCore.toPx() / 2
    val origin = Offset(center.x - r, center.y - r)
    val unit = MoonCore.toPx() / MoonCore.value
    drawCircle(
        brush = Brush.radialGradient(
            0f to c.celestialMoon1,
            MOON_MID to c.celestialMoon2,
            1f to c.celestialMoon3,
            center = Offset(origin.x + r * 2 * MOON_LIGHT_X, origin.y + r * 2 * MOON_LIGHT_Y),
            radius = r,
        ),
        radius = r,
        center = center,
    )
    val body = Path().apply { addOval(Rect(center, r)) }
    clipPath(body) {
        Mares.forEach { (x, y, w, h) ->
            val topLeft = Offset(origin.x + x * unit, origin.y + y * unit)
            rotate(MARE_ROTATION, pivot = topLeft) {
                soft.draw(this, c.celestialMoonMare, topLeft, Size(w * unit, h * unit), MareBlur.toPx())
            }
        }
        Craters.forEach { (x, y, d) -> drawCrater(Offset(origin.x + x * unit, origin.y + y * unit), d * unit, c) }
    }
}

private fun DrawScope.drawCrater(topLeft: Offset, diameter: Float, c: MorningColors) {
    val r = diameter / 2
    val center = Offset(topLeft.x + r, topLeft.y + r)
    val px = 1.dp.toPx()
    drawCircle(CraterRim, r, Offset(center.x + CRATER_RIM_OFFSET * px, center.y + CRATER_RIM_OFFSET * px))
    drawCircle(c.celestialMoonCrater, r, center)
    // 안쪽 그림자: 그림자 자리만큼 옮긴 원 바깥을 흐리게 칠하고 크레이터 안만 남겨요.
    val sigma = CraterShadowBlur.toPx() / 2
    val shifted = Offset(center.x + CraterShadowOffset.x * px, center.y + CraterShadowOffset.y * px)
    val outer = r + sigma * 2 + px * 2
    clipPath(Path().apply { addOval(Rect(center, r)) }) {
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.Transparent,
                ((r - sigma) / outer).coerceAtLeast(0f) to Color.Transparent,
                ((r + sigma) / outer).coerceAtMost(1f) to CraterShadow,
                1f to CraterShadow,
                center = shifted,
                radius = outer,
            ),
            radius = outer,
            center = shifted,
        )
    }
}

private const val RAIN_MILLIS = 4_000
private const val SNOW_MILLIS = 8_000

/** 뒤 비: 420 높이당 42개, 굵기 1.5, 길이 10~20, 100%(rain 168개/1680). 뒤 눈: 30개, 지름 3~7, 100%(60개/840). */
private const val RAIN_COUNT = 42
private const val SNOW_COUNT = 30
private const val PARTICLE_SEED = 11
private const val SNOW_SWAY = 0.015f
private const val FRONT_LAYER = 0.6f
private val RainMinLength = 10.dp
private val RainLengthRange = 10.dp
private val RainWidth = 1.5.dp

/** 뒤 눈송이 그림자 빛 번짐: 아침 `#596B85` 45% 흐림 2 아래 0.5, 밤 흰 55% 흐림 4(피그마 원색). */
private val SnowDayShadow = Color(0x73596B85)
private val SnowNightShadow = Color(0x8CFFFFFF)
private val SnowDayShadowBlur = 2.dp
private val SnowNightShadowBlur = 4.dp
private val SnowDayShadowY = 0.5.dp

/** 빗줄기, 눈송이 하나: 가로 자리, 처음 세로 자리, 크기(0~1), 빠르기 배수. */
private class Particle(val x: Float, val y: Float, val size: Float, val speed: Float)

private fun particles(weather: WeatherKind?): List<Particle> {
    val count = if (weather == WeatherKind.Snow) SNOW_COUNT else RAIN_COUNT
    val random = Random(PARTICLE_SEED)
    // 크기가 클수록(앞층) 빠르게 떨어져요. 빠르기는 1이나 2 배라 한 바퀴가 끊김 없이 이어져요.
    return List(count) {
        val size = random.nextFloat()
        Particle(random.nextFloat(), random.nextFloat(), size, if (size > FRONT_LAYER) 2f else 1f)
    }
}

/** 비 4초, 눈 8초 한 바퀴로 끝없이 내려요. '애니메이션 줄이기'면 멈춘 자리예요. */
@Composable
private fun fallState(still: Boolean, snow: Boolean): State<Float> {
    if (still) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "fall").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (snow) SNOW_MILLIS else RAIN_MILLIS, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "fallProgress",
    )
}

/** 비, 눈 하늘 색(아침과 밤). 다크 모드나 달 뜨는 시각은 밤 색이에요. */
private fun weatherColors(weather: WeatherKind?, night: Boolean, c: MorningColors): SkyColors = when {
    weather == WeatherKind.Snow && night ->
        SkyColors(c.weatherSnowNightTop, c.weatherSnowNightBottom, c.weatherSnowNightGlow)
    weather == WeatherKind.Snow -> SkyColors(c.weatherSnowDayTop, c.weatherSnowDayBottom, c.weatherSnowDayGlow)
    night -> SkyColors(c.weatherRainNightTop, c.weatherRainNightBottom, c.weatherRainNightGlow)
    else -> SkyColors(c.weatherRainDayTop, c.weatherRainDayBottom, c.weatherRainDayGlow)
}

@Suppress("LongParameterList")
private fun DrawScope.drawFalling(
    particles: List<Particle>,
    progress: Float,
    snow: Boolean,
    night: Boolean,
    c: MorningColors,
    soft: SoftOvals,
) {
    val color = if (snow || night) c.weatherParticle else c.weatherRainDayDrop
    particles.forEach { p ->
        val y = ((p.y + progress * p.speed) % 1f) * size.height
        if (snow) {
            val sway = sin((progress * p.speed + p.x) * 2f * PI.toFloat()) * SNOW_SWAY * size.width
            val center = Offset(p.x * size.width + sway, y)
            val diameter = (3f + p.size * 4f).dp.toPx()
            if (night) {
                soft.drawCircle(this, SnowNightShadow, center, diameter, SnowNightShadowBlur.toPx())
            } else {
                val shadowAt = Offset(center.x, center.y + SnowDayShadowY.toPx())
                soft.drawCircle(this, SnowDayShadow, shadowAt, diameter, SnowDayShadowBlur.toPx())
            }
            drawCircle(color = color, radius = diameter / 2, center = center)
        } else {
            // 피그마 빗줄기는 모서리 1 막대예요. 둥근 끝이 굵기만큼 늘어나서 그만큼 빼요.
            val width = RainWidth.toPx()
            val length = (RainMinLength.toPx() + RainLengthRange.toPx() * p.size - width).coerceAtLeast(0f)
            drawLine(
                color = color,
                start = Offset(p.x * size.width, y + width / 2),
                end = Offset(p.x * size.width, y + width / 2 + length),
                strokeWidth = width,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * 카드 앞으로 떨어지는 굵은 비, 큰 눈송이(피그마 `Home Weather Front` `227:8850`). 화면 전체에 깔아요.
 * 비는 굵기 2, 길이 18~29, 화면 높이당 14개, 100%, 4초에 화면 3번 내려가요.
 * 눈은 지름 아침 6.4~9.4, 밤 6~10, 12개, 100%, 그림자 빛 번짐(아침 `#4D6180` 40% 흐림 3 아래 1, 밤 흰 50% 흐림 5),
 * 8초에 화면 1번이에요. 터치는 받지 않아요. 비, 눈이 아니거나 '애니메이션 줄이기'면 그리지 않아요.
 */
@Suppress("UNUSED_PARAMETER") // time: 시각과 상관없어요. 부르는 쪽 모양을 지키려고 남겨 둬요.
@Composable
fun HomeWeatherFrontLayer(
    time: LocalTime,
    weather: WeatherKind?,
    modifier: Modifier = Modifier,
    nightInDark: Boolean = false,
) {
    val falling = weather == WeatherKind.Rain || weather == WeatherKind.Snow
    if (!falling || MorningTheme.reduceMotion) return
    val colors = remember { lightMorningColors() } // 날씨 색은 라이트, 다크 묶음 값이 같아요.
    val snow = weather == WeatherKind.Snow
    // 하늘과 같이 라이트는 낮 비, 낮 눈, 다크 홈([nightInDark])은 밤 비, 밤 눈 모양이에요(TSK-489, 결정 277).
    val night = nightInDark && MorningTheme.colors.isDark
    val fall = fallState(still = false, snow = snow)
    val drops = remember(weather) { frontParticles(snow) }
    val soft = rememberSoftOvals()
    val color = if (snow || night) colors.weatherParticle else colors.weatherRainDayDrop
    Canvas(modifier.fillMaxSize()) {
        val progress = fall.value
        drops.forEach { p ->
            val y = ((p.y + progress * p.speed) % 1f) * size.height
            if (snow) {
                val sway = sin((progress + p.x) * 2f * PI.toFloat()) * SNOW_SWAY * size.width
                val center = Offset(p.x * size.width + sway, y)
                val (min, range) = if (night) FrontSnowNight else FrontSnowDay
                val diameter = (min + p.size * range).dp.toPx()
                if (night) {
                    soft.drawCircle(this, FrontSnowNightShadow, center, diameter, FrontSnowNightBlur.toPx())
                } else {
                    val shadowAt = Offset(center.x, center.y + FrontSnowDayShadowY.toPx())
                    soft.drawCircle(this, FrontSnowDayShadow, shadowAt, diameter, FrontSnowDayBlur.toPx())
                }
                drawCircle(color = color, radius = diameter / 2, center = center)
            } else {
                val length = (FRONT_RAIN_MIN + p.size * FRONT_RAIN_RANGE).dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(p.x * size.width, y - length),
                    end = Offset(p.x * size.width, y),
                    strokeWidth = FrontRainWidth.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun frontParticles(snow: Boolean): List<Particle> {
    val random = Random(PARTICLE_SEED + 1)
    val count = if (snow) FRONT_SNOW_COUNT else FRONT_RAIN_COUNT
    val speed = if (snow) 1f else FRONT_RAIN_SPEED
    return List(count) { Particle(random.nextFloat(), random.nextFloat(), random.nextFloat(), speed) }
}

private const val FRONT_RAIN_COUNT = 14
private const val FRONT_SNOW_COUNT = 12
private const val FRONT_RAIN_SPEED = 3f
private const val FRONT_RAIN_MIN = 18f
private const val FRONT_RAIN_RANGE = 11f
private val FrontRainWidth = 2.dp

/** 앞 눈 지름(가장 작은 값, 폭): 아침 6.4~9.4, 밤 6~10. */
private val FrontSnowDay = 6.4f to 3f
private val FrontSnowNight = 6f to 4f
private val FrontSnowDayShadow = Color(0x664D6180)
private val FrontSnowNightShadow = Color(0x80FFFFFF)
private val FrontSnowDayBlur = 3.dp
private val FrontSnowNightBlur = 5.dp
private val FrontSnowDayShadowY = 1.dp
