@file:Suppress("MagicNumber") // 잠들기 탭만의 분위기 색과 빛 덩어리 자리예요(design-system.md: 변수 없이 원색).

package com.lumian.morningup.feature.sleep

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.SleepGroup
import com.lumian.morningup.core.model.SleepTrack
import com.lumian.morningup.core.model.SleepTracks
import com.lumian.morningup.core.ui.SoftOvals
import com.lumian.morningup.core.ui.rememberSoftOvals
import kotlinx.coroutines.launch

private const val DRIFT_MILLIS = 14_000

/** 묶음 제목 이름표(테스트용). `"$SLEEP_GROUP_TAG$index"`. */
const val SLEEP_GROUP_TAG = "sleepGroup"

/** 썸네일 이름표(테스트용). `"$SLEEP_TILE_TAG${track.id}"`. */
const val SLEEP_TILE_TAG = "sleepTile"

private const val GRID_COLUMNS = 2

/**
 * Z1 수면 라운지(늘 다크 모드로 감싸서 불러요). 빛 덩어리가 천천히 떠다니고, 위 언더라인 탭은 같은 이름 묶음으로 가는 앵커예요.
 * 묶음은 상황별 이름이고 썸네일을 2열로 쌓아요(결정 104). 목록을 넘기면 지금 보이는 묶음의 탭이 칠해져요.
 * 타일을 누르면 [onOpenTrack]으로 Z2 재생 화면을 열어요.
 */
@Composable
fun SleepScreen(onOpenTrack: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val groups = SleepTracks.groups
    // 묶음마다 제목 1줄 + 썸네일 줄(2열). 탭을 누르면 그 묶음 제목 자리로 옮겨가요.
    val headerIndexes = remember(groups) {
        groups.runningFold(0) { index, group -> index + 1 + rowCount(group) }.dropLast(1)
    }
    val tab by remember(headerIndexes) {
        derivedStateOf { headerIndexes.indexOfLast { it <= listState.firstVisibleItemIndex }.coerceAtLeast(0) }
    }
    val t by driftState(MorningTheme.reduceMotion)
    val soft = rememberSoftOvals()
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to LoungeTop, LOUNGE_MID to LoungeBottom, 1f to LoungeBottom))
            .drawBehind { drawLoungeGlows(soft, t) },
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            // 위 여백 24+8(11-18 사용자 요청: 홈 말고 모든 화면 위 여백을 늘림)
            Column(
                Modifier.padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = MorningDimens.space32,
                ),
            ) {
                Text(
                    stringResource(R.string.sleep_title),
                    style = MorningTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(MorningDimens.space4))
                Text(
                    stringResource(R.string.sleep_subtitle),
                    style = MorningTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.height(MorningDimens.space24))
            GroupTabs(selected = tab) { i ->
                scope.launch { listState.animateScrollToItem(headerIndexes[i]) }
            }
            // 탭 줄 아래 화면 너비 구분선 1(피그마 Z1 탭 줄 `538:11922`의 아래 선, border/default).
            Box(Modifier.fillMaxWidth().height(1.dp).background(colors.borderDefault))
            // 목록 여백은 피그마 Z1 `220:1529` list(스크롤) 위 24, 좌우 24, 아래 space/120이에요(ISS-110).
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = MorningDimens.space24,
                    bottom = MorningDimens.space120,
                ),
            ) {
                groups.forEachIndexed { index, group -> groupSection(index, group, onOpenTrack) }
            }
        }
        // 아래 하단 메뉴 뒤로 목록이 자연스럽게 사라져요(피그마 `bottom fade` 360x140, `art/sleep/0E0C13` 0 → 92% → 100%).
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(*LoungeFade.toTypedArray())),
        )
    }
}

@Composable
private fun driftState(still: Boolean): State<Float> {
    if (still) return remember { mutableFloatStateOf(0.5f) }
    return rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(DRIFT_MILLIS), RepeatMode.Reverse),
        label = "drift",
    )
}

/** 떠다니는 폭(피그마 360 기준). 0.5에서 피그마 자리 그대로예요. */
private const val DRIFT = 24f
private const val LOUNGE_W = 360f
private const val LOUNGE_H = 800f

/** 피그마 Z1 빛 덩어리 3개(남색, 보라, 자두, 100%, 흐림 90/100/110)를 천천히 떠다니게 그려요(ISS-118). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLoungeGlows(soft: SoftOvals, t: Float) {
    val unit = size.width / LOUNGE_W
    val yUnit = size.height / LOUNGE_H
    val d = (t - 0.5f) * DRIFT
    LoungeGlows.forEachIndexed { i, g ->
        val dx = if (i == 1) -d else d
        val dy = if (i == 2) -d / 2 else d / 2
        soft.draw(
            this,
            g.color,
            Offset((g.x + dx) * unit, (g.y + dy) * yUnit),
            Size(g.w * unit, g.h * unit),
            g.blur.dp.toPx(),
        )
    }
}

/** 언더라인 탭 줄(왼쪽 24, 사이 24). 고른 탭만 글자가 진하고 아래 줄이 칠해져요. */
@Composable
private fun GroupTabs(selected: Int, onSelect: (Int) -> Unit) {
    val colors = MorningTheme.colors
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = MorningDimens.space24),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space24),
    ) {
        SleepTracks.groups.forEachIndexed { i, group ->
            val on = i == selected
            val textColor by animateColorAsState(
                if (on) colors.textPrimary else colors.textSecondary,
                animationSpec = MorningMotion.effects(MorningMotion.EffectsDefault),
                label = "tab",
            )
            val lineColor by animateColorAsState(
                if (on) colors.primaryDefault else Color.Transparent,
                animationSpec = MorningMotion.effects(MorningMotion.EffectsDefault),
                label = "tabLine",
            )
            Column(Modifier.width(IntrinsicSize.Max).morningClickable(onClick = { onSelect(i) })) {
                Text(
                    stringResource(SoundNames.sleepGroup(group.key)),
                    style = if (on) MorningTheme.typography.bodyMediumStrong else MorningTheme.typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.padding(vertical = MorningDimens.space10),
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(lineColor, RoundedCornerShape(MorningDimens.radiusFull)),
                )
            }
        }
    }
}

private fun rowCount(group: SleepGroup): Int = (group.tracks.size + GRID_COLUMNS - 1) / GRID_COLUMNS

/**
 * 묶음 한 칸: 제목(13 회색, 결정 104) 아래 16 띄워 썸네일 2열(사이 가로세로 12). 묶음 사이는 40.
 * 첫 묶음은 위 여백 없이 시작해요.
 */
private fun LazyListScope.groupSection(index: Int, group: SleepGroup, onOpenTrack: (String) -> Unit) {
    item(key = "header_$index") {
        Text(
            stringResource(SoundNames.sleepGroup(group.key)),
            style = MorningTheme.typography.bodySmallStrong,
            color = MorningTheme.colors.textSecondary,
            modifier = Modifier
                .padding(top = if (index == 0) 0.dp else MorningDimens.space40, bottom = MorningDimens.space16)
                .testTag("$SLEEP_GROUP_TAG$index"),
        )
    }
    items(group.tracks.chunked(GRID_COLUMNS), key = { row -> "row_${row.first().id}" }) { row ->
        Row(
            Modifier.fillMaxWidth().padding(bottom = MorningDimens.space12),
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            row.forEach { track ->
                SleepTile(track, Modifier.weight(1f)) { onOpenTrack(track.id) }
            }
            repeat(GRID_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** 피그마 타일 `bottom shade`는 150 중 위 60부터 아래 끝까지예요. */
private const val TILE_SHADE_TOP = 60f / 150f

/**
 * 썸네일(피그마 360 폭에서 150 정사각형). 그림은 피그마 `art/sleep-thumb`, `art/shader` 색 그대로([SleepArts]).
 * 트랙 제목(두 줄까지)과 재생 시간은 썸네일 안 아래에 `bottom shade`와 함께 둬요(결정 104).
 */
@Composable
private fun SleepTile(track: SleepTrack, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val soft = rememberSoftOvals()
    val art = remember(track.id) { sleepArt(track.id) }
    Box(
        modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(MorningDimens.radiusTile))
            .drawBehind {
                drawTileArt(art, soft)
                val top = size.height * TILE_SHADE_TOP
                drawRect(
                    Brush.verticalGradient(TileShade, startY = top, endY = size.height),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, size.height - top),
                )
            }
            .morningClickable(onClick = onClick)
            .testTag("$SLEEP_TILE_TAG${track.id}"),
    ) {
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(
                    start = MorningDimens.space12,
                    end = MorningDimens.space12,
                    top = MorningDimens.space24,
                    bottom = MorningDimens.space12,
                ),
        ) {
            Text(
                stringResource(SoundNames.sleepTrack(track.id)),
                // 피그마 Z1 트랙 칸: 제목 `Body/Medium` `text/body`, 재생 시간 `Caption/Medium` `text/tertiary`.
                style = MorningTheme.typography.bodyMedium,
                color = MorningTheme.colors.textBody,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MorningDimens.space2))
            Text(
                stringResource(R.string.sleep_minutes, track.minutes),
                style = MorningTheme.typography.captionMedium,
                color = MorningTheme.colors.textTertiary,
            )
        }
    }
}
