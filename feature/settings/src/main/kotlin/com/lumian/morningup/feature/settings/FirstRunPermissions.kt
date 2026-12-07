package com.lumian.morningup.feature.settings

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumian.morningup.core.designsystem.component.MorningBlockingSheet
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import com.lumian.morningup.core.designsystem.component.MorningOnboardingPage
import com.lumian.morningup.core.designsystem.component.MorningOnboardingTitleTop
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport

/**
 * 첫 실행 권한 장(결정 191, 피그마 확정 `1 온보딩` O2-2 → O2-3 → O2-4). 한 장에 권한 하나씩 보여 줘요.
 * 알림은 O4-1a 카드에서만 묻고, 전원 종료 방지는 피그마에 없어 설정에서 켜요.
 * 안드로이드 12의 정확한 알람은 O2-2(전체 화면 알림) 장이 같이 맡아요.
 */
enum class FirstRunPermissionStep(
    @StringRes val title: Int,
    @StringRes val subtitle: Int,
    @StringRes val button: Int,
) {
    FullScreen(R.string.first_run_full_title, R.string.first_run_full_sub, R.string.first_run_full_button),
    Battery(R.string.first_run_battery_title, R.string.first_run_battery_sub, R.string.first_run_battery_button),
    Overlay(R.string.first_run_overlay_title, R.string.first_run_overlay_sub, R.string.first_run_overlay_button),
    ;

    /** 이 장이 켜는 권한, 여는 순서대로. */
    fun permissions(sdk: Int): List<AlarmPermission> = when (this) {
        FullScreen -> buildList {
            add(AlarmPermission.FullScreen)
            if (exactAlarmRowVisible(sdk)) add(AlarmPermission.ExactAlarm)
        }
        Battery -> listOf(AlarmPermission.Battery)
        Overlay -> listOf(AlarmPermission.Overlay)
    }

    /** 맡은 권한이 모두 켜졌는지. */
    fun isOn(report: PermissionReport, sdk: Int): Boolean = permissions(sdk).all(report::isGranted)

    /** '허용하기'로 열 권한. 꺼진 것 중 첫째예요. 모두 켜졌으면 null. */
    fun nextToOpen(report: PermissionReport, sdk: Int): AlarmPermission? =
        permissions(sdk).firstOrNull { !report.isGranted(it) }

    companion object {
        /** 보일 장. 꺼진 장만이고, 비어 있으면 권한 장 없이 바로 홈이에요. */
        fun missing(report: PermissionReport, sdk: Int = Build.VERSION.SDK_INT): List<FirstRunPermissionStep> =
            entries.filterNot { it.isOn(report, sdk) }
    }
}

/** O4-1 '다음'에서 알림 권한 카드를 띄울지. 안드로이드 13 이상에서 알림 권한이 아직 없을 때만이에요. */
fun firstRunNeedsNotificationCard(context: Context): Boolean = needsRuntimeNotificationAsk(context)

/**
 * O4-1a 알림 권한 카드(피그마 `1479:12491`, 바텀 모달). 위에 알림 허용 창 움직임, 제목과 설명,
 * 아래 '나중에'(Secondary)와 '허용하기'(Primary). '허용하기'는 시스템 창(두 번 거절했으면 앱 알림 설정)을 열고,
 * '나중에'와 뒤로 가기는 그냥 넘어가요. 어느 쪽이든 [onDone]으로 O4-3에 가요. 거절해도 막지 않아요.
 */
@Composable
fun FirstRunNotificationCard(onDone: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refresh()
        onDone()
    }
    FirstRunNotificationSheet(
        onAllow = {
            var launched = false
            if (needsRuntimeNotificationAsk(context)) {
                askOrOpen(context, viewModel, Manifest.permission.POST_NOTIFICATIONS, AlarmPermission.Notifications) {
                    launched = true
                    ask.launch(it)
                }
            } else {
                openSettings(context, AlarmPermission.Notifications)
            }
            // 시스템 창이 아니라 앱 알림 설정을 열었으면(두 번 거절) 기다리지 않고 넘어가요.
            if (!launched) onDone()
        },
        onLater = onDone,
    )
}

/** O4-1a 카드 그림. 판 안쪽 위 32, 좌우 24, 아래 8, 사이 12. 버튼 줄은 위 24, 좌우 16, 아래 16. */
@Composable
fun FirstRunNotificationSheet(onAllow: () -> Unit, onLater: () -> Unit) {
    val colors = MorningTheme.colors
    MorningBlockingSheet(onBack = onLater, tag = FIRST_RUN_NOTIF_CARD_TAG) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = MorningDimens.space32,
                    bottom = MorningDimens.space8,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            // 결정 235: 가운데 정렬 창과 움직임은 그대로 둬요.
            // ISS-215: 피그마 움직임 칸은 판 좌우 16 안쪽 328이라, 좌우 24 판(312)에서 양쪽으로 8씩 넘쳐 가운데에 둬요.
            MotionNotificationDialog(Modifier.requiredWidth(FirstRunMotionTokens.NOTIF_SLOT_WIDTH.dp))
            Text(
                text = stringResource(R.string.first_run_notif_title),
                style = MorningTheme.typography.titleLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.first_run_notif_desc),
                style = MorningTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = MorningDimens.space16,
                    end = MorningDimens.space16,
                    top = MorningDimens.space24,
                    bottom = MorningDimens.space16,
                ),
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            MorningButton(
                text = stringResource(R.string.ask_later),
                onClick = onLater,
                style = MorningButtonStyle.Secondary,
                modifier = Modifier.weight(1f),
            )
            MorningButton(
                text = stringResource(R.string.ask_allow),
                onClick = onAllow,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 권한 장 흐름(O2-2 → O2-3 → O2-4). 처음 들어올 때 꺼져 있던 장만 차례로 보여 줘요.
 * '허용하기'는 그 권한 설정을 열고, 켜고 돌아오면 다음 장으로 가요(아직 꺼져 있으면 그 장에 머물러요).
 * '나중에 하기'는 다음 장, 뒤로 가기는 바로 [onFinish]예요. 마지막 장을 넘기거나 꺼진 장이 없으면 [onFinish]로 홈에 가요.
 * [showAll](첫 실행 확인용 앱)이면 켜진 장도 세 장 다 보여요.
 */
@Composable
fun FirstRunPermissionRoute(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    showAll: Boolean = false,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val report by viewModel.report.collectAsStateWithLifecycle()
    val sdk = Build.VERSION.SDK_INT
    val stepNames by rememberSaveable {
        viewModel.refresh()
        val steps = if (showAll) {
            FirstRunPermissionStep.entries
        } else {
            FirstRunPermissionStep.missing(viewModel.report.value)
        }
        mutableStateOf(steps.map { it.name })
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    // 설정을 열고 돌아오기를 기다리는 중인지. 돌아와서 켜졌으면 다음 장으로 가요.
    var waiting by rememberSaveable { mutableStateOf(false) }
    val step = stepNames.getOrNull(index)?.let(FirstRunPermissionStep::valueOf)
    LaunchedEffect(step == null) { if (step == null) onFinish() }
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    LaunchedEffect(report, waiting, step) {
        if (waiting && step != null && step.isOn(report, sdk)) {
            waiting = false
            index++
        }
    }
    val open = rememberPermissionOpener(viewModel)
    BackHandler(onBack = onFinish)
    if (step == null) return
    FirstRunPermissionPage(
        step = step,
        onAllow = {
            val target = step.nextToOpen(viewModel.report.value, sdk)
            if (target == null) {
                index++
            } else {
                waiting = true
                open(target)
            }
        },
        onLater = {
            waiting = false
            index++
        },
        modifier = modifier,
    )
}

/**
 * 권한 한 장(피그마 O2-2 `1479:12540`, O2-3 `1479:12554`, O2-4 `1479:12567`). 온보딩 공통 틀 위에
 * 제목 묶음(y 112, 좌우 24, 사이 12, 가운데), 그 아래 남은 자리 가운데에 그림 칸(328x280), 아래 'OO 허용하기'와 '나중에 하기'.
 */
@Composable
fun FirstRunPermissionPage(
    step: FirstRunPermissionStep,
    onAllow: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MorningTheme.colors
    MorningOnboardingPage(
        primaryLabel = stringResource(step.button),
        onPrimary = onAllow,
        subLabel = stringResource(R.string.first_run_perm_later),
        onSub = onLater,
        primaryTag = FIRST_RUN_PERM_ALLOW_TAG,
        subTag = FIRST_RUN_PERM_LATER_TAG,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = MorningDimens.space24, end = MorningDimens.space24, top = MorningOnboardingTitleTop),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            Text(
                text = stringResource(step.title),
                style = MorningTheme.typography.headlineLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(step.subtitle),
                style = MorningTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(FIRST_RUN_PERM_PAGE_TAG + step.name),
            contentAlignment = Alignment.Center,
        ) {
            FirstRunPicture(step)
        }
    }
}

const val FIRST_RUN_NOTIF_CARD_TAG = "firstRunNotifCard"
const val FIRST_RUN_PERM_PAGE_TAG = "firstRunPermPage"
const val FIRST_RUN_PERM_ALLOW_TAG = "firstRunPermAllow"
const val FIRST_RUN_PERM_LATER_TAG = "firstRunPermLater"
