package com.lumian.morningup.feature.edit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.alarm.ring.RingtonePreviewer
import com.lumian.morningup.core.designsystem.component.fillOnly
import com.lumian.morningup.core.designsystem.component.filledWithStroke
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.Ringtones
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** 미리 듣기 크기. 폰 알람 볼륨의 50%까지만(갑자기 크게 울리지 않게, 기획 O4-3). */
private const val PREVIEW_VOLUME_PERCENT = 50


/** 손을 뗄 때 빠르기를 몇 초만큼 더 미끄러지게 할지(가볍게 튕기면 한두 곡 더 넘어가요). */
private const val FLING_SECONDS = 0.12f

const val FIRST_RUN_JUKEBOX_TAG = "firstRunJukebox"
const val FIRST_RUN_JUKEBOX_PLAY_TAG = "firstRunJukeboxPlay"

/**
 * O4-3 벨소리 주크박스(피그마 `1459:33450`, D57, D68, D71). 가운데 포커스 카드(곡 이름, 파형, 멈춤 버튼)와
 * 위아래 흐린 곡 이름 셋씩. 위아래로 밀면 다음 곡이 카드에 들어오고, 그 곡을 고르고 들려줘요.
 * 흐린 곡 이름을 눌러도 그 곡으로 가요. 카드나 멈춤 버튼은 재생, 멈춤을 바꿔요. 이 단계를 떠나면 소리를 멈춰요.
 */
@Composable
internal fun FirstRunJukebox(selectedId: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val previewer = remember(context) { RingtonePreviewer(context.applicationContext) }
    DisposableEffect(previewer) { onDispose { previewer.stop() } }
    // 알람음 46곡 전부(TSK-453). '랜덤'은 12-04부터 목록에 없어요.
    val tones = Ringtones.all
    val last = tones.lastIndex.toFloat()
    val scope = rememberCoroutineScope()
    val reduceMotion = MorningTheme.reduceMotion
    val stepPx = with(LocalDensity.current) { SideStep.toPx() }
    val start = tones.indexOfFirst { it.id == Ringtones.find(selectedId).id }.coerceAtLeast(0)
    var position by rememberSaveable { mutableFloatStateOf(start.toFloat()) }
    var playing by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    var playJob by remember { mutableStateOf<Job?>(null) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    fun stop() {
        playJob?.cancel()
        previewer.stop()
        playing = false
    }
    // 앱이 뒤로 가면(홈 버튼 등) 소리를 멈춰요. 미리 듣기에 시간 제한이 없어져서(TSK-463 8번) 꼭 멈춰야 해요.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { stop() }

    // 멈춤을 누르거나 다른 곡으로 가거나 이 단계를 떠날 때까지 곡을 되풀이해요(TSK-463 8번, 전엔 10초).
    // 파형은 곡 한 바퀴(30초 루프) 동안 채워지고, 되풀이하면 처음부터 다시 채워져요.
    fun play(id: String) {
        stop()
        previewer.preview(id, PREVIEW_VOLUME_PERCENT)
        playing = true
        playJob = scope.launch {
            progress.snapTo(0f)
            // 곡을 열지 못하면(시험 환경 등) 칠하기를 그만둬요.
            while (isActive && previewer.isPlaying) {
                withFrameMillis { }
                progress.snapTo(previewer.progress)
            }
        }
    }

    fun settle(target: Int) {
        val index = target.coerceIn(0, tones.lastIndex)
        settleJob?.cancel()
        settleJob = scope.launch {
            if (reduceMotion) {
                position = index.toFloat()
            } else {
                animate(
                    initialValue = position,
                    targetValue = index.toFloat(),
                    animationSpec = MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion = false),
                ) { value, _ ->
                    position = value
                }
            }
            val id = tones[index].id
            onSelect(id)
            play(id)
        }
    }

    val dragState = rememberDraggableState { delta ->
        position = (position - delta / stepPx).coerceIn(0f, last)
    }
    val focused = position.roundToInt().coerceIn(0, tones.lastIndex)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(JukeboxHeight)
            .testTag(FIRST_RUN_JUKEBOX_TAG)
            .draggable(
                state = dragState,
                orientation = Orientation.Vertical,
                onDragStarted = {
                    settleJob?.cancel()
                    stop()
                },
                onDragStopped = { velocity ->
                    settle((position - velocity / stepPx * FLING_SECONDS).roundToInt())
                },
            ),
    ) {
        tones.forEachIndexed { index, tone ->
            val d = index - position
            if (abs(d) < MAX_SIDE_DISTANCE) {
                SideName(
                    name = stringResource(SoundNames.ringtone(tone.id)),
                    distance = d,
                    onClick = { settle(index) },
                )
            }
        }
        FocusCard(
            name = stringResource(SoundNames.ringtone(tones[focused].id)),
            soundId = tones[focused].id,
            playing = playing,
            progress = progress.value,
            onToggle = { if (playing) stop() else play(tones[focused].id) },
            modifier = Modifier
                .padding(horizontal = MorningDimens.space16)
                .offset(y = CardTop),
        )
    }
}

/**
 * 위아래 흐린 곡 이름. [distance]는 카드에서 몇 칸 떨어졌는지(위는 음수). 1칸 17 진하기 55%, 2칸 15 30%, 3칸 15 18%.
 * 1칸보다 가까우면 카드 쪽으로 들어가며 사라져요.
 */
@Composable
private fun SideName(name: String, distance: Float, onClick: () -> Unit) {
    val away = abs(distance)
    val alpha = when {
        away < 1f -> lerp(0f, SideAlphas[0], away)
        away < 2f -> lerp(SideAlphas[0], SideAlphas[1], away - 1f)
        away < 3f -> lerp(SideAlphas[1], SideAlphas[2], away - 2f)
        else -> lerp(SideAlphas[2], 0f, (away - 3f).coerceAtMost(1f))
    }
    val sign = if (distance < 0) -1f else 1f
    val restTop = if (sign < 0) AboveFirstTop.value else BelowFirstTop.value
    val top = if (away < 1f) {
        lerp(CardTextTop.value, restTop, away)
    } else {
        restTop + sign * (away - 1f) * SideStep.value
    }
    val near = away < NEAR_LIMIT
    Text(
        text = name,
        style = MorningTheme.typography.titleMedium.copy(
            fontSize = if (near) NearSize else FarSize,
            letterSpacing = if (near) NearSpacing else FarSpacing,
        ),
        color = MorningTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = top.dp)
            .height(SideTextHeight)
            .alpha(alpha)
            .morningClickable(enabled = alpha > 0f, role = Role.Button, onClick = onClick),
    )
}

/** 포커스 카드 그림자: 피그마 1459:33464 원값(스타일 없음) 그대로. */
private val FocusCardShadow = Shadow(
    radius = 32.dp,
    spread = 0.dp,
    color = Color(0xFF0A6BF0),
    alpha = 0.14f,
    offset = DpOffset(0.dp, 12.dp),
)

/**
 * 포커스 카드: `surface/card`, 모서리 `radius/card`, 그림자 [FocusCardShadow](ISS-140), 안쪽 20, 사이 8.
 * 곡 이름 `Title/Large` 가운데, 아래 파형과 멈춤 버튼.
 */
@Composable
private fun FocusCard(
    name: String,
    soundId: String,
    playing: Boolean,
    progress: Float,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .morningShadow(FocusCardShadow, shape)
            .background(colors.surfaceCard, shape)
            .clip(shape)
            .morningClickable(role = Role.Button, onClick = onToggle)
            .padding(MorningDimens.space20),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
    ) {
        Text(
            text = name,
            style = MorningTheme.typography.titleLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Waveform(soundId = soundId, played = if (playing || progress < 1f) progress else 0f, modifier = Modifier.weight(1f))
            Box(Modifier.width(MorningDimens.space12))
            PlayButton(playing = playing, onClick = onToggle)
        }
    }
}

/**
 * 피그마 파형 막대 41개(폭 3, 둥글기 2, 칸 높이 24). 들은 만큼 `primary/default`, 나머지는 #C9D1DE.
 * 높이는 곡마다 한 바퀴(30초 루프)의 크기([RingtoneBars], 12-04 메모 2, TSK-463). 값이 없는 곡은 피그마 막대 그대로예요.
 */
@Composable
private fun Waveform(soundId: String, played: Float, modifier: Modifier = Modifier) {
    val playedColor = MorningTheme.colors.primaryDefault
    val heights = RingtoneBars.of(soundId)?.map { WaveHeight * it } ?: WaveBars.map { it.dp }
    val playedBars = (played * heights.size).roundToInt()
    Row(
        modifier = modifier.height(WaveHeight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        heights.forEachIndexed { index, height ->
            Box(
                Modifier
                    .size(width = BarWidth, height = height)
                    .background(if (index < playedBars) playedColor else WaveOff, RoundedCornerShape(BarRadius)),
            )
        }
    }
}

/** 피그마 `Play Button / 멈춤`: 28 원 `primary/default`, 아이콘 14 `primary/on`. 멈춰 있으면 재생 아이콘이에요. */
@Composable
private fun PlayButton(playing: Boolean, onClick: () -> Unit) {
    val colors = MorningTheme.colors
    val label = stringResource(if (playing) R.string.first_run_sound_pause else R.string.first_run_sound_play)
    Box(
        modifier = Modifier
            .size(PlaySize)
            .clip(CircleShape)
            .background(colors.primaryDefault, CircleShape)
            .testTag(FIRST_RUN_JUKEBOX_PLAY_TAG)
            .semantics { contentDescription = label }
            .morningClickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (playing) PauseFilled else PlayFilled,
            contentDescription = null,
            tint = colors.primaryOn,
            modifier = Modifier.size(PlayIconSize),
        )
    }
}

// 피그마 O4-3 자리(제목 아래 끝 y 144 기준): 위 곡 228, 268, 308 → 카드 360~464 → 아래 곡 492, 532, 572.
private val SideStep = 40.dp
private val SideTextHeight = 24.dp
private val AboveFirstTop = 80.dp
private val CardTop = 132.dp
private val CardTextTop = 172.dp
private val BelowFirstTop = 264.dp
private val JukeboxHeight = 368.dp

/** 주크박스 칸이 제목 아래 몇 dp에서 시작하는지(피그마 228 - 144). */
internal val JukeboxTopGap = 84.dp

private const val MAX_SIDE_DISTANCE = 4f
private const val NEAR_LIMIT = 1.5f
private val SideAlphas = listOf(0.55f, 0.30f, 0.18f)
private val NearSize = 17.sp
private val FarSize = 15.sp
private val NearSpacing = (-0.17).sp
private val FarSpacing = (-0.15).sp

private val WaveHeight = 24.dp
private val BarWidth = 3.dp
private val BarRadius = MorningDimens.radiusFull

/** 안 들은 파형 막대. 맞는 변수가 없어 피그마 값 그대로예요(design-system.md 11-29 '고정값으로 남긴 것'). */
private val WaveOff = Color(0xFFC9D1DE)
private val PlaySize = 28.dp
private val PlayIconSize = 14.dp

/** 피그마 `icon/pause-filled`(`1789:46100`, 14, `primary/on`): Lucide pause를 선 없이 채운 모양(ISS-112). */
private val PauseFilled: ImageVector by lazy { Lucide.Pause.fillOnly() }

/** 피그마 세트 `icon/play`(`137:494`): Lucide play를 칠 + 선 2로(ISS-112). */
private val PlayFilled: ImageVector by lazy { Lucide.Play.filledWithStroke() }

/** 피그마 `waveform`(1459:33470) 막대 높이 41개. */
private val WaveBars = listOf(
    18, 14, 4, 16, 20, 16, 6, 8, 7, 5, 11, 11, 3, 14, 22, 20, 9, 8, 13, 10, 4,
    8, 5, 11, 19, 19, 11, 8, 17, 17, 10, 5, 7, 5, 12, 16, 10, 8, 19, 22, 15,
)
