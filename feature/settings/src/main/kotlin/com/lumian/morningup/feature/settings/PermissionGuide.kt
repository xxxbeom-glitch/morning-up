package com.lumian.morningup.feature.settings

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ExternalLink
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningToggle
import com.lumian.morningup.core.designsystem.component.MorningToggleSize
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionReport

/*
 * T2 '알람 권한 체크하기' 부품(피그마 T2 1583:20251, Accordion Card, Permission Row Compact, ISS-129, TSK-440)과
 * T2-2 단계 안내 시트 몸체(1414:48525, 48657, 48793).
 */

/** 접는 카드 머리 줄 아래 12 + 카드 아래 8(펼친 내용 아래 12와 합쳐 카드 아래 20). */
private val CardBottomRest = MorningDimens.space8

/** 선 버튼 바깥 열기 아이콘(12-06 M-5). */
private val ExternalLinkSize = 14.dp

/** Permission Row Compact: 높이 20, 상태 칸 44(왼쪽 4). */
private val CompactRowHeight = 20.dp
private val StatusSlotWidth = 44.dp

/** 단계 번호 원 22. */
private val StepNumberSize = 22.dp

/** 시트 머리 닫기 원 32. */
private val SheetCloseSize = 32.dp

/**
 * 접는 카드(피그마 Accordion Card): `surface/card`, `radius/card`, `shadow/card`, 안쪽 위아래 20 좌우 24.
 * 머리 줄(`Title/Medium` + 오른쪽 chevron 16)을 누르면 펴지고 접혀요. 펼치면 `primary/default` 1 테두리.
 * 접힘 높이 64, 펼친 내용 아래 20이에요.
 */
@Composable
internal fun AccordionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    status: PermissionCardStatus? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MorningTheme.colors
    val reduceMotion = MorningTheme.reduceMotion
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    val chevronTurn by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion),
        label = "accordionChevron",
    )
    val openLabel = stringResource(if (expanded) R.string.t2_expanded else R.string.t2_collapsed)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .morningShadow(MorningShadows.card, shape)
            .background(colors.surfaceCard, shape)
            .then(if (expanded) Modifier.border(1.dp, colors.primaryDefault, shape) else Modifier)
            .clip(shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .morningClickable(haptic = null, scaleOnPress = false, onClick = onToggle)
                .semantics { stateDescription = openLabel }
                .padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = MorningDimens.space20,
                    // 12-06 M-9: 펼치면 제목과 내용 사이 16(question 아래 4 더함, 부품 `1418:75449`).
                    bottom = if (expanded) MorningDimens.space16 else MorningDimens.space12,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            Text(
                text = title,
                style = MorningTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            if (status != null) StatusLabel(status)
            Icon(
                Lucide.ChevronDown,
                null,
                Modifier
                    .size(MorningDimens.iconSm)
                    .rotate(chevronTurn),
                tint = colors.textTertiary,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(MorningMotion.spatial<IntSize>(MorningMotion.SpatialDefault, reduceMotion)) +
                fadeIn(MorningMotion.effects(MorningMotion.EffectsDefault)),
            exit = shrinkVertically(MorningMotion.spatial<IntSize>(MorningMotion.SpatialDefault, reduceMotion)) +
                fadeOut(MorningMotion.effects(MorningMotion.EffectsFast)),
        ) {
            Column(
                modifier = Modifier.padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    bottom = MorningDimens.space12,
                ),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
                content = content,
            )
        }
        Spacer(Modifier.height(CardBottomRest))
    }
}

/**
 * 필수 권한 한 줄(피그마 Permission Row Compact): 높이 20, 제목 `Body/Medium` `text/body`,
 * 오른쪽 상태 칸 44(왼쪽 4)에 작은 토글. 줄이나 토글을 누르면 [onClick].
 */
@Composable
internal fun CompactPermissionRow(
    permission: AlarmPermission,
    report: PermissionReport,
    onClick: () -> Unit,
) {
    val granted = report.isGranted(permission)
    val state = stringResource(if (granted) R.string.permission_granted else R.string.permission_not_granted)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(CompactRowHeight)
            .morningClickable(haptic = null, scaleOnPress = false, onClick = onClick)
            .semantics { stateDescription = state },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(spec(permission).title),
            style = MorningTheme.typography.bodyMedium,
            color = MorningTheme.colors.textBody,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .padding(start = MorningDimens.space4)
                .size(StatusSlotWidth, CompactRowHeight),
            contentAlignment = Alignment.CenterEnd,
        ) {
            MorningToggle(
                checked = granted,
                onCheckedChange = { onClick() },
                size = MorningToggleSize.Small,
            )
        }
    }
}

/** 단계 줄 묶음(피그마 Accordion Step): 번호 원 22(`primary/subtle`, `Caption/Strong` `primary/text`) + 글 `Body/Medium` `text/body`, 사이 8. */
@Composable
internal fun GuideSteps(
    steps: List<Int>,
    rowGap: Dp,
    modifier: Modifier = Modifier,
    numberGap: Dp = MorningDimens.space8,
) {
    val colors = MorningTheme.colors
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(rowGap)) {
        steps.forEachIndexed { i, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(numberGap)) {
                Box(
                    modifier = Modifier
                        .size(StepNumberSize)
                        .background(colors.primarySubtle, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (i + 1).toString(),
                        style = MorningTheme.typography.captionStrong,
                        color = colors.primaryText,
                    )
                }
                Text(
                    text = stringResource(step),
                    style = MorningTheme.typography.bodyMedium,
                    color = colors.textBody,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * 선 버튼(피그마 button/line `1418:75447`): 글 폭에 맞춤, `radius/chip`, `border/default` 1, 안쪽 8/12, `Body/Small Strong`
 * `text/primary`. 12-06 M-5: 글 오른쪽 4 띄워 Lucide external-link 14(글과 같은 색, `1892:86`).
 */
@Composable
internal fun GuideLineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusChip)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, colors.borderDefault, shape)
            .morningClickable(haptic = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = MorningDimens.space12, vertical = MorningDimens.space8),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = text, style = MorningTheme.typography.bodySmallStrong, color = colors.textPrimary)
            Spacer(Modifier.width(MorningDimens.space4))
            Icon(Lucide.ExternalLink, null, Modifier.size(ExternalLinkSize), tint = colors.textPrimary)
        }
    }
}

/**
 * 접는 카드 펼친 안내(피그마 Guide): 움직임 칸 280x184 → 단계 → (있으면) 한 줄 설명 → (있으면) 선 버튼, 사이 12, 맨 아래 4.
 * 한 줄 설명은 `Body/Small` `text/secondary`(Accordion Card `1418:75467` note, TSK-494).
 */
@Composable
internal fun GuideContent(
    steps: List<Int>,
    motion: @Composable () -> Unit,
    @StringRes note: Int? = null,
    @StringRes buttonLabel: Int? = null,
    onButton: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = MorningDimens.space4),
        verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
    ) {
        motion()
        GuideSteps(steps, rowGap = MorningDimens.space12)
        if (note != null) {
            Text(
                text = stringResource(note),
                style = MorningTheme.typography.bodySmall,
                color = MorningTheme.colors.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // 12-06 M-5: 앱이 못 읽는 카드의 '했어요' 버튼은 지웠어요.
        if (buttonLabel != null) {
            // ISS-212: 피그마 T2 펼침 `1378:10798`은 위 글에서 선 버튼까지 16이라 사이 12에 4를 더해요.
            GuideLineButton(
                stringResource(buttonLabel),
                onButton,
                modifier = Modifier.padding(top = MorningDimens.space4),
            )
        }
    }
}

/**
 * T2 카드 제목 오른쪽 상태(12-04 메모 4). 앱이 읽을 수 있는 카드는 [Done], [Needed],
 * 앱이 못 읽는 카드(수면 모드)는 [Manual], '했어요'를 누르면 [Checked].
 */
internal enum class PermissionCardStatus(@StringRes val label: Int) {
    Done(R.string.t2_status_done),
    Needed(R.string.t2_status_needed),
    Manual(R.string.t2_status_manual),
    Checked(R.string.t2_status_checked),
}

/**
 * 상태 표시(12-05 FB-24-2 A안, 시안 1861:38860): 라벨 글을 걷고 해야 할 곳([PermissionCardStatus.Needed])에만
 * 빨간 느낌표(icon/circle-alert-filled 20: `status/error` 원에 흰 느낌표)를 둬요. 완료, 직접 확인, 확인함은 아무것도 없어요.
 */
@Composable
private fun StatusLabel(status: PermissionCardStatus) {
    if (status != PermissionCardStatus.Needed) return
    val fill = MorningTheme.colors.statusError
    val label = stringResource(status.label)
    Canvas(
        modifier = Modifier
            .size(AlertIconSize)
            .testTag("$PERMISSION_STATUS_TAG${status.name}")
            .semantics { contentDescription = label },
    ) {
        // 피그마 24칸 기준: 원 반지름 10(r 9 + 선 1), 느낌표 선 2, 줄 (12,8)-(12,12), 점 (12,16).
        val unit = size.minDimension / ALERT_GRID
        drawCircle(color = fill, radius = unit * ALERT_RADIUS)
        val x = center.x
        val stroke = unit * 2f
        drawLine(Color.White, Offset(x, unit * 8f), Offset(x, unit * 12f), stroke, StrokeCap.Round)
        drawLine(Color.White, Offset(x, unit * 16f), Offset(x + unit * 0.01f, unit * 16f), stroke, StrokeCap.Round)
    }
}

private val AlertIconSize = 20.dp
private const val ALERT_GRID = 24f
private const val ALERT_RADIUS = 10f

/** 상태 라벨 태그 앞부분(시험용). */
internal const val PERMISSION_STATUS_TAG = "t2Status_"

/** T2-2 시트 한 장의 내용: 제목, 단계, 버튼 글, 움직임. */
internal data class StepSheetSpec(
    @StringRes val title: Int,
    val steps: List<Int>,
    @StringRes val confirm: Int,
    val motion: @Composable () -> Unit,
)

/** 필수 권한 중 꺼져 있으면 T2-2 시트를 먼저 보여 주는 셋(알림, 전체 화면 알림, 다른 앱 위에 표시). */
internal fun stepSheetFor(permission: AlarmPermission): StepSheetSpec? = when (permission) {
    AlarmPermission.Notifications -> StepSheetSpec(
        title = R.string.permission_notifications,
        steps = listOf(R.string.t2s_notifications_step1, R.string.t2s_notifications_step2),
        confirm = R.string.t2s_allow,
        motion = { NotificationsSheetMotion() },
    )
    AlarmPermission.FullScreen -> StepSheetSpec(
        title = R.string.permission_full_screen,
        steps = listOf(R.string.t2s_open_step1, R.string.t2s_full_screen_step2, R.string.t2s_back_step3),
        confirm = R.string.t2s_open_settings,
        motion = { SheetCaptureSlides(FullScreenShots) },
    )
    AlarmPermission.Overlay -> StepSheetSpec(
        title = R.string.permission_overlay,
        steps = listOf(R.string.t2s_open_step1, R.string.t2s_overlay_step2, R.string.t2s_back_step3),
        confirm = R.string.t2s_open_settings,
        motion = { SheetCaptureSlides(OverlayShots) },
    )
    else -> null
}

/**
 * T2-2 시트 몸체(피그마 1414:48525 등): 머리(왼쪽 `Title/Large`, 오른쪽 닫기 원 32), 20 아래 움직임 칸 312x200,
 * 12 아래 단계(줄 사이 12), 24 아래 버튼 하나(좌우 8 넓게). 손잡이와 판은 MorningModalSheet가 그려요.
 */
@Composable
internal fun ColumnScope.StepSheetBody(spec: StepSheetSpec, onConfirm: () -> Unit, onClose: () -> Unit) {
    val colors = MorningTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(spec.title),
            style = MorningTheme.typography.titleLarge,
            color = colors.textPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        val closeLabel = stringResource(R.string.power_sheet_close)
        Box(
            modifier = Modifier
                .padding(start = MorningDimens.space12)
                .size(SheetCloseSize)
                .clip(CircleShape)
                .background(colors.backgroundIconCircle)
                .morningClickable(haptic = null, role = Role.Button, onClick = onClose)
                .semantics { contentDescription = closeLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.X, null, Modifier.size(MorningDimens.iconSm), tint = colors.textPrimary)
        }
    }
    // ISS-213: 피그마 T2-2 `1414:48525`는 닫기 원 아래 20에 움직임 칸, 단계 사이 12, 번호 원과 글 사이 10이에요.
    Spacer(Modifier.height(MorningDimens.space20))
    spec.motion()
    Spacer(Modifier.height(MorningDimens.space12))
    GuideSteps(spec.steps, rowGap = MorningDimens.space12, numberGap = MorningDimens.space10)
    Spacer(Modifier.height(MorningDimens.space24))
    MorningButton(
        text = stringResource(spec.confirm),
        onClick = onConfirm,
        modifier = Modifier
            .fillMaxWidth()
            .bleed(FooterBleed)
            .testTag(STEP_SHEET_CONFIRM_TAG),
    )
}

internal const val STEP_SHEET_CONFIRM_TAG = "t2StepSheetConfirm"
