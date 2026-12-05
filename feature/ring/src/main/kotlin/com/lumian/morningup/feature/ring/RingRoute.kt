package com.lumian.morningup.feature.ring

import com.lumian.morningup.core.designsystem.theme.LocalThemeMode
import com.lumian.morningup.core.designsystem.theme.ThemeMode
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.alarm.ring.RingScreen
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.DayPart
import kotlin.math.hypot
import kotlinx.coroutines.delay

/** W2, W3 '깼어요' 뒤 '확인했어요'를 보여 주고 닫기까지. */
private const val AWAKE_CLOSE_DELAY_MILLIS = 1_500L

/** W2, W3 남은 시간 다시 그리는 간격. */
private const val COUNTDOWN_FRAME_MILLIS = 200L

/**
 * 울림 화면 묶음(D0, M, W1, W2, W3). 잠금 화면 위 액티비티(:app의 RingActivity)가 이것 하나만 그려요.
 * - 미션 화면은 [missionContent] 자리에 :app이 `:feature:mission`을 꽂아요(feature끼리 직접 부르지 않아요).
 *   M5 미션 포기(결정 171)도 [escapeContent] 자리에 같은 식으로 꽂아요.
 * - D0에서 미션으로 넘어갈 때 버튼 자리에서 원형으로 퍼지며 열려요. '애니메이션 줄이기'면 페이드예요.
 * - 보여 줄 화면이 없어지면 [onClose]를 불러요. [canClose]가 false면(저장된 울림을 읽는 중) 기다려요.
 * - W1 '확인'은 [onWakeUpConfirmed]로 알려요(잠겨 있었으면 닫고, 풀려 있었으면 홈으로 가는 일은 액티비티 몫).
 * - W4 재확인 해제(TSK-266)를 마치면 [onReleased]로 알려요(홈으로 가 토스트를 띄우는 일은 액티비티 몫).
 * - [systemBars]는 상태 표시줄, 내비게이션 줄 아이콘 색을 맞추는 자리예요. 바탕이 어두우면(밤, 다크 화면 모드, 미션) true로
 *   불러 흰 아이콘이 되게 해요(ISS-047).
 */
@Composable
fun RingRoute(
    canClose: Boolean,
    onClose: () -> Unit,
    onWakeUpConfirmed: () -> Unit,
    missionContent: @Composable (index: Int) -> Unit,
    viewModel: RingViewModel = hiltViewModel(),
    escapeContent: @Composable () -> Unit = {},
    systemBars: @Composable (dark: Boolean) -> Unit = {},
    onReleased: () -> Unit = {},
) {
    val ringState by viewModel.uiState.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val state = ringState.copy(weather = weather)
    // '깼어요'를 마친 화면(W2나 W3)과 그때 정해진 W3까지 남은 분. 닫히는 동안 '확인했어요'를 보여 줘요.
    var confirmedOn by remember { mutableStateOf<RingScreen?>(null) }
    var doneNextAsk by remember { mutableStateOf<Int?>(null) }
    var doneMulti by remember { mutableStateOf<MultiDone?>(null) }
    // 버튼 속이기: 울림 한 번(trickKey)에 한 번만 접근성을 보고 기록해요. 화면이 다시 그려져도 같은 것을 받아요.
    val trickRun = remember(state.trickKey, state.trick) { viewModel.trickFor(state) }
    val trickListener = remember(state.trickKey, state.alarmId) { viewModel.trickListener(state) }
    // 지연 해제(FB-07): 울림 한 번(trickKey)마다 잠금 시작 시각을 한 번 정해요. 미루기 뒤에는 새로 기다려요.
    val releaseLock = remember(state.trickKey, state.releaseDelaySeconds) { viewModel.releaseLockFor(state) }
    // 닫히는 동안(W1 확인 뒤, W2, W3 체크 뒤)에도 마지막 화면을 그대로 그려요.
    val last = remember { LastScreen() }
    if (state.screen != RingScreen.None) last.screen = state.screen
    val lastShown = last.screen
    LaunchedEffect(state.screen) {
        if (!state.screen.isCheck && state.screen != RingScreen.None) confirmedOn = null
    }

    val confirmWakeUp = {
        viewModel.onWakeUpClosed()
        onWakeUpConfirmed()
    }
    // 울리는 동안 뒤로 가기로 빠져나가지 못해요. W1만 '확인'과 같게 닫아요.
    BackHandler(enabled = true) {
        if (state.screen == RingScreen.WakeUp) confirmWakeUp()
        // W4는 뒤로도 X와 같이 닫아요. 기다림은 그대로예요.
        if (state.screen == RingScreen.Release) viewModel.onReleaseClosed()
    }
    LaunchedEffect(state.screen, canClose) {
        if (state.screen == RingScreen.None && canClose) {
            if (last.screen.isCheck) delay(AWAKE_CLOSE_DELAY_MILLIS)
            onClose()
        }
    }

    // 디버그 빌드에서 고른 화면 모드(TSK-166)가 있으면 하늘과 테마가 그걸 따라요.
    val dayPart = when (LocalThemeMode.current) {
        // 시각 따라 바꾸기는 DayPart.FOLLOW_CLOCK으로 껐어요(TSK-463, 지금은 늘 아침 하늘과 라이트).
        ThemeMode.Auto -> DayPart.forTheme(state.dayPart)
        ThemeMode.Light -> DayPart.Morning
        ThemeMode.Dark -> DayPart.Night
    }
    val night = dayPart == DayPart.Night
    systemBars(night || lastShown is RingScreen.Mission || lastShown == RingScreen.Escape)
    MorningTheme(darkTheme = night, reduceMotion = MorningTheme.reduceMotion) {
        RingContent(
            state = state.copy(dayPart = dayPart),
            shown = lastShown,
            confirmedOn = confirmedOn,
            doneNextAsk = doneNextAsk,
            doneMulti = doneMulti,
            trickRun = trickRun,
            trickListener = trickListener,
            releaseLock = releaseLock,
            nowMillis = viewModel::nowMillis,
            onMainButton = viewModel::onMainButton,
            onSnooze = viewModel::onSnooze,
            onWakeUpConfirmed = confirmWakeUp,
            onAwake = {
                if (lastShown == RingScreen.Release) {
                    viewModel.onRelease(onReleased)
                } else {
                    confirmedOn = lastShown
                    doneMulti = multiDoneNow(state.ask)
                    if (lastShown == RingScreen.Recheck) {
                        doneNextAsk = null
                        viewModel.onRecheckDone()
                    } else {
                        doneNextAsk = state.nextAskMinutes
                        viewModel.onAwake()
                    }
                }
            },
            missionContent = missionContent,
            escapeContent = escapeContent,
        )
    }
}

private class LastScreen(var screen: RingScreen = RingScreen.None)

/** W3 끝 글. W3를 여러 번 묻지 않으면 null이에요(결정 176). */
private fun multiDoneNow(ask: AskCount?): MultiDone? = ask?.let { if (it.isLast) MultiDone.Last else MultiDone.More }

private val RingScreen.isCheck get() = this == RingScreen.WakeCheck || this == RingScreen.Recheck

@Composable
private fun RingContent(
    state: RingUiState,
    shown: RingScreen,
    confirmedOn: RingScreen?,
    doneNextAsk: Int?,
    doneMulti: MultiDone?,
    trickRun: TrickRun?,
    trickListener: TrickListener,
    releaseLock: ReleaseLock?,
    nowMillis: () -> Long,
    onMainButton: () -> Unit,
    onSnooze: () -> Unit,
    onWakeUpConfirmed: () -> Unit,
    onAwake: () -> Unit,
    missionContent: @Composable (index: Int) -> Unit,
    escapeContent: @Composable () -> Unit,
) {
    var buttonCenter by remember { mutableStateOf<Offset?>(null) }
    val ringing = @Composable { live: Boolean ->
        RingingScreen(
            date = state.date,
            time = state.time,
            dayPart = state.dayPart,
            hasMissions = state.hasMissions,
            // 울림 화면 배경은 고르지 않고 늘 시간대 하늘 Ring Plain이에요(결정 97). 예전에 고른 배경도 무시해요.
            background = Alarm.BACKGROUND_PLAIN,
            onMainButton = onMainButton,
            onButtonCenter = { buttonCenter = it },
            // 미션 화면이 퍼지는 동안 아래 깔린 울림 화면에는 걸지 않아요.
            trickRun = trickRun.takeIf { live },
            trickListener = trickListener,
            releaseLock = releaseLock.takeIf { live },
            snoozeMinutes = state.snoozeMinutes.takeIf { live },
            onSnooze = onSnooze,
        )
    }
    when (shown) {
        RingScreen.None, RingScreen.Ringing -> ringing(true)
        is RingScreen.Mission -> MissionReveal(center = buttonCenter, under = { ringing(false) }) {
            // 미션 순서가 바뀌어도 같은 자리를 유지해요(미션 사이 넘어가기는 미션 화면이 그려요).
            missionContent(shown.index)
        }
        RingScreen.Escape -> escapeContent()
        RingScreen.WakeUp -> WakeUpScreen(
            dayPart = state.dayPart,
            onConfirm = onWakeUpConfirmed,
            weather = state.weather,
        )
        // W4(재확인 해제)도 W2, W3와 같은 자리에서 그려요. 누르는 중에 기다림이 끝나 W2, W3로 바뀌어도
        // 같은 버튼이 남아 누르던 시간을 이어 세요(TSK-266).
        RingScreen.WakeCheck, RingScreen.Recheck, RingScreen.Release -> {
            val confirmed = confirmedOn == shown
            val endsAt = state.checkEndsAt
            var remaining by remember { mutableStateOf(endsAt?.minus(nowMillis())) }
            LaunchedEffect(endsAt, confirmed) {
                remaining = endsAt?.let { (it - nowMillis()).coerceAtLeast(0) }
                while (endsAt != null && !confirmed) {
                    remaining = (endsAt - nowMillis()).coerceAtLeast(0)
                    delay(COUNTDOWN_FRAME_MILLIS)
                }
            }
            WakeCheckScreen(
                dayPart = state.dayPart,
                remainingMillis = remaining,
                confirmed = confirmed,
                onAwake = onAwake,
                recheck = shown == RingScreen.Recheck,
                nextAskMinutes = doneNextAsk,
                ask = state.ask,
                multiDone = doneMulti,
                release = shown == RingScreen.Release,
            )
        }
    }
}

/**
 * D0 버튼 자리에서 원형으로 퍼지며 미션 화면이 열려요(`spatialSlow`). 버튼 자리를 모르면(앱이 미션 중에 다시 뜬 경우)
 * 가운데에서 퍼져요. '애니메이션 줄이기'면 짧은 페이드예요.
 */
@Composable
private fun MissionReveal(center: Offset?, under: @Composable () -> Unit, content: @Composable () -> Unit) {
    val reduceMotion = MorningTheme.reduceMotion
    val progress = remember { Animatable(if (center == null) 1f else 0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, MorningMotion.spatial(MorningMotion.SpatialSlow, reduceMotion))
    }
    val revealing = progress.value < 1f
    Box(Modifier.fillMaxSize()) {
        if (revealing) under()
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = progress.value.coerceIn(0f, 1f)
                    if (reduceMotion) {
                        alpha = p
                    } else if (p < 1f) {
                        val origin = center ?: Offset(size.width / 2, size.height / 2)
                        clip = true
                        shape = CircleRevealShape(origin, p * farthestCorner(origin, size))
                    }
                },
        ) { content() }
    }
}

/** [origin]에서 가장 먼 모서리까지 거리. 이 반지름이면 화면을 다 덮어요. */
private fun farthestCorner(origin: Offset, size: Size): Float = maxOf(
    hypot(origin.x, origin.y),
    hypot(size.width - origin.x, origin.y),
    hypot(origin.x, size.height - origin.y),
    hypot(size.width - origin.x, size.height - origin.y),
)

private class CircleRevealShape(private val origin: Offset, private val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply { addOval(Rect(origin, radius)) })
}
