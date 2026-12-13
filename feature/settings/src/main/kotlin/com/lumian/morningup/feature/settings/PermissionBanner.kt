package com.lumian.morningup.feature.settings

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.lumian.morningup.core.alarm.PermissionSettings
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningFixedColors
import com.lumian.morningup.core.designsystem.theme.MorningShadows
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.designsystem.theme.morningShadow
import com.lumian.morningup.core.model.AlarmPermission
import com.lumian.morningup.core.model.PermissionBanner

private val BannerIcon = MorningDimens.iconMd

/** 피그마 H2-1 버튼 안쪽 여백(좌우 14, 위아래 6). */
private val ActionPaddingH = MorningDimens.space14
private val ActionPaddingV = MorningDimens.space6

/** 피그마 Permission Banner 제목과 설명 사이 2. */
private val TextGap = MorningDimens.space2

/** 배너 문구(결정 120): 제목, 설명(H2-1처럼 없을 수 있음), 오른쪽 버튼. */
private data class BannerTexts(val title: Int, val description: Int?, val action: Int)

private fun texts(banner: PermissionBanner): BannerTexts = when (banner) {
    PermissionBanner.BatteryRestricted ->
        BannerTexts(R.string.banner_restricted, R.string.banner_restricted_desc, R.string.banner_turn_on)
    PermissionBanner.AlarmsSilenced ->
        BannerTexts(R.string.banner_silenced, R.string.banner_silenced_desc, R.string.banner_view)
    PermissionBanner.ExactAlarm ->
        BannerTexts(R.string.banner_exact, R.string.banner_exact_desc, R.string.banner_turn_on)
    PermissionBanner.NotificationsAndOverlay ->
        BannerTexts(R.string.banner_both, null, R.string.banner_turn_on)
    PermissionBanner.Notifications ->
        BannerTexts(R.string.banner_notifications, R.string.banner_notifications_desc, R.string.banner_turn_on)
    PermissionBanner.Overlay ->
        BannerTexts(R.string.banner_overlay, R.string.banner_overlay_desc, R.string.banner_turn_on)
    PermissionBanner.FullScreen ->
        BannerTexts(R.string.banner_full_screen, R.string.banner_full_screen_desc, R.string.banner_turn_on)
    PermissionBanner.Battery ->
        BannerTexts(R.string.banner_battery, R.string.banner_battery_desc, R.string.banner_release)
}

/**
 * H2 권한 경고 배너(피그마 H2-1 `686:11729`, H2-2 `686:11777`, H2-3 `686:11825`, H2-5 `686:11921`, 다크 `816:10092` 줄).
 * 홈 맨 위 흰 카드(`surface/card`, 모서리 `radius/card`)에 빨간 칠 원 경고(icon/circle-alert-filled, TSK-367, 383), 제목, 설명,
 * 오른쪽 파란 버튼 '켜기'(배터리는 '풀기', 방해 금지는 '보기'). 모든 띠가 H2-1 버튼형이에요(TSK-386, ISS-101).
 * 배너 어디를 눌러도 나중용 권한 시트 PL2를 열어요([onClick], 결정 120, 129 보충 5). 시트가 없는 배너는
 * [openBannerTarget]으로 기기 설정을 열어요. 더 걸린 것이 있으면([more] > 0) 합친 띠 H2-10이에요.
 */
@Composable
fun PermissionBanner(banner: PermissionBanner, onClick: () -> Unit, modifier: Modifier = Modifier, more: Int = 0) {
    val (title, description, action) = texts(banner)
    val colors = MorningTheme.colors
    val shape = RoundedCornerShape(MorningDimens.radiusCard)
    Row(
        modifier = modifier
            .testTag(PERMISSION_BANNER_TAG)
            .fillMaxWidth()
            .morningShadow(MorningShadows.card, shape)
            .background(colors.surfaceCard, shape)
            .morningClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = MorningDimens.space20, vertical = MorningDimens.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MorningDimens.space12),
    ) {
        // 피그마 icon/circle-alert-filled: `status/error-fill` 칠 원 안에 `status/on-error` 느낌표.
        Box(Modifier.size(BannerIcon)) {
            Icon(painterResource(R.drawable.ic_banner_alert_shape), null, tint = MorningFixedColors.DangerFill)
            Icon(painterResource(R.drawable.ic_banner_alert_mark), null, tint = MorningFixedColors.DangerOn)
        }
        // H2-10(피그마 `1537:20357`, TSK-452, 사용자 C안): 꺼진 것이 2개 이상이면 띠 하나 '권한 n개가 꺼져 있어요'
        // + '알람이 울리지 않을 수 있어요' + 버튼형 '켜기'. 1개면 그 권한 띠 그대로(H2-12).
        val merged = more > 0
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TextGap)) {
            Text(
                text = if (merged) stringResource(R.string.banner_merged, more + 1) else stringResource(title),
                style = MorningTheme.typography.bodyMediumStrong,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = when {
                merged -> stringResource(R.string.banner_merged_desc)
                description != null -> stringResource(description)
                else -> null
            }
            if (sub != null) {
                // 피그마 홈 권한 띠 모음(`1702:31768`, TSK-385): 제목과 설명 각각 한 줄. 넘치면 말줄임(…)으로 끝내요(ISS-142).
                Text(
                    text = sub,
                    style = MorningTheme.typography.captionMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        // 피그마 H2-1 button/켜기(`1537:20021`): 높이 32, 안쪽 위아래 6 좌우 14, 모서리 `radius/chip`,
        // `primary/default` 칠, `Body/Medium Strong` `primary/on`. 누르면 배너 전체와 같은 일을 해요.
        // 알림, 다른 앱 위 표시, 전체 화면 알림, 절전 예외 띠(H2-2, H2-2 비상구, H2-3, H2-4, H2-5)는 버튼을 넣으면
        // 설명이 잘려서 피그마도 글 링크형('켜기', '풀기' `primary/text` 글)으로 둬요(design-system 11-29, ISS-142).
        if (!merged && banner in LinkBanners) {
            Text(
                text = stringResource(action),
                style = MorningTheme.typography.bodyMediumStrong,
                // 피그마 글 링크 '켜기', '풀기'는 `primary/text`(라이트 #0A5DD0, 다크 #B9D4FD, TSK-512).
                color = colors.primaryText,
                maxLines = 1,
                softWrap = false,
            )
        } else {
            Text(
                text = stringResource(if (merged) R.string.banner_turn_on else action),
                style = MorningTheme.typography.bodyMediumStrong,
                color = colors.primaryOn,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .background(colors.primaryDefault, RoundedCornerShape(MorningDimens.radiusChip))
                    .padding(horizontal = ActionPaddingH, vertical = ActionPaddingV),
            )
        }
    }
}

/** 글 링크형 동작을 쓰는 띠(피그마 H2-2~H2-5). */
private val LinkBanners = setOf(
    PermissionBanner.Notifications,
    PermissionBanner.Overlay,
    PermissionBanner.FullScreen,
    PermissionBanner.Battery,
)

const val PERMISSION_BANNER_TAG = "permissionBanner"

/**
 * 시트가 없는 배너를 눌렀을 때 여는 화면. 배터리 '제한'은 앱 정보(배터리 항목이 거기 있어요), 정확한 알람은
 * 그 권한 화면, 방해 금지는 기기 방해 금지 설정이에요(T2-1 안내 화면이 생기면 그리로 바꿔요).
 * 열 것이 없거나 못 열면 false예요.
 */
fun openBannerTarget(context: Context, banner: PermissionBanner): Boolean {
    val intent = when (banner) {
        PermissionBanner.BatteryRestricted -> PermissionSettings.appDetails(context)
        PermissionBanner.ExactAlarm -> PermissionSettings.intentFor(context, AlarmPermission.ExactAlarm)
        PermissionBanner.AlarmsSilenced -> Intent(ZEN_MODE_SETTINGS)
        else -> return false
    }
    return PermissionSettings.open(context, intent)
}

/** 기기 방해 금지 설정 화면(공개 상수가 없어 이름으로 열어요. 없으면 앱 정보로 가요). */
private const val ZEN_MODE_SETTINGS = "android.settings.ZEN_MODE_SETTINGS"
