package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.alarm.ring.RingtonePreviewer
import com.lumian.morningup.core.designsystem.component.MorningRadioRow
import com.lumian.morningup.core.designsystem.component.MorningTabChip
import com.lumian.morningup.core.designsystem.component.MorningTabChipRow
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.RingtoneGroup
import com.lumian.morningup.core.model.Ringtones
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * S5 알람음(일반형, 피그마 `S5` `153:1884`, `S5-2` `162:1494`, TSK-453). 위 테두리선 버튼형 탭(이모지 + 묶음 이름)은
 * 그 묶음 위치로 가는 바로가기이고, 아래는 9묶음 46곡을 묶음별로 이어 보여 줘요.
 * 줄을 누르면 바로 고르고 미리 들려줘요(11-19 사용자 결정). 듣는 동안 그 줄에 `audio-lines` 표시가 떠요(TSK-373).
 * 미리 듣기는 시간 제한 없이 곡을 되풀이해요(TSK-463 8번, 전엔 10초). 듣는 줄을 다시 누르거나, 다른 줄을 누르거나,
 * 화면을 떠나거나 앱이 뒤로 가면 멈춰요.
 * 미리 듣기 크기는 이 알람의 볼륨([volumePercent])이에요. 완료 버튼 없이 뒤로 나가면 고른 값이 그대로 남아요.
 * 피그마 맨 끝 '내 파일'(기기에서 음악 고르기)은 아직 기능이 없어 넣지 않았어요.
 */
@Composable
fun SoundPage(
    selectedId: String,
    volumePercent: Int,
    onBack: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    groups: List<RingtoneGroup> = Ringtones.groups,
) {
    val colors = MorningTheme.colors
    val context = LocalContext.current
    val previewer = remember(context) { RingtonePreviewer(context.applicationContext) }
    DisposableEffect(previewer) { onDispose { previewer.stop() } }
    // 시험 알람 F(진동만)는 아무 줄도 고르지 않은 모양이에요.
    val selected = if (selectedId == Alarm.SILENT_SOUND_ID) null else Ringtones.find(selectedId).id
    // 미리 듣는 곡. 멈추면 표시를 지워요.
    var playingId by remember { mutableStateOf<String?>(null) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        previewer.stop()
        playingId = null
    }
    val listState = rememberLazyListState()
    val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 묶음 제목 줄의 목록 위치. 묶음마다 제목 1줄 + 소리 줄 수.
    val headerIndexes = remember(groups) {
        groups.runningFold(0) { index, group -> index + 1 + group.ringtones.size }.dropLast(1)
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBase)
            // 아래에 깔린 S0이 눌리지 않게 막아요.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
            .statusBarsPadding(),
    ) {
        MorningTopBar(
            title = stringResource(R.string.edit_sound),
            onBack = onBack,
            backContentDescription = stringResource(R.string.edit_back),
        )
        GroupTabs(groups = groups, headerIndexes = headerIndexes, listState = listState)
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            // 피그마 S5(`1509:24849`): 목록은 좌우 여백 없이 Radio Row(좌우 24)가 끝까지 펴지고, 묶음 이름만 좌우 24예요.
            contentPadding = PaddingValues(
                // 피그마: 탭 줄 아래 8 + 목록 위 24.
                top = MorningDimens.space32,
                // 앱이 화면 끝까지 그려서, 아래 내비게이션 줄 높이만큼 더 띄워야 마지막 줄이 가려지지 않아요.
                bottom = MorningDimens.space32 + navBar,
            ),
        ) {
            groups.forEachIndexed { groupIndex, group ->
                item(key = "group-${group.key}") {
                    Text(
                        text = stringResource(SoundNames.ringtoneGroup(group.key)),
                        style = MorningTheme.typography.bodySmallStrong,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(
                            start = MorningDimens.space24,
                            end = MorningDimens.space24,
                            top = if (groupIndex == 0) 0.dp else MorningDimens.space40,
                        ),
                    )
                }
                group.ringtones.forEach { tone ->
                    item(key = tone.id) {
                        MorningRadioRow(
                            label = stringResource(SoundNames.ringtone(tone.id)),
                            selected = tone.id == selected,
                            playing = tone.id == playingId,
                            onClick = {
                                onSelect(tone.id)
                                if (tone.id == playingId) {
                                    // 듣는 줄을 다시 누르면 멈춰요(고른 값은 그대로).
                                    previewer.stop()
                                    playingId = null
                                } else {
                                    previewer.preview(tone.id, volumePercent)
                                    playingId = tone.id
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** 테두리선 버튼형 탭 줄. 누르면 그 묶음으로 스크롤하고, 지금 보이는 묶음의 탭이 켜져요. */
@Composable
internal fun GroupTabs(groups: List<RingtoneGroup>, headerIndexes: List<Int>, listState: LazyListState) {
    val colors = MorningTheme.colors
    val scope = rememberCoroutineScope()
    // 탭을 누른 묶음. 끝 쪽 묶음은 맨 위까지 못 올라가서, 손으로 넘기기 전까지는 누른 탭을 켜 둬요.
    var tapped by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { if (it is DragInteraction.Start) tapped = null }
    }
    val current by remember(headerIndexes) {
        derivedStateOf {
            val atBottom = !listState.canScrollForward && listState.canScrollBackward
            tapped ?: if (atBottom) {
                // 맨 아래에 닿으면 마지막 묶음 탭을 켜요.
                headerIndexes.lastIndex
            } else {
                headerIndexes.indexOfLast { it <= listState.firstVisibleItemIndex }.coerceAtLeast(0)
            }
        }
    }
    // 켜진 탭이 탭 줄 밖에 있으면 가로로 따라 옮겨 좌우 24 안에 보이게 해요(ISS-172).
    val tabScroll = rememberScrollState()
    val chipBounds = remember(groups) { arrayOfNulls<IntRange>(groups.size) }
    val edgePx = with(LocalDensity.current) { MorningDimens.space24.roundToPx() }
    val reduceMotion = MorningTheme.reduceMotion
    LaunchedEffect(current, tabScroll.viewportSize) {
        val chip = chipBounds.getOrNull(current) ?: return@LaunchedEffect
        val viewport = tabScroll.viewportSize
        if (viewport <= 0) return@LaunchedEffect
        // 탭 위치는 안쪽 여백 24 뒤에서 잰 값이라 스크롤 내용 기준으로 24를 더해요.
        val start = chip.first + edgePx
        val end = chip.last + edgePx
        val target = when {
            start - edgePx < tabScroll.value -> start - edgePx
            end + edgePx > tabScroll.value + viewport -> end + edgePx - viewport
            else -> return@LaunchedEffect
        }.coerceIn(0, tabScroll.maxValue)
        if (reduceMotion) tabScroll.scrollTo(target) else tabScroll.animateScrollTo(target)
    }
    // 피그마 S5-2 탭 줄(11-29 테두리선 버튼형): `Tab Chip` 높이 36, 사이 8, 좌우 24, 위아래 8, 아래 1 구분선(ISS-091).
    Column(Modifier.fillMaxWidth()) {
        MorningTabChipRow(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(tabScroll)
                .padding(horizontal = MorningDimens.space24, vertical = MorningDimens.space8),
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            groups.forEachIndexed { index, group ->
                MorningTabChip(
                    label = SoundNames.ringtoneGroupEmoji(group.key) + " " +
                        stringResource(SoundNames.ringtoneGroup(group.key)),
                    selected = index == current,
                    onClick = {
                        tapped = index
                        scope.launch { listState.animateScrollToItem(headerIndexes[index]) }
                    },
                    modifier = Modifier.onPlaced { coords ->
                        val left = coords.positionInParent().x.roundToInt()
                        chipBounds[index] = left..(left + coords.size.width)
                    },
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderDefault),
        )
    }
}

