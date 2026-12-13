package com.lumian.morningup.feature.settings

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.lumian.morningup.core.designsystem.component.MorningBlockingSheet
import com.lumian.morningup.core.designsystem.component.MorningButton
import com.lumian.morningup.core.designsystem.component.MorningToggle
import com.lumian.morningup.core.designsystem.component.MorningToggleSize
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningLightArea
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** 피그마 Sheet Header 손잡이 36x4, 닫기 32(아이콘 16). */
private val HandleWidth = 36.dp
private val HandleHeight = 4.dp
private val CloseSize = 32.dp
private val CloseIconSize = MorningDimens.iconSm

/** Motion Slot P6(`1515:15852`): 칸 높이 200, 안쪽 폰 화면 248x200(왼쪽 32, 위 26, 모서리 16). */
private val SlotHeight = 200.dp
private val ScreenWidth = 248.dp
private val ScreenLeft = 32.dp
private val ScreenTop = 26.dp
private val ScreenCorner = 16.dp
private val RowChevron = 14.dp
private val TapSize = 32.dp
private const val TAP_ALPHA = 0.2f

/** 한 바퀴 4초(피그마 타임라인). 아래 숫자는 바퀴 안 시각(ms)이에요. */
private const val LOOP_MS = 4000

/**
 * P6 전원 종료 방지 바텀시트(피그마 `1418:71758`, 결정 134, ISS-080). 손잡이, 왼쪽 제목과 닫기 X, 접근성 화면에서
 * '설치된 앱' → '이르나' 토글을 켜는 움직임, 안내 두 줄, '동의하고 설정 열기' 버튼 하나. X와 뒤로 가기는 [onLater]예요.
 */
@Composable
fun PowerGuardSheet(onAgree: () -> Unit, onLater: () -> Unit) {
    val colors = MorningTheme.colors
    MorningBlockingSheet(onBack = onLater, tag = POWER_GUARD_SHEET_TAG) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = MorningDimens.space12,
                    bottom = MorningDimens.space16,
                ),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space16),
        ) {
            Box(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(HandleWidth, HandleHeight)
                    .background(colors.controlTrackOff, CircleShape),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.power_sheet_title),
                    style = MorningTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                val closeLabel = stringResource(R.string.power_sheet_close)
                Box(
                    modifier = Modifier
                        .padding(start = MorningDimens.space12)
                        .size(CloseSize)
                        .clip(CircleShape)
                        .background(colors.backgroundIconCircle)
                        .morningClickable(haptic = null, role = Role.Button, onClick = onLater)
                        .semantics { contentDescription = closeLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.X, null, Modifier.size(CloseIconSize), tint = colors.textPrimary)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = MorningDimens.space24, end = MorningDimens.space24, top = MorningDimens.space4),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            PowerGuardMotion()
            Text(
                text = stringResource(R.string.power_sheet_msg),
                style = MorningTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        MorningButton(
            text = stringResource(R.string.power_sheet_agree),
            onClick = onAgree,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = MorningDimens.space16,
                    end = MorningDimens.space16,
                    top = MorningDimens.space24,
                    bottom = MorningDimens.space16,
                ),
        )
    }
}

/** 바퀴 안 한 점: 시각(ms), 값, 이 점에서 다음 점까지 가는 이징(피그마 키프레임의 이징). */
private class LoopKey(val at: Int, val value: Float, val easing: Easing = LinearEasing)

/** 0~1 사이 값을 [LOOP_MS] 바퀴로 되풀이해요. 이징은 피그마 `1515:15852` 키프레임 그대로예요(TSK-437). */
@Composable
private fun InfiniteTransition.loop(label: String, vararg keys: LoopKey): State<Float> = animateFloat(
    initialValue = keys.first().value,
    targetValue = keys.last().value,
    animationSpec = infiniteRepeatable(
        animation = keyframes {
            durationMillis = LOOP_MS
            keys.forEach { key -> key.value at key.at using key.easing }
        },
        repeatMode = RepeatMode.Restart,
    ),
    label = label,
)

/**
 * 접근성 설정 흉내 움직임(피그마 Motion Slot P6, 4초 반복). 화면이 나타나고, 손가락이 '설치된 앱'을 누르면
 * 다음 장으로 밀리고, 다시 '이르나' 토글을 누르면 켜져요. 움직임 줄이기가 켜져 있으면 마지막 장면(토글 켜짐)에 멈춰 있어요.
 */
@Composable
private fun PowerGuardMotion() {
    // 결정 276, TSK-512: 다크 화면에서도 이 칸은 라이트(피그마 다크 장의 Light 고정 칸).
    MorningLightArea {
        // 움직임 줄이기면 반복 시계를 만들지 않고 마지막 장면에 멈춰요(ISS-113).
        if (MorningTheme.reduceMotion) {
            PowerGuardScene(screenAlpha = 1f, page = 1f, press = 1f, toggleOn = 1f, taps = null)
            return@MorningLightArea
        }
        val t = rememberInfiniteTransition(label = "powerGuardMotion")
        // 화면: 0→250 나타남 out, 3700→4000 사라짐 in. 누름 칠: 950→1100 out. 장 넘김: 1250→1650 io. 토글: 2450→2650 out.
        val screenAlpha by t.loop(
            "screen",
            LoopKey(0, 0f, MorningMotion.EaseOut),
            LoopKey(250, 1f),
            LoopKey(3700, 1f, MorningMotion.EaseIn),
            LoopKey(LOOP_MS, 0f),
        )
        val press by t.loop(
            "press",
            LoopKey(0, 0f),
            LoopKey(950, 0f, MorningMotion.EaseOut),
            LoopKey(1100, 1f),
            LoopKey(4000, 1f),
        )
        val page by t.loop(
            "page",
            LoopKey(0, 0f),
            LoopKey(1250, 0f, MorningMotion.EaseInOut),
            LoopKey(1650, 1f),
            LoopKey(4000, 1f),
        )
        val toggleOn by t.loop(
            "toggle",
            LoopKey(0, 0f),
            LoopKey(2450, 0f, MorningMotion.EaseOut),
            LoopKey(2650, 1f),
            LoopKey(4000, 1f),
        )
        val tap1 = tapState(t, "tap1", start = 550, press = 950)
        val tap2 = tapState(t, "tap2", start = 1950, press = 2350)
        PowerGuardScene(screenAlpha, page, press, toggleOn, taps = tap1 to tap2)
    }
}

@Composable
private fun PowerGuardScene(
    screenAlpha: Float,
    page: Float,
    press: Float,
    toggleOn: Float,
    taps: Pair<TapState, TapState>?,
) {
    val colors = MorningTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(SlotHeight)
            .clip(RoundedCornerShape(MorningDimens.radiusCard))
            .background(colors.backgroundRaised),
    ) {
        Box(
            modifier = Modifier
                .offset(x = ScreenLeft, y = ScreenTop)
                .size(ScreenWidth, SlotHeight)
                .alpha(screenAlpha)
                .clip(RoundedCornerShape(ScreenCorner))
                .background(colors.surfaceCard),
        ) {
            Box(Modifier.offset(x = -ScreenWidth * page)) {
                AccessibilityPage(pressAlpha = press)
                InstalledAppsPage(
                    toggleOn = toggleOn,
                    modifier = Modifier.offset(x = ScreenWidth),
                )
            }
        }
        if (taps != null) {
            TapDot(taps.first, x = 204.dp, y = 114.dp)
            TapDot(taps.second, x = 230.dp, y = 76.dp)
        }
    }
}

private class TapState(val alpha: State<Float>, val scale: State<Float>, val travel: State<Float>)

@Composable
private fun tapState(t: InfiniteTransition, label: String, start: Int, press: Int): TapState = TapState(
    // 손가락 점(피그마 tap): 나타남, 사라짐, 눌림, 들어옴 모두 ease-out.
    alpha = t.loop(
        "$label-a",
        LoopKey(0, 0f),
        LoopKey(start, 0f, MorningMotion.EaseOut),
        LoopKey(start + 150, TAP_ALPHA),
        LoopKey(start + 700, TAP_ALPHA, MorningMotion.EaseOut),
        LoopKey(start + 950, 0f),
        LoopKey(LOOP_MS, 0f),
    ),
    scale = t.loop(
        "$label-s",
        LoopKey(0, 1f),
        LoopKey(press, 1f, MorningMotion.EaseOut),
        LoopKey(press + 100, 0.8f, MorningMotion.EaseOut),
        LoopKey(press + 350, 1f),
        LoopKey(LOOP_MS, 1f),
    ),
    travel = t.loop(
        "$label-m",
        LoopKey(0, 1f),
        LoopKey(start, 1f, MorningMotion.EaseOut),
        LoopKey(start + 350, 0f),
        LoopKey(LOOP_MS, 0f),
    ),
)

/** 손가락 점: 오른쪽 아래(20, 36)에서 제자리로 들어와 한 번 눌러요. */
@Composable
private fun TapDot(state: TapState, x: Dp, y: Dp) {
    val alpha by state.alpha
    val scale by state.scale
    val travel by state.travel
    Box(
        modifier = Modifier
            .offset(x = x + 20.dp * travel, y = y + 36.dp * travel)
            .size(TapSize)
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
            }
            .background(MorningTheme.colors.textPrimary, CircleShape),
    )
}

/** 첫 장: '접근성' 머리와 세 줄(시인성 향상, 설치된 앱, 고급 설정). '설치된 앱' 줄은 눌리면 옅게 칠해져요. */
@Composable
private fun AccessibilityPage(pressAlpha: Float) {
    val colors = MorningTheme.colors
    Box(Modifier.size(ScreenWidth, SlotHeight)) {
        PageHeader(stringResource(R.string.power_motion_accessibility))
        Box(
            Modifier
                .offset(x = 8.dp, y = 84.dp)
                .size(232.dp, 40.dp)
                .alpha(pressAlpha)
                .background(colors.backgroundRaised, RoundedCornerShape(8.dp)),
        )
        MenuRow(stringResource(R.string.power_motion_visibility), y = 55.dp, strong = false)
        MenuRow(stringResource(R.string.power_motion_installed), y = 95.dp, strong = true)
        MenuRow(stringResource(R.string.power_motion_advanced), y = 135.dp, strong = false)
    }
}

/** 둘째 장: '설치된 앱' 머리, 이르나 아이콘과 이름, 작은 토글(꺼짐에서 켜짐으로). */
@Composable
private fun InstalledAppsPage(toggleOn: Float, modifier: Modifier = Modifier) {
    val colors = MorningTheme.colors
    Box(modifier.size(ScreenWidth, SlotHeight)) {
        PageHeader(stringResource(R.string.power_motion_installed))
        Image(
            painter = painterResource(R.drawable.ic_power_sheet_app_icon),
            contentDescription = null,
            modifier = Modifier
                .offset(x = 16.dp, y = 52.dp)
                .size(28.dp),
        )
        Text(
            text = stringResource(R.string.power_motion_app_name),
            style = MorningTheme.typography.bodySmallStrong,
            color = colors.textPrimary,
            modifier = Modifier.offset(x = 52.dp, y = 57.dp),
        )
        val toggleModifier = Modifier.offset(x = 196.dp, y = 56.dp)
        MorningToggle(checked = false, onCheckedChange = {}, modifier = toggleModifier, size = MorningToggleSize.Small)
        MorningToggle(
            checked = true,
            onCheckedChange = {},
            modifier = toggleModifier.alpha(toggleOn),
            size = MorningToggleSize.Small,
        )
    }
}

@Composable
private fun PageHeader(title: String) {
    val colors = MorningTheme.colors
    Icon(
        Lucide.ChevronLeft,
        null,
        Modifier
            .offset(x = 12.dp, y = 14.dp)
            .size(16.dp),
        tint = colors.textPrimary,
    )
    Text(
        text = title,
        style = MorningTheme.typography.bodySmallStrong,
        color = colors.textPrimary,
        modifier = Modifier.offset(x = 34.dp, y = 13.dp),
    )
}

@Composable
private fun MenuRow(label: String, y: Dp, strong: Boolean) {
    val colors = MorningTheme.colors
    Text(
        text = label,
        style = if (strong) MorningTheme.typography.bodySmallStrong else MorningTheme.typography.bodySmall,
        color = colors.textPrimary,
        modifier = Modifier.offset(x = 16.dp, y = y),
    )
    Icon(
        Lucide.ChevronRight,
        null,
        Modifier
            .offset(x = 218.dp, y = y + 2.dp)
            .size(RowChevron),
        tint = colors.textTertiary,
    )
}

internal const val POWER_GUARD_SHEET_TAG = "powerGuardSheet"
