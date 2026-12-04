package com.lumian.morningup.feature.settings

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Shield
import com.lumian.morningup.core.alarm.PermissionSettings
import com.lumian.morningup.core.designsystem.component.MorningModalSheet
import com.lumian.morningup.core.designsystem.component.MorningSheetTextButton
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.component.filledWithStroke
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport

/** 피그마 T2(1583:20251) 맨 아래 40. */
private val PageBottom = 40.dp

/**
 * 권한 줄 받침 색. 피그마 '권한' 화면(구역 `781:18261`)에 변수 없이 칠해진 값이라 여기 모아 둬요.
 * 받침 위 아이콘은 흰색이에요.
 */
internal object PermissionTint {
    val Battery = Color(0xFF34C17A)
    val Location = Color(0xFFF2884B)
    val SamsungSleep = Color(0xFFF5A524)
    val DoNotDisturb = Color(0xFF9B7BEA)
    val Volume = Color(0xFFEE6FA6)
    val Exact = Color(0xFF3FA9F5)
    val Notifications = Color(0xFFF2675A)
    val FullScreen = Color(0xFF6D7CF2)
    val Overlay = Color(0xFF4C8DF0)
    val PowerGuard = Color(0xFF2BB3C0)
}

/** 권한 줄 하나의 모양. */
internal data class RowSpec(val title: Int, val description: Int, val icon: RowIcon, val tint: Color)

/**
 * 줄 아이콘. 피그마 T2-A(388:7368)와 H2-11(정확한 알람, 1540:12679)의 채움 모양을 옮긴 그림([Drawn], 16, 방해 금지만 18.3)이고,
 * 피그마에 채움 모양이 없는 전원 종료 방지만 Lucide 선 아이콘([Line], `icon/sm` 16)이에요(ISS-107).
 */
/** 피그마 세트 `icon/shield-filled`(`402:11209`): Lucide shield를 칠 + 선 2로(ISS-112). */
private val ShieldFilled: ImageVector by lazy { Lucide.Shield.filledWithStroke() }

internal sealed interface RowIcon {
    data class Drawn(@DrawableRes val res: Int) : RowIcon

    data class Line(val vector: ImageVector) : RowIcon
}

internal fun spec(permission: AlarmPermission): RowSpec = when (permission) {
    AlarmPermission.Notifications ->
        RowSpec(
            R.string.permission_notifications,
            R.string.permission_notifications_desc,
            RowIcon.Drawn(R.drawable.ic_permission_notifications),
            PermissionTint.Notifications,
        )
    AlarmPermission.FullScreen ->
        RowSpec(
            R.string.permission_full_screen,
            R.string.permission_full_screen_desc,
            RowIcon.Drawn(R.drawable.ic_permission_full_screen),
            PermissionTint.FullScreen,
        )
    AlarmPermission.Overlay ->
        RowSpec(
            R.string.permission_overlay,
            R.string.permission_overlay_desc,
            RowIcon.Drawn(R.drawable.ic_permission_overlay),
            PermissionTint.Overlay,
        )
    AlarmPermission.Battery ->
        RowSpec(
            R.string.permission_battery,
            R.string.permission_battery_desc,
            RowIcon.Drawn(R.drawable.ic_permission_battery),
            PermissionTint.Battery,
        )
    AlarmPermission.Location ->
        RowSpec(
            R.string.permission_location,
            R.string.permission_location_desc,
            RowIcon.Drawn(R.drawable.ic_permission_location),
            PermissionTint.Location,
        )
    AlarmPermission.DoNotDisturb ->
        RowSpec(
            R.string.permission_dnd,
            R.string.permission_dnd_desc,
            RowIcon.Drawn(R.drawable.ic_permission_dnd),
            PermissionTint.DoNotDisturb,
        )
    AlarmPermission.AlarmVolume ->
        RowSpec(
            R.string.permission_volume,
            R.string.permission_volume_desc,
            RowIcon.Drawn(R.drawable.ic_permission_volume),
            PermissionTint.Volume,
        )
    AlarmPermission.ExactAlarm ->
        RowSpec(
            R.string.permission_exact,
            R.string.permission_exact_desc,
            RowIcon.Drawn(R.drawable.ic_permission_exact),
            PermissionTint.Exact,
        )
    AlarmPermission.PowerGuard ->
        RowSpec(
            R.string.permission_power,
            R.string.permission_power_desc,
            RowIcon.Line(ShieldFilled),
            PermissionTint.PowerGuard,
        )
}

/**
 * 설정 '권한' 한 화면(결정 126, 130 보충). 줄을 누르면 안내 창 없이 바로 폰 설정이나 시스템 창으로 가요.
 * 알림, 위치는 시스템 요청 창을 먼저 띄우고, 두 번 거절해 시스템이 더 묻지 않으면 알림은 앱 알림 설정, 위치는 앱 정보로 보내요.
 * 배터리는 꺼져 있으면 시스템 확인 창, 켜져 있으면 배터리 최적화 목록이에요. 목록 화면으로 열리는 줄은 떠날 때 안내를 띄워요.
 * 돌아오면 앱이 다시 확인해서(MainActivity.onResume) 토글이 실제 상태로 바뀌어요.
 */
@Composable
fun PermissionRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") onOpenDndGuide: (() -> Unit)? = null,
    onOpenSupport: (() -> Unit)? = null,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val report by viewModel.report.collectAsStateWithLifecycle()
    val manualChecked by viewModel.manualChecked.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val open = rememberPermissionOpener(viewModel)
    PermissionPage(
        report = report,
        showSamsungSleep = PermissionSettings.isSamsung,
        showExactAlarm = exactAlarmRowVisible(Build.VERSION.SDK_INT),
        onBack = onBack,
        // 방해 금지 안내가 T2 접는 카드 안으로 들어와서(TSK-440) 카드 버튼이 바로 폰 설정을 열어요.
        onOpen = { open(it) },
        onOpenSamsungSleep = { PermissionSettings.openFirst(context, PermissionSettings.samsungSleepIntents()) },
        onOpenDndCard = { PermissionSettings.open(context, PermissionSettings.zenModeIntent()) },
        onOpenBatteryCard = { PermissionSettings.open(context, PermissionSettings.appDetails(context)) },
        modifier = modifier,
        onOpenSupport = onOpenSupport,
        manualChecked = manualChecked,
        onToggleManual = viewModel::toggleManualChecked,
    )
}

/**
 * 권한 줄을 눌렀을 때 그 권한의 폰 설정이나 시스템 창을 여는 함수(결정 126 줄별 이동 표). '권한' 화면과 PL2 시트가 같이 써요.
 * 알림(안드로이드 13 이상에서 권한 자체가 없을 때), 위치는 시스템 요청 창을 먼저 띄우고, 배터리는 꺼져 있으면 시스템 확인 창이에요.
 * 아무 화면도 열지 못하면 false를 돌려줘요.
 */
@Composable
internal fun rememberPermissionOpener(viewModel: SettingsViewModel): (AlarmPermission) -> Boolean {
    val context = LocalContext.current
    val notificationAsk = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refresh()
    }
    val locationAsk = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refresh()
    }
    return { permission ->
        val granted = viewModel.report.value.isGranted(permission)
        when {
            permission == AlarmPermission.Notifications && !granted && needsRuntimeNotificationAsk(context) ->
                askOrOpen(context, viewModel, Manifest.permission.POST_NOTIFICATIONS, permission) {
                    notificationAsk.launch(it)
                }
            permission == AlarmPermission.Location && !granted ->
                askOrOpen(context, viewModel, Manifest.permission.ACCESS_COARSE_LOCATION, permission) {
                    locationAsk.launch(it)
                }
            permission == AlarmPermission.Battery && !granted ->
                PermissionSettings.open(context, PermissionSettings.batteryRequestIntent(context))
            else -> openSettings(context, permission)
        }
    }
}

/**
 * 그 권한의 폰 설정을 열어요. 앱 목록으로 열리는 화면이면 떠날 때 '목록에서 이르나를 찾아 켜 주세요'를 띄워요.
 * 열지 못하면 false예요.
 */
internal fun openSettings(context: Context, permission: AlarmPermission): Boolean {
    val opened = PermissionSettings.open(context, PermissionSettings.intentFor(context, permission))
    if (opened && PermissionSettings.opensList(permission)) {
        // 폰 설정 화면 위에서도 보이도록 시스템 토스트로 띄워요(앱 안 스낵바는 앱을 떠나면 안 보여요).
        Toast.makeText(context, R.string.permission_find_in_list, Toast.LENGTH_LONG).show()
    }
    return opened
}

/**
 * 시스템 요청 창으로 물어요. 이미 물었고 시스템이 더 묻지 않는 상태(두 번 거절)면 창 대신 폰 설정으로 보내요.
 * 창을 띄웠거나 설정을 열었으면 true예요.
 */
internal fun askOrOpen(
    context: Context,
    viewModel: SettingsViewModel,
    manifestPermission: String,
    permission: AlarmPermission,
    launch: (String) -> Unit,
): Boolean {
    val activity = context.findActivity()
    val systemWillAsk = activity == null ||
        !viewModel.wasAsked(permission) ||
        ActivityCompat.shouldShowRequestPermissionRationale(activity, manifestPermission)
    return if (systemWillAsk) {
        viewModel.markAsked(permission)
        launch(manifestPermission)
        true
    } else {
        openSettings(context, permission)
    }
}

/** 안드로이드 13 이상에서 알림 권한 자체(채널이 아니라)가 아직 없는지. 이때는 시스템 요청 창으로 먼저 물어요. */
internal fun needsRuntimeNotificationAsk(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** T2 접는 카드 이름(한 번에 하나만 펼쳐요). */
internal object Section {
    const val REQUIRED = "required"
    const val DND = "dnd"
    const val SLEEP_MODE = "sleepMode"
    const val BATTERY = "battery"
    const val POWER_SAVING = "powerSaving"
    const val VOLUME = "volume"
}

/** T2-2 안내 시트 태그(시험용). */
internal const val STEP_SHEET_TAG = "t2StepSheet"

/**
 * T2 '알람 권한 체크하기'(피그마 1583:20251, TSK-440, ISS-129). 접는 카드가 위 16, 좌우 16, 사이 12로 서고,
 * 맨 아래 '문의하기' 글 버튼이 있어요. 처음엔 '알람 필수 권한'만 펼쳐져 있고, 한 번에 하나만 펼쳐요.
 * 필수 권한 줄(알림, 전체 화면 알림, 다른 앱 위에 표시)이 꺼진 채 누르면 T2-2 안내 시트를 먼저 띄우고,
 * 시트 버튼을 누르면 그 권한의 폰 설정이나 시스템 창으로 가요. 켜진 줄과 '정확한 알람'은 바로 가요.
 * [showExactAlarm]이면 필수 카드 끝에 '정확한 알람' 줄을 더해요(안드로이드 12만, TSK-177 답 8).
 * '수면 모드'와 '절전 예외 앱' 카드는 삼성 폰([showSamsungSleep])에서만 보여요. 위치 줄은 피그마 T2에 없어 뺐어요.
 */
@Composable
fun PermissionPage(
    report: PermissionReport,
    showSamsungSleep: Boolean,
    onBack: () -> Unit,
    onOpen: (AlarmPermission) -> Unit,
    onOpenSamsungSleep: () -> Unit,
    modifier: Modifier = Modifier,
    showExactAlarm: Boolean = false,
    onOpenSupport: (() -> Unit)? = null,
    /** 방해 금지 카드 버튼. 단계 글('알람 및 소리 > 알람')과 같은 방해 금지 모드 화면을 열어요(ISS-164). */
    onOpenDndCard: () -> Unit = { onOpen(AlarmPermission.DoNotDisturb) },
    /** 배터리 카드 버튼. 단계 글('배터리 > 제한 없음')과 같은 앱 정보 화면을 열어요(ISS-164). */
    onOpenBatteryCard: () -> Unit = { onOpen(AlarmPermission.Battery) },
    /** '했어요'를 누른 카드 키(수면 모드, 절전 예외 앱). 폰에만 저장해요(12-04 메모 4). */
    manualChecked: Set<String> = emptySet(),
    onToggleManual: (String) -> Unit = {},
) {
    val auto: (Boolean) -> PermissionCardStatus = { on -> if (on) PermissionCardStatus.Done else PermissionCardStatus.Needed }
    val manual: (String) -> PermissionCardStatus = { key ->
        if (key in manualChecked) PermissionCardStatus.Checked else PermissionCardStatus.Manual
    }
    var expanded by rememberSaveable { mutableStateOf<String?>(Section.REQUIRED) }
    var sheetFor by rememberSaveable { mutableStateOf<AlarmPermission?>(null) }
    // 닫히는 동안에도 시트 내용이 남아 있게 마지막 것을 기억해요.
    var lastSheet by remember { mutableStateOf<StepSheetSpec?>(null) }
    sheetFor?.let { permission -> stepSheetFor(permission)?.let { lastSheet = it } }
    val toggle: (String) -> Unit = { key -> expanded = if (expanded == key) null else key }
    val openRequired: (AlarmPermission) -> Unit = { permission ->
        if (!report.isGranted(permission) && stepSheetFor(permission) != null) {
            sheetFor = permission
        } else {
            onOpen(permission)
        }
    }
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MorningTheme.colors.backgroundBase)
                .statusBarsPadding(),
        ) {
            // 제목 줄은 위에 고정하고, 카드만 그 아래에서 스크롤돼요.
            MorningTopBar(
                title = stringResource(R.string.settings_permissions),
                onBack = onBack,
                backContentDescription = stringResource(R.string.settings_back),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    // 끝까지 내렸을 때 맨 아래 40이 시스템 내비게이션 바 위로 보이게 해요.
                    .navigationBarsPadding()
                    .padding(
                        start = MorningDimens.layoutScreenMargin,
                        end = MorningDimens.layoutScreenMargin,
                        top = MorningDimens.space16,
                        bottom = PageBottom,
                    ),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.layoutCardGap),
            ) {
                AccordionCard(
                    title = stringResource(R.string.t2_required),
                    status = auto(report.missingRequired.isEmpty()),
                    expanded = expanded == Section.REQUIRED,
                    onToggle = { toggle(Section.REQUIRED) },
                ) {
                    CompactPermissionRow(AlarmPermission.Notifications, report) {
                        openRequired(AlarmPermission.Notifications)
                    }
                    CompactPermissionRow(AlarmPermission.FullScreen, report) {
                        openRequired(AlarmPermission.FullScreen)
                    }
                    CompactPermissionRow(AlarmPermission.Overlay, report) { openRequired(AlarmPermission.Overlay) }
                    if (showExactAlarm) {
                        CompactPermissionRow(AlarmPermission.ExactAlarm, report) { onOpen(AlarmPermission.ExactAlarm) }
                    }
                }
                AccordionCard(
                    title = stringResource(R.string.t2_dnd),
                    status = auto(report.isGranted(AlarmPermission.DoNotDisturb)),
                    expanded = expanded == Section.DND,
                    onToggle = { toggle(Section.DND) },
                ) {
                    GuideContent(
                        steps = listOf(R.string.t2_dnd_step1, R.string.t2_dnd_step2),
                        motion = { GuideCaptureSlides(DndShots) },
                        buttonLabel = R.string.t2_dnd_open,
                        onButton = onOpenDndCard,
                    )
                }
                if (showSamsungSleep) {
                    AccordionCard(
                        title = stringResource(R.string.t2_sleep_mode),
                        status = manual(Section.SLEEP_MODE),
                        expanded = expanded == Section.SLEEP_MODE,
                        onToggle = { toggle(Section.SLEEP_MODE) },
                    ) {
                        // 피그마 T2 수면 모드 카드에는 버튼이 없어요.
                        GuideContent(
                            steps = listOf(R.string.t2_sleep_step1, R.string.t2_sleep_step2),
                            motion = { GuideCaptureSlides(SleepShots) },
                            onDone = { onToggleManual(Section.SLEEP_MODE) },
                        )
                    }
                }
                AccordionCard(
                    title = stringResource(R.string.t2_battery),
                    status = auto(report.isGranted(AlarmPermission.Battery)),
                    expanded = expanded == Section.BATTERY,
                    onToggle = { toggle(Section.BATTERY) },
                ) {
                    GuideContent(
                        steps = listOf(R.string.t2_battery_step1, R.string.t2_battery_step2),
                        motion = { GuideCaptureSlides(BatteryShots) },
                        buttonLabel = R.string.t2_battery_open,
                        onButton = onOpenBatteryCard,
                    )
                }
                if (showSamsungSleep) {
                    AccordionCard(
                        title = stringResource(R.string.t2_power_saving),
                        status = manual(Section.POWER_SAVING),
                        expanded = expanded == Section.POWER_SAVING,
                        onToggle = { toggle(Section.POWER_SAVING) },
                    ) {
                        GuideContent(
                            steps = listOf(R.string.t2_power_saving_step1, R.string.t2_power_saving_step2),
                            motion = { GuideCaptureSlides(PowerSavingShots) },
                            buttonLabel = R.string.t2_battery_open,
                            onButton = onOpenSamsungSleep,
                            onDone = { onToggleManual(Section.POWER_SAVING) },
                        )
                    }
                }
                AccordionCard(
                    title = stringResource(R.string.t2_volume),
                    status = auto(report.isGranted(AlarmPermission.AlarmVolume)),
                    expanded = expanded == Section.VOLUME,
                    onToggle = { toggle(Section.VOLUME) },
                ) {
                    GuideContent(
                        steps = listOf(R.string.t2_volume_step1, R.string.t2_volume_step2),
                        motion = { GuideCaptureSlides(VolumeShots) },
                        buttonLabel = R.string.t2_volume_open,
                        onButton = { onOpen(AlarmPermission.AlarmVolume) },
                    )
                }
                // 맨 아래 '문의하기'(피그마 contact, 위 8). '오류 신고'가 골라진 채 T7-1이 열려요(TSK-294).
                if (onOpenSupport != null) {
                    MorningSheetTextButton(
                        text = stringResource(R.string.permission_support),
                        onClick = onOpenSupport,
                        modifier = Modifier
                            .padding(top = MorningDimens.space8)
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
        MorningModalSheet(
            visible = sheetFor != null,
            onDismiss = { sheetFor = null },
            tag = STEP_SHEET_TAG,
        ) {
            val spec = lastSheet
            if (spec != null) {
                StepSheetBody(
                    spec = spec,
                    onConfirm = {
                        val permission = sheetFor
                        sheetFor = null
                        if (permission != null) onOpen(permission)
                    },
                    onClose = { sheetFor = null },
                )
            }
        }
    }
}

/** '정확한 알람' 줄을 보일지. 사용자가 끌 수 있는 안드로이드 12(API 31, 32)에서만 보여요(TSK-177 답 8). */
internal fun exactAlarmRowVisible(sdk: Int): Boolean =
    sdk == Build.VERSION_CODES.S || sdk == Build.VERSION_CODES.S_V2
