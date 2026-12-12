package com.lumian.morningup.feature.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import com.lumian.morningup.core.alarm.SoundNames
import com.lumian.morningup.core.alarm.ring.RingtonePreviewer
import com.lumian.morningup.core.designsystem.component.MorningSettingsCard
import com.lumian.morningup.core.designsystem.component.MorningSoundRadioRow
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.model.RingtoneGroup
import com.lumian.morningup.core.model.Ringtones

/**
 * S5 알람음(카드형, 피그마 `1854:33294`, FB-09 B안, TSK-462). 위 묶음 탭 줄은 12-12 TSK-505에서 피그마대로 뺐어요.
 * 9묶음 46곡을 묶음마다 카드 하나에 담아요(TSK-505: 맨 위 '지금 고른 알람음' 카드는 뺐어요).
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
    val onRow: (String) -> Unit = { id ->
        onSelect(id)
        if (id == playingId) {
            // 듣는 줄을 다시 누르면 멈춰요(고른 값은 그대로).
            previewer.stop()
            playingId = null
        } else {
            previewer.preview(id, volumePercent)
            playingId = id
        }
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
        // 묶음 탭 줄은 12-12 TSK-505에서 뺌(피그마 S5 153:1884). 헤더 바로 아래 위 8에서 첫 카드가 시작돼요.
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            // 피그마 S5 카드형(`1854:33308`): 좌우 16, 위 8, 아래 32, 카드 사이 12.
            contentPadding = PaddingValues(
                start = MorningDimens.space16,
                end = MorningDimens.space16,
                top = MorningDimens.space8,
                // 앱이 화면 끝까지 그려서, 아래 내비게이션 줄 높이만큼 더 띄워야 마지막 카드가 가려지지 않아요.
                bottom = MorningDimens.space32 + navBar,
            ),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            groups.forEach { group ->
                item(key = "group-${group.key}") {
                    MorningSettingsCard(
                        title = stringResource(SoundNames.ringtoneGroup(group.key)),
                        shadow = false,
                    ) {
                        group.ringtones.forEach { tone ->
                            MorningSoundRadioRow(
                                label = stringResource(SoundNames.ringtone(tone.id)),
                                selected = tone.id == selected,
                                playing = tone.id == playingId,
                                onClick = { onRow(tone.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
