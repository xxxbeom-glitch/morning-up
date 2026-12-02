@file:Suppress("MagicNumber") // 숨쉬는 빛 크기와 소리 색 섞는 비율은 시안 값 그대로예요(design-system.md Z2).

package com.lumian.morningup.feature.sleep

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Timer
import com.composables.icons.lucide.X
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.alarm.sleep.SleepPlayback
import com.lumian.morningup.core.alarm.sleep.SleepPlayer
import com.lumian.morningup.core.designsystem.component.MorningIconButton
import com.lumian.morningup.core.designsystem.component.MorningModalSheet
import com.lumian.morningup.core.designsystem.component.MorningRadioRow
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.SleepTrack
import com.lumian.morningup.core.model.SleepTracks
import com.lumian.morningup.core.ui.SoftOvals
import com.lumian.morningup.core.ui.rememberSoftOvals

private const val INHALE_MILLIS = 4_000
private const val EXHALE_MILLIS = 6_000
private val PlayButton = 112.dp
private val PlayIcon = 36.dp

/** 숨쉬는 빛 3겹: 날숨 지름, 들숨 지름, 투명도, 번짐(피그마 Z2 `220:3364`의 레이어 흐림 14, 28, 48). */
private val BreathRings = listOf(
    BreathRing(150f, 172f, 0.22f, 14f),
    BreathRing(216f, 250f, 0.16f, 28f),
    BreathRing(300f, 340f, 0.10f, 48f),
)

private data class BreathRing(val small: Float, val large: Float, val alpha: Float, val blur: Float)

/** 피그마 Z2 `220:3350`(breath y 220 - 상태 표시줄 52): 상태 표시줄 아래 168에서 숨 고리 칸(320)이 시작하고, 그 아래 12에 제목이 와요. */
private val BreathTop = 168.dp
private val BreathBox = 320.dp
private val TitleGap = MorningDimens.space12

/** 들숨 때 버튼 뒤로 퍼지는 물결 2겹의 끝 지름. */
private val Ripples = listOf(380f, 460f)

/**
 * Z2 재생(전체 화면, 하단 메뉴 없음, 늘 다크). 열리면 그 소리를 틀어요. 닫아도 재생은 이어지고 알림으로 조절해요.
 * 소리를 찾지 못하면 [onBack]으로 바로 닫아요.
 */
@Composable
fun SleepPlayerPage(trackId: String, onBack: () -> Unit, viewModel: SleepViewModel = hiltViewModel()) {
    val track = remember(trackId) { SleepTracks.find(trackId) }
    val playback by viewModel.playback.collectAsStateWithLifecycle()
    LaunchedEffect(trackId) {
        if (track == null) onBack() else viewModel.play(trackId)
    }
    if (track == null) return
    MorningTheme(darkTheme = true, reduceMotion = MorningTheme.reduceMotion) {
        SleepPlayerScreen(
            track = track,
            playback = playback?.takeIf { it.trackId == trackId },
            onBack = onBack,
            onToggle = { viewModel.toggle(trackId) },
            onTimer = viewModel::setTimer,
        )
    }
}

@Composable
internal fun SleepPlayerScreen(
    track: SleepTrack,
    playback: SleepPlayback?,
    onBack: () -> Unit,
    onToggle: () -> Unit,
    onTimer: (Int?) -> Unit,
) {
    val playing = playback?.playing == true
    val art = remember(track.id) { sleepArt(track.id) }
    // 숨 빛: 피그마는 빗소리만 `#A0CDF0`이라 다른 소리는 첫 얼룩 색을 같은 만큼 밝게 써요.
    val glow = remember(art) { art.breath ?: lerp(art.shader[0], Color.White, BREATH_LIGHTEN) }
    val soft = rememberSoftOvals()
    var sheet by remember { mutableStateOf(false) }
    // 재생 중에도 닫기, 버튼, 글자, 칩은 늘 보여요(11-19 사용자 결정으로 숨기지 않음, 결정 32를 바꿈).
    val breath by breathState(still = MorningTheme.reduceMotion || !playing)
    Box(
        Modifier
            .fillMaxSize()
            .background(
                // 피그마 Z2 바탕: `art/sleep-thumb` 끝 색 0 → 시작 색 0.5 → `art/sleep/090D18` 1.
                Brush.verticalGradient(listOf(art.thumb.second, art.thumb.first, NightBase)),
            )
            .drawBehind { drawPlayerGlows(soft, art, breath) },
    ) {
        MorningIconButton(
            icon = Lucide.X,
            contentDescription = stringResource(R.string.sleep_close),
            onClick = onBack,
            modifier = Modifier.statusBarsPadding().padding(start = MorningDimens.space8, top = MorningDimens.space8),
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(BreathTop))
            Box(Modifier.size(BreathBox).drawBehind { drawBreath(glow, breath) }, contentAlignment = Alignment.Center) {
                PlayPauseButton(playing = playing, onClick = onToggle)
            }
            Spacer(Modifier.height(TitleGap))
            Column(
                Modifier.padding(horizontal = MorningDimens.space24),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    stringResource(SoundNames.sleepTrack(track.id)),
                    style = MorningTheme.typography.headlineLarge,
                    color = MorningTheme.colors.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(MorningDimens.space4))
                Text(
                    stringResource(
                        R.string.sleep_meta,
                        SleepTracks.groupOf(track.id)?.let {
                            stringResource(SoundNames.sleepGroup(it.key))
                        }.orEmpty(),
                        track.minutes,
                    ),
                    style = MorningTheme.typography.bodySmall,
                    color = MorningTheme.colors.textSecondary,
                )
            }
            Spacer(Modifier.weight(1f))
            TimerChip(playback, onClick = { sheet = true })
            Spacer(Modifier.height(MorningDimens.space48))
        }
        TimerSheet(visible = sheet, current = playback?.timerMinutes, onDismiss = { sheet = false }) {
            onTimer(it)
            sheet = false
        }
    }
}

private val NightBase = Color(0xFF090D18)

@Composable
private fun breathState(still: Boolean): State<Float> {
    if (still) return remember { mutableFloatStateOf(0f) }
    // 들숨 4초 동안 커지고, 날숨 6초 동안 작아져요.
    return rememberInfiniteTransition(label = "breath").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = INHALE_MILLIS + EXHALE_MILLIS
                0f at 0 using FastOutSlowInEasing
                1f at INHALE_MILLIS using FastOutSlowInEasing
            },
        ),
        label = "breathPhase",
    )
}

private const val BREATH_LIGHTEN = 0.3f

/**
 * 피그마 Z2 커버 빛 3개(모두 100%): `cover light` 첫 얼룩 색 320x320 (140,-120) 흐림 100,
 * `cover deep` 셋째 색 360x320 (-140,560) 흐림 110, `cover lilac` 둘째 색 240x240 (200,320) 흐림 110.
 * 위아래 둘은 숨에 맞춰 살짝 움직여요.
 */
private fun DrawScope.drawPlayerGlows(soft: SoftOvals, art: SleepArt, breath: Float) {
    val unit = size.width / 360f
    val yUnit = size.height / 800f
    val shift = 16f * breath
    soft.draw(
        this,
        art.shader[0],
        Offset(140f * unit, (-120f + shift) * yUnit),
        Size(320f * unit, 320f * unit),
        100.dp.toPx(),
    )
    soft.draw(
        this,
        art.shader[2],
        Offset(-140f * unit, (560f - shift) * yUnit),
        Size(360f * unit, 320f * unit),
        110.dp.toPx(),
    )
    soft.draw(this, art.shader[1], Offset(200f * unit, 320f * yUnit), Size(240f * unit, 240f * unit), 110.dp.toPx())
}

private fun DrawScope.drawBreath(glow: Color, breath: Float) {
    Ripples.forEach { end ->
        if (breath > 0f) {
            val d = PlayButton.toPx() + (end.dp.toPx() - PlayButton.toPx()) * breath
            drawCircle(glow.copy(alpha = 0.18f * (1f - breath)), d / 2, style = Stroke(1.dp.toPx()))
        }
    }
    // 피그마처럼 테두리 없이 번진 빛으로 그려요(흐림 반경만큼 안팎으로 서서히 사라짐).
    BreathRings.asReversed().forEach { ring ->
        val r = (ring.small + (ring.large - ring.small) * breath).dp.toPx() / 2
        val b = ring.blur.dp.toPx()
        val c = glow.copy(alpha = ring.alpha * (1f + 0.4f * breath))
        val outer = r + b
        drawCircle(
            Brush.radialGradient(
                0f to c,
                ((r - b).coerceAtLeast(0f) / outer) to c,
                1f to c.copy(alpha = 0f),
                center = center,
                radius = outer,
            ),
            radius = outer,
        )
    }
}

@Composable
private fun PlayPauseButton(playing: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val play = remember { Lucide.Play.filled() }
    val pause = remember { Lucide.Pause.filled() }
    Box(
        modifier
            .size(PlayButton)
            .background(MorningTheme.colors.textPrimary, CircleShape)
            .morningClickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (playing) pause else play,
            contentDescription = stringResource(if (playing) R.string.sleep_pause else R.string.sleep_play),
            tint = MorningTheme.colors.textInverse,
            modifier = Modifier.size(PlayIcon),
        )
    }
}

/** 종료 타이머 칩: 꺼져 있으면 '종료 타이머', 돌고 있으면 남은 분('28분 남음', 올림). */
@Composable
private fun TimerChip(playback: SleepPlayback?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val left = playback?.remainingMillis?.takeIf { playback.timerMinutes != null }
    val label = if (left == null) {
        stringResource(R.string.sleep_timer_chip_off)
    } else {
        val minutes = ((left + SleepPlayer.MILLIS_PER_MINUTE - 1) / SleepPlayer.MILLIS_PER_MINUTE).toInt()
        stringResource(R.string.sleep_timer_left, minutes)
    }
    Row(
        modifier
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(percent = 50))
            .morningClickable(enabled = playback != null, onClick = onClick)
            // 피그마 Z2 칩: 왼쪽 16, 오른쪽 20, 위아래 10, 사이 8.
            .padding(
                start = MorningDimens.space16,
                end = MorningDimens.space20,
                top = MorningDimens.space10,
                bottom = MorningDimens.space10,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        Icon(
            Lucide.Timer,
            contentDescription = null,
            tint = MorningTheme.colors.textPrimary,
            modifier = Modifier.size(20.dp),
        )
        Text(label, style = MorningTheme.typography.bodyMediumStrong, color = MorningTheme.colors.textPrimary)
    }
}

/** Z2-1 종료 타이머 고르기. 완료 버튼 없이 줄을 누르면 바로 정해지고 닫혀요. */
@Composable
private fun TimerSheet(visible: Boolean, current: Int?, onDismiss: () -> Unit, onPick: (Int?) -> Unit) {
    MorningModalSheet(visible = visible, onDismiss = onDismiss, tag = "sleepTimerSheet") {
        Text(
            stringResource(R.string.sleep_timer_sheet_title),
            style = MorningTheme.typography.titleMedium,
            color = MorningTheme.colors.textPrimary,
            // 피그마 Z2-1(`313:6996`): Sheet Header 아래 16 + 목록 위 8, 줄 높이 `size/row-plain` 44, 목록 아래 32.
            modifier = Modifier.padding(top = MorningDimens.space8, bottom = MorningDimens.space24),
        )
        SleepTracks.TIMER_MINUTES.forEach { minutes ->
            MorningRadioRow(
                label = if (minutes == null) {
                    stringResource(R.string.sleep_timer_option_off)
                } else {
                    stringResource(R.string.sleep_timer_option, minutes)
                },
                selected = current == minutes,
                onClick = { onPick(minutes) },
            )
        }
        Spacer(Modifier.height(MorningDimens.space32))
    }
}
