package com.lumian.morningup.feature.ring

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonSize
import com.lumian.morningup.core.designsystem.component.MorningPillButtonSize
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.FixedFontScale
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.ButtonTrick
import com.lumian.morningup.core.model.DayPart
import com.lumian.morningup.core.model.WeatherKind
import com.lumian.morningup.core.ui.AlarmBackgrounds
import com.lumian.morningup.core.ui.AlarmText
import com.lumian.morningup.core.ui.HomeSkyScene
import com.lumian.morningup.core.ui.HomeWeatherFrontLayer
import com.lumian.morningup.core.ui.rememberBackgroundPhoto
import com.lumian.morningup.core.ui.rememberSoftOvals
import java.time.LocalDate
import java.time.LocalTime

/** 피그마 W1 Wake Dialog 모서리, 위 여백, 버튼 줄 높이. 폭은 결정 249의 팝업 폭(좌우 24, 360 폭에서 312)을 따라요. */
private val WakeCardRadius = 28.dp
private val WakeCardTop = MorningDimens.space36
private val WakeTitleGap = MorningDimens.space10
private val WakeMessageGap = MorningDimens.space28
private val WakeButtonHeight = 56.dp
private val DividerHeight = 1.dp

/** W1 뒤 홈 하늘 높이(피그마 Home Sky 360x420). */
private val WakeSkyHeight = 420.dp

/**
 * 울림 화면 하늘(D0, W2의 피그마 `Ring Plain` `269:9011`). 아침은 `sky/2 → sky/5 → 바탕` 위에 빛 덩어리
 * (320x320, x20 y400, `sky/4` 80%, 흐림 60), 밤은 `sky/night-top → night-bottom`(빛 덩어리 0%)이에요(ISS-124).
 */
@Composable
fun RingSky(dayPart: DayPart, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val colors = MorningTheme.colors
    val soft = rememberSoftOvals()
    val brush = when (dayPart) {
        DayPart.Night -> Brush.verticalGradient(listOf(colors.skyNightTop, colors.skyNightBottom))
        DayPart.Morning -> Brush.verticalGradient(listOf(colors.sky2, colors.sky5, colors.backgroundBase))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush)
            .drawBehind {
                if (dayPart == DayPart.Morning) {
                    soft.draw(
                        this,
                        colors.sky4,
                        Offset(size.width * RING_GLOW_X / RING_W, size.height * RING_GLOW_Y / RING_H),
                        Size(size.width * RING_GLOW_SIZE / RING_W, size.width * RING_GLOW_SIZE / RING_W),
                        RingGlowBlur.toPx(),
                        RING_GLOW_ALPHA,
                    )
                }
            },
        content = content,
    )
}

/** 피그마 Ring Plain 칸(360x800)과 아침 빛 덩어리 자리. */
private const val RING_W = 360f
private const val RING_H = 800f
private const val RING_GLOW_X = 20f
private const val RING_GLOW_Y = 400f
private const val RING_GLOW_SIZE = 320f
private const val RING_GLOW_ALPHA = 0.8f
private val RingGlowBlur = 60.dp

/**
 * D0 알람 울림. 하늘, 날짜, 시각, 원형 버튼. 미루기를 켰고 횟수가 남았으면([snoozeMinutes]) 버튼 아래 작은 글자 버튼
 * 'n분 뒤 다시'가 있어요(결정 195, 시안 TSK-281). 미션이 없으면 버튼 글만 '알람 끄기'예요.
 * [onButtonCenter]는 미션 화면이 퍼져 나올 자리예요.
 */
@Composable
fun RingingScreen(
    date: LocalDate,
    time: LocalTime,
    dayPart: DayPart,
    hasMissions: Boolean,
    onMainButton: () -> Unit,
    modifier: Modifier = Modifier,
    background: String? = null,
    onButtonCenter: (Offset) -> Unit = {},
    trick: ButtonTrick? = null,
    trickKey: Any? = null,
    trickListener: TrickListener = TrickListener.None,
    trickRun: TrickRun? = null,
    snoozeMinutes: Int? = null,
    onSnooze: () -> Unit = {},
    releaseLock: ReleaseLock? = null,
) {
    // 울림 화면은 뷰모델이 울림 한 번 동안 들고 있는 [trickRun]을 줘요(화면을 껐다 켜도 이어져요, ISS-048).
    // 미리 해보기는 [trick]만 주고, [trickKey]가 바뀌면 처음부터 다시 걸려요.
    val local = remember(trickKey, trick) { trick?.let { TrickRun(it) } }
    val run = trickRun ?: local
    ChosenBackground(background, dayPart, modifier) {
        RingingContent(
            date, time, hasMissions, onMainButton, onButtonCenter, run, trickListener, snoozeMinutes, onSnooze,
            releaseLock,
        )
    }
}

/**
 * S8에서 고른 배경. 이름 있는 배경은 위아래 그라데이션, 내 사진은 꽉 채우고 글자가 읽히게 살짝 어둡게 덮어요.
 * 어두운 배경 위에서는 글자를 다크 모드 색으로 바꿔요. 고르지 않았거나 사진을 못 읽으면 기본 하늘이에요.
 */
@Composable
internal fun ChosenBackground(
    background: String?,
    dayPart: DayPart,
    modifier: Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val named = AlarmBackgrounds.find(background)
    val photo = if (AlarmBackgrounds.isPhoto(background)) rememberBackgroundPhoto(background) else null
    when {
        photo != null -> MorningTheme(darkTheme = true, reduceMotion = MorningTheme.reduceMotion) {
            Box(modifier.fillMaxSize()) {
                Image(photo, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = PHOTO_SCRIM)))
                content()
            }
        }
        named != null -> MorningTheme(darkTheme = !named.darkText, reduceMotion = MorningTheme.reduceMotion) {
            Box(
                modifier = modifier.fillMaxSize().background(Brush.verticalGradient(listOf(named.top, named.bottom))),
                content = content,
            )
        }
        else -> RingSky(dayPart, modifier, content)
    }
}

private const val PHOTO_SCRIM = 0.35f

@Composable
private fun BoxScope.RingingContent(
    date: LocalDate,
    time: LocalTime,
    hasMissions: Boolean,
    onMainButton: () -> Unit,
    onButtonCenter: (Offset) -> Unit,
    trickRun: TrickRun?,
    trickListener: TrickListener,
    snoozeMinutes: Int?,
    onSnooze: () -> Unit,
    releaseLock: ReleaseLock?,
) {
    val label = stringResource(if (hasMissions) R.string.ring_start_mission else R.string.ring_dismiss)
    // 지연 해제(FB-07): 정한 초 동안 큰 버튼만 잠가요. 미루기는 잠그지 않아요.
    val now = rememberLockNow(releaseLock)
    val lock = releaseLock?.takeIf { it.leftMillis(now) > 0 }
    val currentListener by rememberUpdatedState(trickListener)
    // 버튼 속이기 중에는 원래 자리를 비워 두고 위 층([TrickLayer])에서 그려요.
    // 미루기 버튼은 움직이는 버튼보다 위에 같은 자리로 한 번 더 그려서, 버튼이 지나가도 미루기가 눌려요(ISS-066).
    Box(
        Modifier
            .matchParentSize()
            .then(if (trickRun != null) Modifier.trickTouchWatch(trickRun) { currentListener } else Modifier),
    ) {
        RingColumn(date, time, showHeader = true, snoozeMinutes, snoozeActive = trickRun == null, onSnooze) {
            if (trickRun != null) {
                Spacer(Modifier.size(MorningPillButtonSize))
            } else if (lock != null) {
                LockedReleaseButton(lock, now, hasMissions)
            } else {
                MorningButton(
                    text = label,
                    onClick = onMainButton,
                    // ISS-072: 피그마 D0 확정은 208×60 알약이에요(옛 원형 112). 버튼 속이기 층도 같은 알약이에요(FB-17-2 A안).
                    size = MorningButtonSize.Pill,
                    haptic = MorningHaptic.Confirm,
                    modifier = Modifier.onGloballyPositioned { onButtonCenter(it.boundsInRoot().center) },
                )
            }
        }
        if (trickRun != null) {
            TrickLayer(trickRun, label, trickListener, lock?.let { TrickLock(it, now, hasMissions) }) { center ->
                onButtonCenter(center)
                onMainButton()
            }
            if (snoozeMinutes != null) {
                RingColumn(date, time, showHeader = false, snoozeMinutes, snoozeActive = true, onSnooze) {
                    Spacer(Modifier.size(MorningPillButtonSize))
                }
            }
        }
    }
}

/**
 * 날짜, 시각, 가운데 버튼, 미루기를 세로로. [showHeader]가 false면 날짜와 시각은 자리만 차지해요(투명).
 * [snoozeActive]가 false면 미루기도 자리만 차지하고 눌리지 않아요. 위 층에 같은 자리로 다시 그릴 때 써요.
 */
@Composable
private fun BoxScope.RingColumn(
    date: LocalDate,
    time: LocalTime,
    showHeader: Boolean,
    snoozeMinutes: Int?,
    snoozeActive: Boolean,
    onSnooze: () -> Unit,
    main: @Composable () -> Unit,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val resources = LocalContext.current.resources
    Column(
        // ISS-209: 피그마 D0 `402:11183`은 날짜, 시각, 버튼 묶음이 화면 가운데보다 40 위예요. 아래에 80을 두어 40 올려요.
        modifier = Modifier.align(Alignment.Center).systemBarsPadding().padding(bottom = RingColumnLift * 2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = if (showHeader) Modifier else Modifier.alpha(0f).clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = AlarmText.dateLong(resources, date), style = typography.bodySmall, color = colors.textBody)
            Spacer(Modifier.height(MorningDimens.space4))
            FixedFontScale {
                Text(
                    // 12시간제는 '오후 12:16'처럼 오전/오후를 시각과 같은 글자로 붙여요(design-system 12시간제 규칙, `254:8591`).
                    text = AlarmText.time(resources, time),
                    style = typography.displayLarge12h,
                    color = colors.textPrimary,
                )
            }
        }
        // ISS-205: 피그마 D0 `402:11183`, `1218:21439`는 시각 칸 아래 24에 큰 버튼이에요.
        Spacer(Modifier.height(MorningDimens.space24))
        main()
        // 미루기 버튼은 '움직이는 버튼' 중에도 제자리예요(`docs/plan-11-snooze.md` 2절).
        if (snoozeMinutes != null) SnoozeButton(snoozeMinutes, snoozeActive, onSnooze)
    }
}

/** 울림 묶음을 화면 가운데에서 올리는 거리(ISS-209). */
private val RingColumnLift = MorningDimens.space40

/** 테스트에서 D0 미루기 버튼을 찾는 이름표. */
const val SNOOZE_BUTTON_TAG = "ringSnooze"

/**
 * '미션 시작' 아래 12의 미루기 알약 'n분 뒤 다시'(피그마 D0 `Button/스누즈` `1578:12707`, 밤 `1578:12710`, ISS-119).
 * 208×60, 모서리 `radius/full`, 칠 `button/snooze-bg`(밤 `button/snooze-bg-night`), 글 `Title/Medium`
 * `text/primary`(밤 `text/on-sky`). 밤 하늘과 어두운 배경은 다크 테마라 그 칠을 써요.
 */
@Composable
private fun SnoozeButton(minutes: Int, active: Boolean, onClick: () -> Unit) {
    val colors = MorningTheme.colors
    Spacer(Modifier.height(MorningDimens.space12))
    Box(
        modifier = if (active) {
            Modifier
                .testTag(SNOOZE_BUTTON_TAG)
                .size(SnoozeWidth, SnoozeHeight)
                .clip(CircleShape)
                .background(if (colors.isDark) MorningFixedColors.SnoozeBgNight else MorningFixedColors.SnoozeBg)
                .morningClickable(haptic = MorningHaptic.Press, onClick = onClick)
        } else {
            Modifier.size(SnoozeWidth, SnoozeHeight).alpha(0f).clearAndSetSemantics {}
        }.padding(horizontal = MorningDimens.space16),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.ring_snooze, minutes),
            style = MorningTheme.typography.titleMedium,
            color = if (colors.isDark) colors.textOnSky else colors.textPrimary,
        )
    }
}

private val SnoozeWidth = 208.dp
private val SnoozeHeight = 60.dp

/**
 * W1 해제 완료. 홈 하늘 위에 딤을 깔고 가운데 카드(인사, 한마디, '확인').
 * 피그마는 홈(`Home Sky` + `Home Weather Front`, `269:9568` 아침 비, `269:9938` 밤 맑음 등) 위에 딤이에요.
 * 잠금 화면 위 액티비티라 알람 목록은 없이 홈과 같은 하늘과 날씨만 깔아요(ISS-125). [time]이 없으면 지금 시각이에요.
 */
@Composable
fun WakeUpScreen(
    dayPart: DayPart,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    weather: WeatherKind? = null,
    time: LocalTime? = null,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val morning = dayPart == DayPart.Morning
    val shape = RoundedCornerShape(WakeCardRadius)
    val skyTime = time ?: remember { LocalTime.now() }
    Box(modifier.fillMaxSize().background(colors.backgroundBase)) {
        HomeSkyScene(time = skyTime, height = WakeSkyHeight, weather = weather)
        HomeWeatherFrontLayer(time = skyTime, weather = weather)
        Box(
            Modifier
                .fillMaxSize()
                .background(if (morning) MorningFixedColors.WakeDimMorning else MorningFixedColors.WakeDimNight),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = MorningDimens.dialogScreenMargin)
                .widthIn(min = MorningDimens.dialogMinWidth, max = MorningDimens.dialogMaxWidth)
                .fillMaxWidth()
                .morningShadow(MorningShadows.float, shape)
                .background(colors.backgroundElevated, shape),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(WakeCardTop))
            Text(
                text = stringResource(
                    if (morning) R.string.ring_wake_up_title_morning else R.string.ring_wake_up_title_night,
                ),
                style = typography.headlineLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(WakeTitleGap))
            Text(
                text = stringResource(wakeUpMessage(morning, weather)),
                style = typography.bodyMedium,
                color = colors.textBody,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = MorningDimens.space24),
            )
            Spacer(Modifier.height(WakeMessageGap))
            Box(Modifier.fillMaxWidth().height(DividerHeight).background(colors.borderDivider))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WakeButtonHeight)
                    .morningClickable(haptic = MorningHaptic.Press, onClick = onConfirm),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.ring_wake_up_ok),
                    style = typography.titleMedium,
                    color = colors.primaryText,
                )
            }
        }
    }
}

/** W1 한마디. 날씨를 알면 날씨 한마디, 모르면(위치 동의 없음, 못 불러옴, 꺼 둠) 짧은 인사예요. */
private fun wakeUpMessage(morning: Boolean, weather: WeatherKind?): Int = when (weather) {
    WeatherKind.Rain -> R.string.ring_wake_up_weather_rain
    WeatherKind.Snow -> R.string.ring_wake_up_weather_snow
    WeatherKind.Clear -> R.string.ring_wake_up_weather_clear
    null -> if (morning) R.string.ring_wake_up_message_morning else R.string.ring_wake_up_message_night
}

/**
 * W2 '깨어 있나요?', W3 '정말 깼어요?', W4 재확인 해제(결정 145 9-1). 남은 시간을 크게 보여 주고, 가로 알약
 * `Hold Bar`를 10초 동안 꾹 누르면([HoldBar]) 끝나요. 일찍 떼면 바가 비워질 뿐 안내 글은 바뀌지 않아요.
 * - [remainingMillis]가 null이면(W3를 기다리는 중에 미리 연 경우) 시계를 숨겨요.
 * - [confirmed]면 버튼 없이 '확인했어요'만 보여요. W2는 한 번 더 확인이 켜져 있으면 [nextAskMinutes]분 뒤 다시
 *   묻는다고 한 줄 더 적어요.
 */
@Composable
fun WakeCheckScreen(
    dayPart: DayPart,
    remainingMillis: Long?,
    confirmed: Boolean,
    onAwake: () -> Unit,
    modifier: Modifier = Modifier,
    recheck: Boolean = false,
    nextAskMinutes: Int? = null,
    ask: AskCount? = null,
    multiDone: MultiDone? = null,
    release: Boolean = false,
) {
    RingSky(dayPart, modifier) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                // 피그마 W2 `1455:34367`, W4 `1218:21461`: 묶음 가운데가 내용 칸 가운데보다 68 위(ISS-220).
                .offset(y = if (confirmed) 0.dp else -AskingLift)
                .systemBarsPadding()
                .padding(horizontal = MorningDimens.space24),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (confirmed) {
                CheckDone(nextAskMinutes, multiDone)
            } else {
                CheckAsking(remainingMillis, onAwake, ask.takeIf { recheck && !release }, release)
            }
        }
        // W4도 X 닫기가 없어요(11-27 피드백 4로 피그마에서 지움, ISS-158). 뒤로 가기만 기다림을 이어 가요.
    }
}

/**
 * 묻는 중 묶음을 내용 칸 가운데보다 올리는 양. 피그마 W2, W4 묶음 가운데 358, 내용 칸(상태 표시줄 아래 52~800) 가운데 426이라
 * 68 위예요(ISS-220. ISS-159 때는 화면 800의 가운데 400으로 재서 42였어요. D0도 같은 기준으로 40).
 */
private val AskingLift = MorningDimens.space40 + MorningDimens.space28

/**
 * 묻는 중 화면(피그마 W2 `1455:34367`, W3 `1044:12510`, W4 `1218:21461`).
 * - W2, W3: 남은 시간 시계 아래 40에 `Hold Bar` '10초간 눌러 주세요'(누르는 동안 남은 초 숫자). 제목과 안내 글은 없어요(TSK-406, 419).
 *   실험실 여러 번 묻기면 시계 위에 '3번 중 2번째'를 둬요(피그마에 없는 실험실 줄).
 * - W4([release]): 두 줄 제목 '일어나셨죠? / 10초간 버튼을 눌러 주세요' 아래 40에 `Hold Bar` '일어났어요'(TSK-407).
 */
@Composable
private fun CheckAsking(
    remainingMillis: Long?,
    onAwake: () -> Unit,
    ask: AskCount?,
    release: Boolean = false,
) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    val resources = LocalContext.current.resources
    if (release) {
        Text(
            text = stringResource(R.string.ring_release_title),
            style = typography.headlineLarge,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
    } else {
        if (ask != null) {
            Text(
                text = if (ask.isLast) {
                    stringResource(R.string.ring_multi_last)
                } else {
                    stringResource(R.string.ring_multi_count, ask.total, ask.number)
                },
                style = typography.bodySmallStrong,
                color = colors.textBody,
            )
            Spacer(Modifier.height(MorningDimens.space8))
        }
        if (remainingMillis != null) {
            FixedFontScale {
                Text(
                    text = AlarmText.countdown(resources, remainingMillis),
                    style = typography.displayLarge12h,
                    color = colors.textPrimary,
                )
            }
        }
    }
    Spacer(Modifier.height(MorningDimens.space40))
    HoldBar(
        label = stringResource(if (release) R.string.ring_wake_check_awake else R.string.ring_hold_guide),
        onComplete = onAwake,
        // W2, W3: 누르는 순간부터 10, 9, 8... (FB-22). W4 '일어났어요'는 그대로예요.
        countdown = !release,
    )
}

@Composable
private fun CheckDone(nextAskMinutes: Int?, multiDone: MultiDone?) {
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    Text(
        text = stringResource(R.string.ring_wake_check_done),
        style = typography.headlineLarge,
        color = colors.textPrimary,
    )
    val next = when (multiDone) {
        MultiDone.More -> stringResource(R.string.ring_multi_next)
        MultiDone.Last -> stringResource(R.string.ring_multi_all_done)
        null -> nextAskMinutes?.let { stringResource(R.string.ring_wake_check_next, it) }
    }
    if (next != null) {
        Spacer(Modifier.height(MorningDimens.space8))
        Text(
            text = next,
            style = typography.bodyMedium,
            color = colors.textBody,
            textAlign = TextAlign.Center,
        )
    }
}


/** 여러 번 묻기에서 지금 묻는 확인이 몇 번째인지([number]는 1부터). */
data class AskCount(val number: Int, val total: Int) {
    val isLast: Boolean get() = number >= total
}

/** 여러 번 묻기에서 '깼어요'를 마친 뒤 글. [More]는 '조금 뒤 한 번 더 물어볼게요', [Last]는 '오늘 확인을 다 마쳤어요'. */
enum class MultiDone { More, Last }
