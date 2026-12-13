package com.lumian.morningup.feature.home

import android.content.res.Resources
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.AlarmClock
import com.composables.icons.lucide.AlarmClockMinus
import com.composables.icons.lucide.AlarmClockOff
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.EllipsisVertical
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Trash2
import com.lumian.morningup.core.designsystem.component.MorningBottomNavHeight
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonSize
import com.lumian.morningup.core.designsystem.component.MorningIconButton
import com.lumian.morningup.core.designsystem.component.MorningMessageHost
import com.lumian.morningup.core.designsystem.component.MorningSelectMark
import com.lumian.morningup.core.designsystem.component.MorningSnackbar
import com.lumian.morningup.core.designsystem.component.MorningToast
import com.lumian.morningup.core.designsystem.component.MorningToggle
import com.lumian.morningup.core.designsystem.component.RollingText
import com.lumian.morningup.core.designsystem.motion.MorningHaptic
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.motion.perform
import com.lumian.morningup.core.designsystem.motion.pressScale
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.LocalMorningColors
import com.lumian.morningup.core.designsystem.theme.lightMorningColors
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.Alarm
import com.lumian.morningup.core.ui.AlarmText
import com.lumian.morningup.core.ui.WeekStart
import com.lumian.morningup.core.ui.alarmResources
import java.time.DayOfWeek
import java.time.LocalTime
import kotlinx.coroutines.delay

/** 하늘 자리 높이(Home Sky 360x420). */
private val SkyHeight = 420.dp

/** 꺼진 카드의 시각과 요일 투명도. */
private const val OFF_ALPHA = 0.45f

/** 토스트가 머무는 시간, 스낵바가 머무는 시간. */
private const val TOAST_MILLIS = 2_500L
private const val SNACKBAR_MILLIS = 4_000L

/**
 * 알람 탭 홈. [savedAlarmId]는 편집 화면에서 저장하고 돌아왔을 때 앱이 넘겨줘요(H6 토스트).
 * [onOpenEdit]은 null이면 새 알람, 아니면 그 알람의 편집 화면을 열어요.
 */
@Composable
fun HomeRoute(
    onOpenEdit: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    savedAlarmId: Long? = null,
    onSavedAlarmShown: () -> Unit = {},
    banner: (@Composable () -> Unit)? = null,
    onSelectingChange: (Boolean) -> Unit = {},
    savedChecksStopped: Boolean = false,
    savedRestReleased: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        viewModel.refreshWeather()
        onPauseOrDispose {}
    }
    LaunchedEffect(state.selecting) { onSelectingChange(state.selecting) }
    BackHandler(enabled = state.selecting, onBack = viewModel::endSelection)
    LaunchedEffect(savedAlarmId) {
        if (savedAlarmId != null) {
            viewModel.onAlarmSaved(savedAlarmId, savedChecksStopped, savedRestReleased)
            onSavedAlarmShown()
        }
    }
    HomeScreen(
        state = state,
        onAdd = { onOpenEdit(null) },
        onOpen = { onOpenEdit(it.id) },
        onToggle = viewModel::setEnabled,
        onLongPress = { viewModel.startSelection(it) },
        onUndo = viewModel::undoDelete,
        onDismissMessage = viewModel::dismissMessage,
        modifier = modifier,
        banner = withStatusBanner(status, viewModel::openRelease, viewModel::openRest, banner),
        extra = HomeExtraActions(
            onRestOnce = viewModel::restOnce,
            onAllOff = viewModel::turnAllOff,
            onAllOn = viewModel::turnAllOn,
            onStartSelection = { viewModel.startSelection() },
            onToggleSelected = viewModel::toggleSelected,
            onSelectAll = viewModel::toggleSelectAll,
            onEndSelection = viewModel::endSelection,
            onTurnOnSelected = viewModel::turnOnSelected,
            onTurnOffSelected = viewModel::turnOffSelected,
            onRestSelected = viewModel::restSelected,
            onCopySelected = viewModel::copySelected,
            onDeleteSelected = viewModel::deleteSelected,
        ),
    )
}

/** H3 더보기와 선택 모드, H8 이번만 쉬기 콜백. */
data class HomeExtraActions(
    val onRestOnce: (Alarm) -> Unit = {},
    val onAllOff: () -> Unit = {},
    val onAllOn: () -> Unit = {},
    val onStartSelection: () -> Unit = {},
    val onToggleSelected: (Alarm) -> Unit = {},
    val onSelectAll: () -> Unit = {},
    val onEndSelection: () -> Unit = {},
    val onTurnOnSelected: () -> Unit = {},
    val onTurnOffSelected: () -> Unit = {},
    val onRestSelected: () -> Unit = {},
    val onCopySelected: () -> Unit = {},
    val onDeleteSelected: () -> Unit = {},
)

/** H0 홈, H1 빈 홈, H3 더보기와 선택 모드, H5 삭제 확인, H6 저장 토스트, H7 삭제 스낵바, H8 이번만 쉬기. */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onAdd: () -> Unit,
    onOpen: (Alarm) -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
    onLongPress: (Alarm) -> Unit,
    onUndo: () -> Unit,
    onDismissMessage: (HomeMessage) -> Unit,
    modifier: Modifier = Modifier,
    banner: (@Composable () -> Unit)? = null,
    extra: HomeExtraActions = HomeExtraActions(),
) {
    val navReserve = MorningBottomNavHeight + MorningDimens.space16
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MorningTheme.colors.backgroundBase),
    ) {
        val listState = rememberLazyListState()
        // ISS-147(피그마 H9 `1112:14138`): 목록을 올리면 하늘도 같이 올라가요. 머리가 다 지나가면 하늘 높이만큼 올려 숨겨요.
        HomeSky(
            time = state.time ?: DEFAULT_SKY_TIME,
            height = SkyHeight,
            weather = state.weather,
            modifier = Modifier.graphicsLayer {
                val sky = SkyHeight.toPx()
                val scrolled = if (state.alarms.isEmpty()) {
                    0f
                } else if (listState.firstVisibleItemIndex > 0) {
                    sky
                } else {
                    listState.firstVisibleItemScrollOffset.toFloat()
                }
                translationY = -scrolled.coerceIn(0f, sky)
            },
        )
        if (!state.loading) {
            if (state.alarms.isEmpty()) {
                EmptyHome(state = state, onAdd = onAdd, bottomReserve = navReserve, banner = banner)
            } else {
                AlarmList(
                    state = state,
                    onAdd = onAdd,
                    onOpen = onOpen,
                    onToggle = onToggle,
                    onLongPress = onLongPress,
                    extra = extra,
                    bottomReserve = navReserve,
                    banner = banner.takeUnless { state.selecting },
                    listState = listState,
                )
            }
        }
        // 카드 앞으로 떨어지는 굵은 비, 큰 눈송이. 하단 메뉴와 안내 글보다는 아래 층이에요.
        HomeWeatherFront(time = state.time ?: DEFAULT_SKY_TIME, weather = state.weather)
        Messages(
            message = state.message,
            onUndo = onUndo,
            onDismiss = onDismissMessage,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                // 설정 아이콘 위 '확인 필요' 말풍선은 12-05에 없앴어요. 그만큼 더 올리던 것도 뺐어요.
                .padding(bottom = navReserve + MorningDimens.space12)
                .padding(horizontal = MorningDimens.layoutScreenMargin),
        )
        if (state.selecting) {
            SelectionBar(
                state = state,
                extra = extra,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = MorningDimens.space20,
                        end = MorningDimens.space20,
                        bottom = MorningDimens.space24,
                    ),
            )
        }
    }
}

/** 홈 목록 맨 위에서 카드가 흐려지며 사라지는 높이(ISS-046, 피그마 H9 목록 올림). */
private val ListTopFade = 24.dp

/**
 * 맨 위 [height]만큼 내용이 투명→불투명으로 흐려지게 알파 마스크를 씌워요(배경색 띠가 아니에요).
 * 맨 위에 있을 때는 머리 글이 흐려지지 않게, 올린 만큼(최대 [height]) 서서히 생겨요.
 */
private fun Modifier.topFade(state: LazyListState, height: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val full = height.toPx()
        val scrolled = if (state.firstVisibleItemIndex > 0) full else state.firstVisibleItemScrollOffset.toFloat()
        val fade = scrolled.coerceIn(0f, full)
        if (fade <= 0f) return@drawWithContent
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = fade),
            size = Size(size.width, fade),
            blendMode = BlendMode.DstIn,
        )
    }

/**
 * 하늘 위 글자와 아이콘 색. 라이트 화면은 밝은 한낮 하늘이라(TSK-489) 밝은 모드 색으로 그려요(ISS-196).
 * 다크 화면은 밤 하늘이라(결정 277) 다크 모드 색 그대로예요(피그마 H2-10 / Dark: `text/primary`, `text/secondary` 다크 값).
 * 하늘 위에 뜨는 판(배너, 메뉴)은 감싸지 않아 모드를 그대로 따라요.
 */
@Composable
private fun OnSky(content: @Composable () -> Unit) {
    if (MorningTheme.colors.isDark) {
        content()
        return
    }
    val light = remember { lightMorningColors() }
    CompositionLocalProvider(LocalMorningColors provides light, content = content)
}

/** 시각을 아직 모를 때(처음 그리는 순간) 하늘. */
private val DEFAULT_SKY_TIME: LocalTime = LocalTime.of(7, 0)

@Composable
private fun Header(
    headline: String,
    subline: String,
    modifier: Modifier = Modifier,
    banner: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    if (banner != null) {
        // H2: 배너가 있으면 상태 표시줄 아래 배너, 그 아래 20 띄우고 다음 알람 문구(Next Alarm Header Banner 형).
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = MorningDimens.layoutScreenMargin,
                    end = MorningDimens.layoutScreenMargin,
                    // ISS-217: 피그마 H2-1, H2-12 `1538:12793`은 상태 표시줄(52) 아래 8(y 60)에 띠예요.
                    top = MorningDimens.space8,
                ),
        ) { banner() }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (banner == null) Modifier.statusBarsPadding() else Modifier)
            .padding(
                top = if (banner == null) MorningDimens.layoutHeaderTop else MorningDimens.space20,
                // 피그마 Next Alarm Header Type=Banner(`285:7041`)는 아래 25, Default는 32예요(ISS-130).
                bottom = if (banner == null) MorningDimens.space32 else BannerHeaderBottom,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 결정 157: 다음 알람이 있으면 문구와 날짜 줄을 한 덩어리로 눌러 그 알람 편집(S0)을 열어요. 표시는 눌림 효과만.
        val editLabel = stringResource(R.string.home_next_edit)
        Column(
            modifier = if (onClick == null) {
                Modifier
            } else {
                Modifier
                    .morningClickable(onClick = onClick)
                    .semantics {
                        onClick(label = editLabel) {
                            onClick()
                            true
                        }
                    }
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnSky {
                val sky = MorningTheme.colors
                RollingText(text = headline, style = MorningTheme.typography.headlineLarge, color = sky.textPrimary)
                Spacer(Modifier.height(MorningDimens.space8))
                Text(text = subline, style = MorningTheme.typography.bodySmall, color = sky.textSecondary)
            }
        }
    }
}

@Composable
private fun headerTexts(state: HomeUiState): Pair<String, String> {
    val res = alarmResources()
    val next = state.next
    return if (next != null) {
        stringResource(R.string.home_next_headline, AlarmText.until(res, next.until)) to
            stringResource(
                R.string.home_next_subline,
                AlarmText.date(res, next.at.toLocalDate()),
                AlarmText.time(res, next.at.toLocalTime()),
            )
    } else if (state.alarms.isNotEmpty()) {
        // H8-4(피그마 `269:9013`, ISS-144): 알람은 있는데 모두 꺼졌으면 빈 홈과 다른 문구, 아래 줄은 오늘 날짜와 지금 시각.
        val today = state.today
        val now = state.time
        stringResource(R.string.home_all_off_headline) to when {
            today != null && now != null ->
                stringResource(R.string.home_next_subline, AlarmText.date(res, today), AlarmText.time(res, now))
            today != null -> AlarmText.date(res, today)
            else -> ""
        }
    } else {
        stringResource(R.string.home_empty_headline) to (state.today?.let { AlarmText.date(res, it) }.orEmpty())
    }
}

@Composable
private fun AlarmList(
    state: HomeUiState,
    onAdd: () -> Unit,
    onOpen: (Alarm) -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
    onLongPress: (Alarm) -> Unit,
    extra: HomeExtraActions,
    bottomReserve: Dp,
    banner: (@Composable () -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
) {
    val (headline, subline) = headerTexts(state)
    val reduceMotion = MorningTheme.reduceMotion
    val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        state = listState,
        // ISS-046: 목록은 상태 표시줄 바로 아래에서 잘려 시계, 아이콘과 겹치지 않아요(띠는 깔지 않음).
        // 안쪽 머리의 statusBarsPadding은 여기서 먹어서 0이 돼요. 잘리는 맨 위 24dp는 카드가 투명하게 흐려져요.
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .topFade(listState, ListTopFade),
        contentPadding = PaddingValues(bottom = navBar + bottomReserve + MorningDimens.space16),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.layoutCardGap),
    ) {
        val selection = state.selection
        if (selection == null) {
            val next = state.next
            item(key = "header") {
                Column { Header(headline, subline, banner = banner, onClick = next?.let { { onOpen(it.alarm) } }) }
            }
            item(key = "actions") {
                Box(Modifier.listActionsPlace()) {
                    ListActions(onAdd = onAdd, extra = extra, allOff = state.alarms.none { state.shownOn(it) })
                }
            }
        } else {
            item(key = "selectHeader") { SelectHeader(count = selection.size) }
            item(key = "selectActions") {
                Box(Modifier.listActionsPlace()) {
                    SelectActions(
                        allSelected = selection.size == state.alarms.size,
                        onSelectAll = extra.onSelectAll,
                        onCancel = extra.onEndSelection,
                    )
                }
            }
        }
        items(state.alarms, key = { it.id }) { alarm ->
            AlarmCard(
                alarm = alarm,
                look = CardLook(
                    shownOn = state.shownOn(alarm),
                    restOffer = selection == null && state.showsRestOffer(alarm),
                    // 선택 모드에서도 쉬는 중 글을 그대로 보여요(H3-3, Resting+Select).
                    resting = state.resting[alarm.id],
                    selected = selection?.contains(alarm.id),
                    ringsToday = state.time?.let { alarm.time > it } ?: true,
                ),
                onClick = { if (selection != null) extra.onToggleSelected(alarm) else onOpen(alarm) },
                onLongPress = { if (selection != null) extra.onToggleSelected(alarm) else onLongPress(alarm) },
                onToggle = { onToggle(alarm, it) },
                onRestOnce = { extra.onRestOnce(alarm) },
                modifier = Modifier
                    .padding(horizontal = MorningDimens.layoutScreenMargin)
                    .animateItem(
                        fadeInSpec = MorningMotion.effects(MorningMotion.EffectsDefault),
                        placementSpec = MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion),
                        fadeOutSpec = MorningMotion.effects(MorningMotion.EffectsFast),
                    ),
            )
        }
    }
}

/** 카드 모양: 켜진 모양인지, '이번만 쉬기'(Rest Offer), 쉬는 중(Resting), 선택 모드면 골랐는지. */
private data class CardLook(
    val shownOn: Boolean,
    val restOffer: Boolean = false,
    val resting: RestLabel? = null,
    /** null이면 선택 모드가 아니에요. */
    val selected: Boolean? = null,
    /** 반복 없는 알람이 오늘 울리는지(아니면 내일). 요일 줄 글자에 써요. */
    val ringsToday: Boolean = true,
)

/**
 * 피그마 Alarm Card(State On, Off, Rest Offer, Resting × Mode Default, Select). 시각, 정해진 요일만(파랑),
 * 오른쪽 토글. 선택 모드면 토글 대신 앞에 Select Mark. 길게 누르면 선택 모드(H3-1)로 들어가요.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlarmCard(
    alarm: Alarm,
    look: CardLook,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onRestOnce: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    val res = alarmResources()
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    val interaction = remember { MutableInteractionSource() }
    val view = LocalView.current
    val time = AlarmText.time(res, alarm.time)
    val description = stringResource(R.string.home_card_description, time, AlarmText.repeat(res, alarm.repeatDays))
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .morningShadow(MorningShadows.card, shape)
            .background(colors.surfaceCard, shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onLongClick = {
                    view.perform(MorningHaptic.Confirm)
                    onLongPress()
                },
                onClick = onClick,
            )
            // 피그마 Alarm Card State=Rest Offer(`266:7323`)는 아래만 20이에요(ISS-130).
            .padding(
                start = MorningDimens.layoutCardPadding,
                end = MorningDimens.layoutCardPadding,
                top = MorningDimens.layoutCardPadding,
                bottom = if (look.restOffer) MorningDimens.space20 else MorningDimens.layoutCardPadding,
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (look.selected != null) {
                MorningSelectMark(selected = look.selected)
                // 피그마 Alarm Card Mode=Select: 표시(20)와 글 사이 12(ISS-098).
                Spacer(Modifier.width(MorningDimens.space12))
            }
            Column(Modifier.weight(1f)) {
                look.resting?.let { label ->
                    Text(
                        text = when (label) {
                            is RestLabel.Within ->
                                stringResource(R.string.home_resting_within, AlarmText.until(res, label.until))
                            is RestLabel.OnDay ->
                                stringResource(R.string.home_resting, AlarmText.dayShort(res, label.day))
                            is RestLabel.OnDate -> stringResource(
                                R.string.home_resting_date,
                                label.date.monthValue,
                                label.date.dayOfMonth,
                                AlarmText.dayShort(res, label.date.dayOfWeek),
                            )
                        },
                        style = MorningTheme.typography.captionStrong,
                        color = colors.statusError,
                    )
                    Spacer(Modifier.height(MorningDimens.space4))
                }
                Column(
                    modifier = Modifier
                        .alpha(if (look.shownOn) 1f else OFF_ALPHA)
                        .clearAndSetSemantics { contentDescription = description },
                ) {
                    Text(text = time, style = MorningTheme.typography.headlineNumber, color = colors.textPrimary)
                    Spacer(Modifier.height(MorningDimens.space4))
                    DaysRow(alarm.repeatDays, ringsToday = look.ringsToday)
                }
            }
            if (look.selected == null) {
                MorningToggle(
                    checked = look.shownOn,
                    onCheckedChange = onToggle,
                    // 피그마 홈 장의 Alarm Card 토글은 모두 Icon=Yes(`1420:20903`, `1420:20907`): 켜면 체크, 끄면 X(ISS-145).
                    knobIcons = true,
                    modifier = Modifier.semantics { contentDescription = time },
                )
            }
        }
        if (look.restOffer) {
            Spacer(Modifier.height(MorningDimens.space16))
            RestOfferButton(onClick = onRestOnce)
        }
    }
}

private val RestButtonHeight = 36.dp

/** 피그마 Next Alarm Header Type=Banner 아래 여백(`285:7041`). 변수 없는 값이에요. */
private val BannerHeaderBottom = 25.dp

/** H8 Rest Offer 버튼: 높이 36, 모서리 `radius/chip`(ISS-098), `primary/subtle` 바탕, `Body/Small Strong` `primary/text` 글자. */
@Composable
private fun RestOfferButton(onClick: () -> Unit) {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusChip)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(RestButtonHeight)
            .background(colors.primarySubtle, shape)
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.home_rest_offer),
            style = MorningTheme.typography.bodySmallStrong,
            color = colors.primaryText,
        )
    }
}

/**
 * 목록 위 오른쪽 플러스와 더보기(H3 메뉴: '모든 알람 끄기', '선택').
 * 알람이 모두 꺼져 있으면([allOff]) 첫 줄이 '모든 알람 켜기'로 바뀌어요(11-18 사용자 결정, 삼성 시계 방식).
 */
@Composable
private fun ListActions(onAdd: () -> Unit, extra: HomeExtraActions, allOff: Boolean) {
    var menuOpen by remember { mutableStateOf(false) }
    // 피그마 List Actions Mode=Default(`285:7101`): 화면 여백 16 안에서 오른쪽 끝에 붙고 두 버튼 사이 4(ISS-130).
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MorningDimens.layoutScreenMargin),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space4, Alignment.End),
    ) {
        OnSky { MorningIconButton(Lucide.Plus, stringResource(R.string.home_add), onAdd) }
        Box {
            OnSky { MorningIconButton(Lucide.EllipsisVertical, stringResource(R.string.home_more), { menuOpen = true }) }
            // 팝업은 따로 뜨는 창이라 시안 폭 맞춤 밀도를 안에 다시 넘겨요.
            val density = LocalDensity.current
            // 피그마 H3(`138:230`): 더보기 버튼 오른쪽 위에 맞춰 버튼을 덮고, 글자만 있는 줄 두 개.
            // 그림자는 피그마 Popup Menu 값(0/4, 흐림 20, #1A1F26 14%)이에요(ISS-130). Material 판은 투명하게 두고
            // 그 안에 그림자 자리([MenuShadowRoom])를 비운 뒤 우리 판을 그려요. 판 위치는 그 자리만큼 옮겨 맞춰요.
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                // 더보기 버튼 끝이 화면 여백 16에 있어 메뉴 오른쪽 끝도 거기에 맞춰요. 오른쪽 그림자 자리를 화면 여백(16)만큼만
                // 두어야 팝업이 화면 안에 들어와 버튼 끝(피그마 H3 `138:209` 오른쪽 끝 344)에 붙어요(ISS-202).
                offset = DpOffset(MenuShadowRoomEnd, -(MoreButtonSize + MenuShadowRoom + MorningDimens.space8)),
                shape = RectangleShape,
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                CompositionLocalProvider(LocalDensity provides density) {
                    val menuShape = RoundedCornerShape(MorningDimens.radiusTile)
                    // 두 줄은 같은 폭: 기본 112, 글이 더 길면 긴 줄에 맞춰 넓어져요(FB-03).
                    Column(
                        Modifier
                            .width(IntrinsicSize.Max)
                            .padding(
                                start = MenuShadowRoom,
                                top = MenuShadowRoom,
                                end = MenuShadowRoomEnd,
                                bottom = MenuShadowRoom,
                            )
                            .morningShadow(MenuShadow, menuShape)
                            .background(MorningTheme.colors.surfaceCard, menuShape)
                            .padding(vertical = MorningDimens.space8),
                    ) {
                        MenuRow(stringResource(if (allOff) R.string.home_menu_all_on else R.string.home_menu_all_off)) {
                            menuOpen = false
                            if (allOff) extra.onAllOn() else extra.onAllOff()
                        }
                        MenuRow(stringResource(R.string.home_menu_select)) {
                            menuOpen = false
                            extra.onStartSelection()
                        }
                    }
                }
            }
        }
    }
}

private val MenuWidth = 112.dp
private val MenuRowHeight = 48.dp

/** 더보기 아이콘 버튼 크기(Icon Button Large). 메뉴를 이만큼 올려 버튼을 덮어요. */
private val MoreButtonSize = 48.dp

/** 피그마 Popup Menu 그림자(`138:230`): 0/4, 흐림 20, #1A1F26 14%. 효과 스타일에 없는 값이에요. */
private val MenuShadow = Shadow(
    radius = 20.dp,
    color = MorningShadows.float.color,
    alpha = MENU_SHADOW_ALPHA,
    offset = DpOffset(0.dp, 4.dp),
)
private const val MENU_SHADOW_ALPHA = 0.14f

/** 메뉴 판 둘레에 그림자가 잘리지 않게 비우는 자리(흐림 20 + 아래 4). */
private val MenuShadowRoom = MorningDimens.space24

/** 메뉴 오른쪽 그림자 자리. 화면 끝까지 남은 여백(16)이에요. 더 넓으면 팝업이 화면 밖이라 왼쪽으로 밀려요. */
private val MenuShadowRoomEnd = MorningDimens.layoutScreenMargin

/**
 * ISS-202: 피그마 H6 `138:358`, H8-3 `266:9396`는 머리 아래 19에 List Actions(y 265), 그 아래 8에 첫 카드(y 321)예요.
 * 목록 사이는 `layout/card-gap` 12라, 이 줄만 7 내리고 다음 카드와 사이를 4 줄여요(그 4는 줄 아래로 넘쳐 그려요).
 */
private fun Modifier.listActionsPlace(): Modifier = padding(top = MorningDimens.space7).layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val pull = MorningDimens.space4.roundToPx()
    layout(placeable.width, (placeable.height - pull).coerceAtLeast(0)) { placeable.place(0, 0) }
}

/**
 * 피그마 H3 Menu Item: 아이콘 없이 `Body/Medium` `text/body` 글자, 높이 48, 좌우 16, 판 폭 112.
 * 피그마에서 '모든 알람 끄기' 글 폭이 꼭 80(112 - 16 × 2)이라 폰 글꼴로는 넘쳐 '켜기'가 두 줄로 내려갔어요(12-05 시연 FB-03).
 * 그래서 폭은 최소 112로 두고 글은 한 줄로 두어, 넘칠 때만 판이 넓어져요.
 */
@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(min = MenuWidth)
            .height(MenuRowHeight)
            .morningClickable(haptic = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = MorningDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MorningTheme.typography.bodyMedium,
            color = MorningTheme.colors.textBody,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** 선택 모드 헤더 높이(상태 표시줄 아래, 홈 Next Alarm Header와 같은 194, Type=Select). '전체 선택' 줄이 홈의 플러스, 더보기 줄과 같은 자리에 와요. */
private val SelectHeaderHeight = 194.dp

/** H3-1 하늘 위 '○개 선택됨'. 홈 헤더와 같은 높이 안 세로 가운데. */
@Composable
private fun SelectHeader(count: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(SelectHeaderHeight),
        contentAlignment = Alignment.Center,
    ) {
        OnSky {
            Text(
                text = stringResource(R.string.home_selected_count, count),
                style = MorningTheme.typography.headlineLarge,
                color = MorningTheme.colors.textPrimary,
            )
        }
    }
}

private val SelectRowHeight = 48.dp

/**
 * 피그마 List Actions(Type=Select, `285:8162`). '전체 선택'(Select Mark + `Body/Medium` `text/body`, 사이 8)은
 * 카드 안 글자와 같은 줄(화면 여백 + 24)에서 시작해요. 오른쪽 '취소'(`Body/Medium Strong` `text/primary`)는
 * 높이 48, 좌우 16 누름 칸이고 글자 끝이 카드 오른쪽 안 16에 와요.
 */
@Composable
private fun SelectActions(allSelected: Boolean, onSelectAll: () -> Unit, onCancel: () -> Unit) = OnSky {
    val colors = MorningTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(SelectRowHeight)
            .padding(start = MorningDimens.layoutScreenMargin + MorningDimens.layoutCardPadding)
            // 피그마 List Actions Mode=Select(`285:7108`) 오른쪽 안 여백 8(ISS-130).
            .padding(end = MorningDimens.layoutScreenMargin + MorningDimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.morningClickable(
                haptic = MorningHaptic.Tick,
                role = Role.Checkbox,
                onClick = onSelectAll,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            MorningSelectMark(selected = allSelected)
            Text(
                text = stringResource(R.string.home_select_all),
                style = MorningTheme.typography.bodyMedium,
                color = colors.textBody,
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .morningClickable(haptic = null, role = Role.Button, onClick = onCancel)
                .padding(horizontal = MorningDimens.space16),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.home_select_cancel),
                style = MorningTheme.typography.bodyMediumStrong,
                color = colors.textPrimary,
            )
        }
    }
}

private val ActionItemWidth = 56.dp
private val ActionItemHeight = 48.dp
private val ActionItemGap = MorningDimens.space2
private const val DISABLED_ALPHA = 0.4f

/** '이번만 쉬기' 칸은 다른 칸(56)보다 넓은 64예요(피그마 H3-3). */
private val RestItemWidth = 64.dp

/**
 * H3-1 하단 바(피그마 `179:1436` 안 `184:1480`, ISS-078): 아래 24에 가운데로 떠 있는 흰 알약.
 * 폭은 칸 수에 맞춰 줄어들고(칸 56, '이번만 쉬기' 64, 사이 4, 안 여백 8), 화면 좌우 20 안쪽이 최대예요(TSK-479).
 * 3칸이면 192, 5칸이면 320(360 폭 화면에서 최대 폭과 같음).
 * '이번만 쉬기'는 고른 것 중 쉴 울림이 있는 켜진 반복 알람이 있을 때만 보여요(결정 158).
 * 켜진 것과 꺼진 것이 섞이면 켜기와 끄기 둘 다, 모두 꺼져 있으면 켜기만, 모두 켜져 있으면 끄기만.
 */
@Composable
private fun SelectionBar(state: HomeUiState, extra: HomeExtraActions, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    val chosen = state.alarms.filter { state.selection?.contains(it.id) == true }
    val any = chosen.isNotEmpty()
    val pill = RoundedCornerShape(MorningDimens.radiusFull)
    Row(
        modifier = modifier
            .morningShadow(MorningShadows.float, pill)
            .background(colors.surfaceCard, pill)
            .padding(MorningDimens.space8),
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space4),
    ) {
        if (chosen.any { !state.shownOn(it) }) {
            ActionItem(Lucide.AlarmClock, stringResource(R.string.home_action_on), true, extra.onTurnOnSelected)
        }
        if (chosen.any { state.shownOn(it) }) {
            ActionItem(Lucide.AlarmClockOff, stringResource(R.string.home_action_off), true, extra.onTurnOffSelected)
        }
        if (chosen.any { it.id in state.restable }) {
            ActionItem(
                Lucide.AlarmClockMinus,
                stringResource(R.string.home_action_rest),
                true,
                extra.onRestSelected,
                minWidth = RestItemWidth,
            )
        }
        ActionItem(Lucide.Copy, stringResource(R.string.home_action_copy), any, extra.onCopySelected)
        ActionItem(Lucide.Trash2, stringResource(R.string.home_action_delete), any, extra.onDeleteSelected)
    }
}

/** 피그마 Action Bar Item: 아이콘 20 위에 `Caption/Medium` 글자. */
@Composable
private fun ActionItem(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    minWidth: Dp = ActionItemWidth,
) {
    val colors = MorningTheme.colors
    Column(
        modifier = Modifier
            // 피그마 H3-3: 칸 56/56/64/56/56, 안쪽 좌우 여백 없음. 여백을 두면 360 폭에서 '이번만 쉬기'가 잘려요(ISS-146).
            // 바 폭을 나눠 갖지 않고 칸 폭 그대로 둬요(TSK-479). 글자를 키우면 글 폭만큼 넓어져요.
            .widthIn(min = minWidth)
            .height(ActionItemHeight)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .morningClickable(haptic = MorningHaptic.Tick, role = Role.Button, enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        // 피그마 Action Bar Item(`189:1414`): 아이콘과 글 사이 2(ISS-130).
        verticalArrangement = Arrangement.spacedBy(ActionItemGap, Alignment.CenterVertically),
    ) {
        Icon(icon, null, Modifier.size(MorningDimens.iconMd), tint = colors.textPrimary)
        Text(label, style = MorningTheme.typography.captionMedium, color = colors.textPrimary, maxLines = 1)
    }
}

/**
 * 정해진 요일만 적어요(결정 75). 모두 `Caption/Strong` `primary/text`, 사이 [DayGap](TSK-259, 8에서 조금 좁힘).
 * 반복 없는 알람은 다음에 울릴 날을 '오늘' 또는 '내일'로 적어요(결정 75 추천안).
 */
@Composable
private fun DaysRow(days: Set<DayOfWeek>, ringsToday: Boolean) {
    val res = alarmResources()
    val style = MorningTheme.typography.captionStrong
    val color = MorningTheme.colors.primaryText
    Row(horizontalArrangement = Arrangement.spacedBy(DayGap)) {
        if (days.isEmpty()) {
            Text(
                text = stringResource(if (ringsToday) R.string.home_once_today else R.string.home_once_tomorrow),
                style = style,
                color = color,
            )
        } else {
            WeekStart.rememberDays().filter { it in days }.forEach { day ->
                Text(text = AlarmText.dayShort(res, day), style = style, color = color)
            }
        }
    }
}

/** 알람 카드 요일 글자 사이(TSK-259). 8은 넓어 보여서 조금 좁혔어요. */
private val DayGap = MorningDimens.space5

/** H1 빈 홈. 플러스와 더보기를 숨기고 가운데 안내와 '알람 만들기'만 둬요. */
@Composable
private fun EmptyHome(
    state: HomeUiState,
    onAdd: () -> Unit,
    bottomReserve: Dp,
    banner: (@Composable () -> Unit)? = null,
) {
    val colors = MorningTheme.colors
    val (headline, subline) = headerTexts(state)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(bottom = bottomReserve),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(headline, subline, banner = banner)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = MorningDimens.layoutScreenMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(EmptyIconBox)
                    // 피그마 H1 A안(`1854:30760`, FB-01): 원 `surface/card` 흰색, 아이콘 28 `primary/text`.
                    .background(colors.surfaceCard, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.AlarmClock,
                    contentDescription = null,
                    tint = colors.primaryText,
                    modifier = Modifier.size(EmptyIconSize),
                )
            }
            Spacer(Modifier.height(MorningDimens.space16))
            Text(
                text = stringResource(R.string.home_empty_title),
                style = MorningTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            // 피그마 H1 FB-01 `1854:30752`: 글 아래 버튼까지 24(ISS-204).
            Spacer(Modifier.height(MorningDimens.space24))
            MorningButton(
                text = stringResource(R.string.home_empty_button),
                onClick = onAdd,
                size = MorningButtonSize.Medium,
                modifier = Modifier.width(EmptyButtonWidth),
            )
            // 피그마는 묶음(176) 위 114, 아래 176이라 가운데보다 31 위예요. 아래에 60을 두어 같은 자리에 맞춰요(ISS-204).
            Spacer(Modifier.height(MorningDimens.space60))
        }
    }
}

private val EmptyIconBox = 64.dp
private val EmptyIconSize = 28.dp
private val EmptyButtonWidth = 160.dp

/** 쉬는 날 토스트 글(결정 175). 다음 울림이 멀면 날짜로 보여요. */
private fun restedText(res: Resources, shown: HomeMessage.Rested): String {
    val skip = AlarmText.dayShort(res, shown.skip.dayOfWeek)
    val time = AlarmText.time(res, shown.next.toLocalTime())
    return if (shown.nextOnDate) {
        res.getString(R.string.home_rested_date, skip, AlarmText.date(res, shown.next.toLocalDate()), time)
    } else {
        res.getString(R.string.home_rested, skip, AlarmText.dayShort(res, shown.next.dayOfWeek), time)
    }
}

@Composable
private fun Messages(
    message: HomeMessage?,
    onUndo: () -> Unit,
    onDismiss: (HomeMessage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val res = alarmResources()
    LaunchedEffect(message) {
        if (message != null) {
            delay(if (message is HomeMessage.Deleted) SNACKBAR_MILLIS else TOAST_MILLIS)
            onDismiss(message)
        }
    }
    MorningMessageHost(message = message, modifier = modifier) { shown ->
        when (shown) {
            is HomeMessage.Saved -> MorningToast(
                text = shown.until
                    ?.let {
                        val saved = if (shown.restReleased) R.string.home_saved_rest_released else R.string.home_saved
                        stringResource(saved, AlarmText.until(res, it))
                    }
                    ?: stringResource(R.string.home_saved_off),
            )
            is HomeMessage.Copied -> MorningToast(
                text = if (shown.count == 1) {
                    stringResource(R.string.home_copied_one)
                } else {
                    stringResource(R.string.home_copied, shown.count)
                },
            )
            HomeMessage.ChecksStopped -> MorningToast(text = stringResource(R.string.home_checks_stopped))
            HomeMessage.Ringing -> MorningToast(text = stringResource(R.string.home_ringing_blocked))
            is HomeMessage.Rested -> MorningToast(text = restedText(res, shown))
            is HomeMessage.Deleted -> MorningSnackbar(
                text = if (shown.alarms.size == 1) {
                    stringResource(R.string.home_deleted)
                } else {
                    stringResource(R.string.home_deleted_many, shown.alarms.size)
                },
                actionLabel = stringResource(R.string.home_undo),
                onAction = onUndo,
                onSwipeDismiss = { onDismiss(shown) },
            )
        }
    }
}
