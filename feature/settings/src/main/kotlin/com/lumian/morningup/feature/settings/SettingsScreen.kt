package com.lumian.morningup.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.ExternalLink
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.alarm.PermissionSettings
import com.lumian.morningup.core.designsystem.component.MorningDialog
import com.lumian.morningup.core.designsystem.component.MorningSettingRow
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.component.SettingRowState
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport

/** 하단 메뉴가 덮는 높이. 마지막 카드와 메뉴 사이 24를 더해요(design-system T1). */
private val BottomNavSpace = MorningDimens.space120
private val ChevronSize = MorningDimens.iconSm
private val NavRowGap = MorningDimens.space5

/**
 * T1 설정(피그마 `1455:34400`, 결정 203, 224, ISS-077). 맨 위 구독 배너, 그 아래 카드 셋:
 * 핵심(알람 권한 체크하기, 전원 종료 방지), 알람과 화면(다음 알람 항상 표시, 외부 스피커, 날씨 테마),
 * 자주 묻는 질문과 앱 정보. 줄에는 이름만 두고, 카드 위 묶음 이름은 없어요. 구분선은 카드 폭 전체예요(결정 224).
 * '알람 자동 해제' 줄은 엔진이 보류라 빼고(결정 204, TSK-420), '언어' 줄은 한국어뿐이라 숨겨요(결정 203).
 * 방해 금지, 알람 미리 울려 보기, 한 주 시작 요일, 실험실은 설정 메인에서 뺐어요(결정 203). 버전, 라이선스, 문의하기는
 * T1-5 앱 정보로 옮겼어요.
 */
@Composable
fun SettingsRoute(
    onOpenPermissions: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenFaq: () -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
    onOpenSubscribe: () -> Unit = {},
    weatherRow: @Composable (Modifier) -> Unit = { WeatherRow(it) },
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val report by viewModel.report.collectAsStateWithLifecycle()
    val powerOn by viewModel.powerGuardEnabled.collectAsStateWithLifecycle()
    val nextShown by viewModel.nextAlarmShown.collectAsStateWithLifecycle()
    val external by viewModel.externalOutput.collectAsStateWithLifecycle()
    var askPowerConsent by rememberSaveable { mutableStateOf(false) }
    var askExternal by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    SettingsScreen(
        report = report,
        onOpenPermissions = onOpenPermissions,
        onSubscribe = onOpenSubscribe,
        onFaq = onOpenFaq,
        onAppInfo = onOpenAppInfo,
        modifier = modifier,
        weatherRow = weatherRow,
        // 접근성 서비스가 켜져 있을 때만 켜진 모양이에요. 꺼져 있으면 P6 바텀시트를 띄워요(결정 134).
        // 켤 때 값은 먼저 켬으로 둬서, 서비스를 켜고 돌아오면 토글이 켜진 채로 보이고, 안 켜고 돌아오면 꺼진 채예요.
        powerGuard = powerOn && report.isGranted(AlarmPermission.PowerGuard),
        onPowerGuard = { on ->
            viewModel.setPowerGuardEnabled(on)
            if (on && !report.isGranted(AlarmPermission.PowerGuard)) {
                askPowerConsent = true
            }
        },
        nextAlarmShown = nextShown,
        onNextAlarmShown = viewModel::setNextAlarmShown,
        // 켤 때만 안내 시트를 한 번 띄우고, 끌 때는 바로 꺼요(plan-11-settings-menu 3절).
        externalOutput = external,
        onExternalOutput = { on -> if (on) askExternal = true else viewModel.setExternalOutput(false) },
    )
    if (askPowerConsent) {
        PowerGuardSheet(
            onAgree = {
                viewModel.agreePowerGuard()
                askPowerConsent = false
                PermissionSettings.open(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            },
            onLater = {
                askPowerConsent = false
                viewModel.setPowerGuardEnabled(false)
            },
        )
    }
    if (askExternal) {
        ExternalOutputSheet(
            onTurnOn = {
                viewModel.setExternalOutput(true)
                askExternal = false
            },
            onCancel = { askExternal = false },
        )
    }
}

@Composable
fun SettingsScreen(
    report: PermissionReport,
    onOpenPermissions: () -> Unit,
    modifier: Modifier = Modifier,
    onSubscribe: () -> Unit = {},
    onFaq: () -> Unit = {},
    onAppInfo: () -> Unit = {},
    weatherRow: @Composable (Modifier) -> Unit = {},
    powerGuard: Boolean = false,
    onPowerGuard: (Boolean) -> Unit = {},
    nextAlarmShown: Boolean = false,
    onNextAlarmShown: (Boolean) -> Unit = {},
    externalOutput: Boolean = false,
    onExternalOutput: (Boolean) -> Unit = {},
) {
    // ISS-197: 높이를 44로 묶으면 글자가 커져 두 줄이 될 때 둘째 줄이 잘려요. 44는 최소로만 둬요.
    val rowModifier = Modifier.heightIn(min = MorningDimens.sizeRowPlain)
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // 제목 줄은 위에 고정하고, 카드만 그 아래에서 스크롤돼요.
        MorningTopBar(title = stringResource(R.string.settings_title))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier.padding(
                    start = MorningDimens.layoutScreenMargin,
                    end = MorningDimens.layoutScreenMargin,
                    top = MorningDimens.space16,
                ),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
            ) {
                // 결정 271, 273(피그마 T1 `1974:40643`): 1차 출시는 무료라 구독 카드를 숨겨요. 2차 유료 때 다시 켜요.
                if (SubscriptionUi.enabled) SubscriptionBanner(onStart = onSubscribe)
                SettingsMainCard(
                    { PermissionNavRow(report, onOpenPermissions) },
                    {
                        ToggleRow(
                            label = stringResource(R.string.settings_power_guard),
                            on = powerGuard,
                            onChange = onPowerGuard,
                            modifier = rowModifier,
                        )
                    },
                )
                SettingsMainCard(
                    {
                        // '다음 알람 항상 표시'(결정 179, 시안 TSK-224). 처음 꺼짐.
                        ToggleRow(
                            label = stringResource(R.string.settings_next_alarm),
                            on = nextAlarmShown,
                            onChange = onNextAlarmShown,
                            modifier = rowModifier,
                        )
                    },
                    {
                        ToggleRow(
                            label = stringResource(R.string.settings_bt_output),
                            on = externalOutput,
                            onChange = onExternalOutput,
                            modifier = rowModifier,
                        )
                    },
                    { weatherRow(rowModifier) },
                )
                SettingsMainCard(
                    { NavRow(label = stringResource(R.string.settings_faq), onClick = onFaq) },
                    { NavRow(label = stringResource(R.string.settings_app_info), onClick = onAppInfo) },
                )
            }
            // 끝까지 내리면 마지막 카드가 하단 메뉴 위에 보여요.
            Spacer(Modifier.navigationBarsPadding().height(BottomNavSpace))
        }
    }
}

/**
 * 설정 메인 카드(피그마 `card/핵심` 등). 흰 카드, 모서리 20, 위아래 4. 줄마다 좌우 24, 위아래 8을 두고,
 * 둘째 줄부터 위에 카드 폭 전체 구분선(`border/divider`)을 그어요(결정 224).
 */
@Composable
private fun SettingsMainCard(vararg rows: @Composable () -> Unit) {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceCard, shape)
            .padding(vertical = MorningDimens.space4),
    ) {
        rows.forEachIndexed { index, row ->
            // ISS-199: 피그마는 줄 칸(60) 안 위쪽에 선을 그어요. 선을 줄 사이에 따로 두면 줄마다 1씩 밀려요.
            val divider = colors.borderDivider
            Box(
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (index > 0) {
                            Modifier.drawBehind {
                                val half = 1.dp.toPx() / 2f
                                drawLine(divider, Offset(0f, half), Offset(size.width, half), strokeWidth = 1.dp.toPx())
                            }
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = MorningDimens.layoutCardPadding, vertical = MorningDimens.space8),
            ) { row() }
        }
    }
}

/** 이름과 오른쪽 작은 토글만 있는 줄(피그마 Setting Row, 값 없음). */
@Composable
private fun ToggleRow(label: String, on: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier) {
    MorningSettingRow(
        label = label,
        value = null,
        state = if (on) SettingRowState.On else SettingRowState.Off,
        onCheckedChange = onChange,
        modifier = modifier,
    )
}

/** 카드 바깥 위 작은 묶음 이름(시안 T1, 실험실 카드와 같은 모양). */
@Composable
internal fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MorningDimens.space12)) {
        Text(
            text = title,
            style = MorningTheme.typography.captionMedium,
            color = MorningTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = MorningDimens.layoutCardPadding),
        )
        content()
    }
}

/** T1-4 이어폰, 블루투스 확인 창(피그마 `1363:17684`, ISS-163). 아래 시트가 아닌 가운데 다이얼로그예요. */
@Composable
private fun ExternalOutputSheet(onTurnOn: () -> Unit, onCancel: () -> Unit) {
    MorningDialog(
        title = stringResource(R.string.settings_bt_sheet_title),
        message = stringResource(R.string.settings_bt_sheet_msg),
        dismissLabel = stringResource(R.string.settings_bt_sheet_cancel),
        confirmLabel = stringResource(R.string.settings_bt_sheet_on),
        onDismiss = onCancel,
        onConfirm = onTurnOn,
        modifier = Modifier.testTag(EXTERNAL_OUTPUT_SHEET_TAG),
    )
}

internal const val EXTERNAL_OUTPUT_SHEET_TAG = "externalOutputSheet"

/** 카드 안 진입 줄 묶음. 줄끼리는 사이 없이 44 간격으로 붙어요(시안 줄 간격 44, 데모와 같음). */
@Composable
internal fun NavRows(content: @Composable () -> Unit) {
    Column { content() }
}

/**
 * '권한 점검' 한 줄(plan-11-settings-menu 1절, 4절). 필수 권한이 꺼졌거나 방해 금지 모드가 알람을 막고 있으면
 * 빨간 '확인이 필요해요', 아니면 값 없이 화살표만 보여요.
 */
@Composable
private fun PermissionNavRow(report: PermissionReport, onOpen: () -> Unit) {
    val attention = report.needsAttention || report.alarmsSilenced
    NavRow(
        label = stringResource(R.string.settings_permissions),
        value = if (attention) stringResource(R.string.settings_needs_attention) else null,
        valueError = attention,
        onClick = onOpen,
    )
}

/**
 * 피그마 Nav Row. 한 줄 44(`size/row-plain`), 오른쪽에 값과 chevron-right 16(사이 5).
 * [desc]가 있으면 라벨 아래 작은 설명을 달고 두 줄 높이가 돼요(방해 금지 모드 줄).
 * [valueError]면 값 앞에 홈 권한 띠와 같은 원형 느낌표(icon/circle-alert-filled, `iconMd`)를 달아요(12-05 사용자 지시).
 * [onClick]이 없으면 화살표 없이 값만 보여요(버전).
 */
@Composable
internal fun NavRow(
    label: String,
    onClick: (() -> Unit)?,
    value: String? = null,
    valueError: Boolean = false,
    desc: String? = null,
    external: Boolean = false,
) {
    val colors = MorningTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (desc == null) {
                    Modifier.heightIn(min = MorningDimens.sizeRowPlain)
                } else {
                    Modifier.heightIn(min = MorningDimens.sizeRowTall)
                },
            )
            .then(if (onClick != null) Modifier.morningClickable(haptic = null, onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NavRowGap),
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = label, style = MorningTheme.typography.bodyMedium, color = colors.textBody)
            if (desc != null) {
                Text(text = desc, style = MorningTheme.typography.captionMedium, color = colors.textSecondary)
            }
        }
        if (valueError) {
            // 홈 권한 띠(H2)와 같은 원형 느낌표: 같은 그림, 같은 크기, 같은 색(12-05 사용자 지시, 삼각형 대신).
            Box(Modifier.size(AlertIconSize)) {
                Icon(painterResource(R.drawable.ic_banner_alert_shape), null, tint = MorningFixedColors.DangerFill)
                Icon(painterResource(R.drawable.ic_banner_alert_mark), null, tint = MorningFixedColors.DangerOn)
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = MorningTheme.typography.captionMedium,
                color = colors.textSecondary,
            )
        }
        if (onClick != null) {
            // 앱 밖(메일 앱, 웹)으로 나가는 줄은 external-link(결정 201).
            Icon(
                if (external) Lucide.ExternalLink else Lucide.ChevronRight,
                null,
                Modifier.size(ChevronSize),
                tint = colors.textTertiary,
            )
        }
    }
}

/** 홈 권한 띠 아이콘(PermissionBanner BannerIcon)과 같은 크기. */
private val AlertIconSize = MorningDimens.iconMd

