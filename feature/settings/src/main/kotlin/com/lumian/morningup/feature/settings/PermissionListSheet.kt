package com.lumian.morningup.feature.settings

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumian.morningup.core.alarm.PermissionSettings
import com.lumian.morningup.core.designsystem.component.MorningBlockingSheet
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningButtonStyle
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionBanner
import com.lumian.morningup.core.model.PermissionReport
import com.lumian.morningup.core.model.isFixed
import com.lumian.morningup.core.model.offPermissions

/**
 * 꺼진 권한 목록 시트 H2-11(피그마 `1537:20494`, 시트 `1540:12679`, TSK-452, 사용자 C안). 홈 합친 띠 H2-10의 '켜기'를 누르면 떠요.
 * 연 순간 꺼져 있던 권한만 줄로 보이고(켜고 와도 줄은 남고 토글만 켜져요), 줄을 누르면 그 권한의 폰 설정으로 가요.
 * 생김새는 PL2 1단계와 같아요: 위 32, 헤드 `Title/Large` 가운데, 목록(위 24, 양옆 16, 사이 8), 아래 '다음'(위 16, 양옆 16, 아래 8).
 * '다음'은 줄이 다 켜져야 눌리고 누르면 닫혀요. 폰 뒤로 가기로도 닫혀요.
 */
@Composable
fun PermissionListSheet(onClose: () -> Unit, viewModel: SettingsViewModel) {
    val report by viewModel.report.collectAsStateWithLifecycle()
    val rows = rememberSaveable { ArrayList(report.offPermissions.map { it.name }) }.map(AlarmPermission::valueOf)
    if (rows.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val context = LocalContext.current
    val open = rememberPermissionOpener(viewModel)
    // 폰 설정에서 돌아오면 다시 확인해 토글을 실제 상태로 바꿔요.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refresh()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    MorningBlockingSheet(onBack = onClose, tag = PERMISSION_LIST_SHEET_TAG) {
        PermissionListContent(
            rows = rows,
            report = report,
            onRow = { permission -> openListRow(context, report, permission, open) },
            onNext = onClose,
        )
    }
}

/** 배터리가 '제한'이면 앱 정보, 방해 금지는 기기 방해 금지 설정, 나머지는 '권한' 화면과 같은 곳을 열어요. */
private fun openListRow(
    context: Context,
    report: PermissionReport,
    permission: AlarmPermission,
    open: (AlarmPermission) -> Boolean,
): Boolean = when {
    permission == AlarmPermission.Battery && report.backgroundRestricted ->
        PermissionSettings.open(context, PermissionSettings.appDetails(context))
    permission == AlarmPermission.DoNotDisturb -> openBannerTarget(context, PermissionBanner.AlarmsSilenced)
    permission == AlarmPermission.ExactAlarm -> openBannerTarget(context, PermissionBanner.ExactAlarm)
    else -> open(permission)
}

/** H2-11 줄 이름과 설명(피그마 `1540:12679`). 나머지는 PL2 줄 문구 그대로예요. */
private fun listRowTexts(permission: AlarmPermission): Pair<Int, Int> = when (permission) {
    AlarmPermission.ExactAlarm -> R.string.permission_exact to R.string.pl_exact_desc
    AlarmPermission.DoNotDisturb -> R.string.pl_dnd to R.string.pl_dnd_desc
    else -> rowTexts(permission)
}

@Composable
internal fun PermissionListContent(
    rows: List<AlarmPermission>,
    report: PermissionReport,
    onRow: (AlarmPermission) -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(top = MorningDimens.space32)) {
        Text(
            text = stringResource(R.string.pl_required_title),
            style = MorningTheme.typography.titleLarge,
            color = MorningTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MorningDimens.space24)
                .semantics { heading() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = MorningDimens.space16, end = MorningDimens.space16, top = MorningDimens.space24),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            rows.forEach { permission ->
                StepRow(permission, report.isFixed(permission), listRowTexts(permission)) { onRow(permission) }
            }
        }
        val ready = rows.all(report::isFixed)
        MorningButton(
            text = stringResource(R.string.pl_next),
            onClick = onNext,
            enabled = ready,
            modifier = Modifier
                .padding(
                    start = MorningDimens.space16,
                    end = MorningDimens.space16,
                    top = MorningDimens.space16,
                    bottom = MorningDimens.space8,
                )
                .testTag(PL_LIST_NEXT_TAG),
            style = if (ready) MorningButtonStyle.Primary else MorningButtonStyle.Muted,
        )
    }
}

const val PERMISSION_LIST_SHEET_TAG = "permissionListSheet"
internal const val PL_LIST_NEXT_TAG = "plListNext"
