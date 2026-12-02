package com.lumian.morningup.feature.settings

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Lucide
import com.lumian.morningup.core.designsystem.component.MorningSettingsCard
import com.lumian.morningup.core.designsystem.component.MorningTabChip
import com.lumian.morningup.core.designsystem.component.MorningTabChipRow
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.motion.MorningMotion
import com.lumian.morningup.core.designsystem.motion.morningClickable
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

private val ChevronSize = MorningDimens.iconSm
private const val OPEN_ROTATION = 180f

private const val APACHE_2 = "https://www.apache.org/licenses/LICENSE-2.0"

/**
 * 앱에 넣은 오픈소스: 이름, 줄 오른쪽 라이선스 값, 누르면 여는 라이선스 전문 주소.
 * 새로 가져오면 여기에 한 줄 더해요(dev-plan '오픈소스는 T5에 바로 적어요').
 */
private val Licenses = listOf(
    Triple("Pretendard", "OFL 1.1", "https://github.com/orioncactus/pretendard/blob/main/LICENSE"),
    Triple("Lucide Icons", "ISC", "https://lucide.dev/license"),
    Triple("AndroidX", "Apache 2.0", APACHE_2),
    Triple("Jetpack Compose", "Apache 2.0", APACHE_2),
    Triple("Dagger Hilt", "Apache 2.0", APACHE_2),
    Triple("Kotlin", "Apache 2.0", APACHE_2),
    Triple("Timber", "Apache 2.0", APACHE_2),
)

/** 공통 틀: 회색 바탕, Top Bar Back, 아래로 넘기는 카드 묶음(카드형 규칙). */
@Composable
private fun InfoFrame(title: String, onBack: () -> Unit, modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MorningTheme.colors.backgroundBase)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        MorningTopBar(title = title, onBack = onBack, backContentDescription = stringResource(R.string.settings_back))
        Column(
            modifier = Modifier.padding(
                start = MorningDimens.layoutScreenMargin,
                end = MorningDimens.layoutScreenMargin,
                top = MorningDimens.space16,
                bottom = MorningDimens.space32,
            ),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.layoutCardGap),
        ) { content() }
    }
}

/**
 * T5 오픈소스 라이선스(피그마 `141:1818`). 카드 하나에 제목과 설명 한 줄(Card Header Subtitle), 그 아래 Nav Row로 이름과 라이선스 값을
 * 적어요. 줄을 누르면 그 라이선스 전문을 브라우저로 열어요.
 */
@Composable
fun LicensesPage(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    InfoFrame(stringResource(R.string.settings_licenses), onBack, modifier) {
        // 피그마 Card Header Type=Subtitle(`1686:20425`): 제목 Title/Medium, 아래 4에 설명 Body/Small text/secondary.
        MorningSettingsCard(
            title = stringResource(R.string.licenses_card),
            subtitle = stringResource(R.string.licenses_card_desc),
        ) {
            NavRows {
                Licenses.forEach { (name, license, url) ->
                    NavRow(label = name, value = license, onClick = { runCatching { uriHandler.openUri(url) } })
                }
            }
        }
    }
}

/** FAQ 답 아래 글자 버튼이 여는 곳(plan-11-faq 1절). */
enum class FaqTarget { None, Permissions, DndGuide }

private data class FaqItem(val question: Int, val answer: Int, val target: FaqTarget = FaqTarget.None)

private val FaqNotRinging = listOf(
    FaqItem(R.string.faq_a1_q, R.string.faq_a1_a, FaqTarget.Permissions),
    FaqItem(R.string.faq_a2_q, R.string.faq_a2_a, FaqTarget.DndGuide),
    FaqItem(R.string.faq_a3_q, R.string.faq_a3_a, FaqTarget.Permissions),
    FaqItem(R.string.faq_a4_q, R.string.faq_a4_a, FaqTarget.Permissions),
    FaqItem(R.string.faq_a5_q, R.string.faq_a5_a, FaqTarget.Permissions),
    FaqItem(R.string.faq_a6_q, R.string.faq_a6_a, FaqTarget.Permissions),
    FaqItem(R.string.faq_a7_q, R.string.faq_a7_a),
    FaqItem(R.string.faq_a8_q, R.string.faq_a8_a),
    FaqItem(R.string.faq_a9_q, R.string.faq_a9_a),
)

private val FaqPermissions = listOf(
    FaqItem(R.string.faq_b1_q, R.string.faq_b1_a),
    FaqItem(R.string.faq_b2_q, R.string.faq_b2_a),
    FaqItem(R.string.faq_b3_q, R.string.faq_b3_a),
    FaqItem(R.string.faq_b4_q, R.string.faq_b4_a),
    FaqItem(R.string.faq_b5_q, R.string.faq_b5_a),
    FaqItem(R.string.faq_b6_q, R.string.faq_b6_a, FaqTarget.DndGuide),
    FaqItem(R.string.faq_b7_q, R.string.faq_b7_a),
    FaqItem(R.string.faq_b8_q, R.string.faq_b8_a),
)

private val FaqFeatures = listOf(
    FaqItem(R.string.faq_c1_q, R.string.faq_c1_a),
    FaqItem(R.string.faq_c2_q, R.string.faq_c2_a),
    FaqItem(R.string.faq_c3_q, R.string.faq_c3_a),
    FaqItem(R.string.faq_c4_q, R.string.faq_c4_a),
    FaqItem(R.string.faq_c5_q, R.string.faq_c5_a),
    FaqItem(R.string.faq_c6_q, R.string.faq_c6_a),
    FaqItem(R.string.faq_c7_q, R.string.faq_c7_a),
)

/** T6 위 탭 세 개(알람 문제, 권한, 기능). */
private enum class FaqTab(val title: Int, val items: List<FaqItem>) {
    NotRinging(R.string.faq_group_not_ringing, FaqNotRinging),
    Permissions(R.string.faq_group_permissions, FaqPermissions),
    Features(R.string.faq_group_features, FaqFeatures),
}

private val FaqCardShape = RoundedCornerShape(MorningDimens.radiusCard)
private val FaqLineButtonShape = RoundedCornerShape(MorningDimens.radiusButton)
private val FaqOpenBorder = 1.dp
private val FaqTabPaddingVertical = MorningDimens.space6
private val FaqCardPaddingVertical = MorningDimens.space6
private val FaqQuestionPaddingVertical = MorningDimens.space14

/**
 * T6 자주 묻는 질문(피그마 `1455:51623`, TSK-288, ISS-131). 위에 Tab Chip 3개(알람 문제, 권한, 기능)로 묶음을 고르고,
 * 아래는 질문마다 카드 한 장이에요. 질문은 'Q.' + Title/Medium, 펼치면 카드 테두리가 primary 1이 되고
 * 답 아래 테두리 버튼('알람 권한 체크하기 열기', T2-1)이 있어요. 맨 아래 '답을 못 찾았어요'는 문의하기로 가요.
 */
@Composable
fun FaqPage(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPermissions: () -> Unit = {},
    onOpenDndGuide: () -> Unit = {},
    onNotFound: () -> Unit = {},
) {
    val open: (FaqTarget) -> Unit = { target ->
        when (target) {
            FaqTarget.Permissions -> onOpenPermissions()
            FaqTarget.DndGuide -> onOpenDndGuide()
            FaqTarget.None -> Unit
        }
    }
    var tab by rememberSaveable { mutableStateOf(FaqTab.NotRinging) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MorningTheme.colors.backgroundBase)
            .statusBarsPadding(),
    ) {
        MorningTopBar(
            title = stringResource(R.string.settings_faq),
            onBack = onBack,
            backContentDescription = stringResource(R.string.settings_back),
        )
        MorningTabChipRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MorningDimens.layoutScreenMargin, vertical = FaqTabPaddingVertical),
            horizontalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            FaqTab.entries.forEach { entry ->
                MorningTabChip(
                    label = stringResource(entry.title),
                    selected = tab == entry,
                    onClick = { tab = entry },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = MorningDimens.layoutScreenMargin,
                    end = MorningDimens.layoutScreenMargin,
                    top = MorningDimens.space16,
                    bottom = MorningDimens.space32,
                ),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space12),
        ) {
            tab.items.forEach { item ->
                key(item.question) {
                    FaqCard(
                        question = stringResource(item.question),
                        answer = stringResource(item.answer),
                        action = when (item.target) {
                            FaqTarget.Permissions -> stringResource(R.string.faq_open_permissions)
                            FaqTarget.DndGuide -> stringResource(R.string.faq_open_dnd)
                            FaqTarget.None -> null
                        },
                        onAction = { open(item.target) },
                    )
                }
            }
            MorningSettingsCard(title = null) {
                NavRows { NavRow(label = stringResource(R.string.faq_not_found), onClick = onNotFound) }
            }
        }
    }
}

/** 질문 카드 한 장(피그마 `card/…` + FAQ Question `1686:20468`). 누르면 펼치고 접어요. */
@Composable
private fun FaqCard(question: String, answer: String, action: String?, onAction: () -> Unit) {
    var open by rememberSaveable(question) { mutableStateOf(false) }
    val colors = MorningTheme.colors
    val typography = MorningTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceCard, FaqCardShape)
            .border(FaqOpenBorder, if (open) colors.primaryDefault else Color.Transparent, FaqCardShape)
            .clip(FaqCardShape)
            .animateContentSize(
                MorningMotion.spatial(MorningMotion.SpatialDefault, reduceMotion = MorningTheme.reduceMotion),
            )
            .padding(vertical = FaqCardPaddingVertical),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .morningClickable(haptic = null, role = Role.Button) { open = !open }
                .padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    top = FaqQuestionPaddingVertical,
                    // 펼치면 질문과 답 사이 12(피그마 faq 틀 gap 12), 접으면 아래 14.
                    bottom = if (open) MorningDimens.space12 else FaqQuestionPaddingVertical,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.faq_q_mark),
                    style = typography.titleMedium,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.width(MorningDimens.space4))
                Text(text = question, style = typography.titleMedium, color = colors.textPrimary)
            }
            Spacer(Modifier.width(MorningDimens.space12))
            Icon(
                Lucide.ChevronDown,
                null,
                Modifier.size(ChevronSize).rotate(if (open) OPEN_ROTATION else 0f),
                tint = colors.textTertiary,
            )
        }
        if (open) {
            Column(
                modifier = Modifier.padding(
                    start = MorningDimens.space24,
                    end = MorningDimens.space24,
                    bottom = FaqQuestionPaddingVertical,
                ),
                verticalArrangement = Arrangement.spacedBy(MorningDimens.space16),
            ) {
                Text(text = answer, style = typography.bodySmall, color = colors.textSecondary)
                if (action != null) {
                    Text(
                        text = action,
                        style = typography.bodySmallStrong,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .clip(FaqLineButtonShape)
                            .border(FaqOpenBorder, colors.borderDefault, FaqLineButtonShape)
                            .morningClickable(haptic = null, role = Role.Button, onClick = onAction)
                            .padding(horizontal = MorningDimens.space12, vertical = MorningDimens.space8),
                    )
                }
            }
        }
    }
}

/**
 * T1-5 앱 정보(피그마 `1363:17484`, 결정 203, 211). 카드 하나에 오픈소스 라이선스, 문의하기(메일 앱), 이용약관,
 * 개인정보 처리방침(웹), 버전. 약관 두 줄은 주소가 정해지기 전에는 숨겨요. '저작권' 줄은 보여 줄 글이 아직 없어서 숨겨요.
 */
@Composable
fun AppInfoPage(
    versionName: String,
    onBack: () -> Unit,
    onLicenses: () -> Unit,
    onSupport: () -> Unit,
    modifier: Modifier = Modifier,
    onTerms: (() -> Unit)? = null,
    onPrivacy: (() -> Unit)? = null,
) {
    InfoFrame(stringResource(R.string.settings_app_info), onBack, modifier) {
        MorningSettingsCard(title = null) {
            NavRows {
                NavRow(label = stringResource(R.string.settings_licenses), onClick = onLicenses)
                NavRow(label = stringResource(R.string.settings_support), onClick = onSupport, external = true)
                if (onTerms != null) {
                    NavRow(label = stringResource(R.string.settings_terms), onClick = onTerms, external = true)
                }
                if (onPrivacy != null) {
                    NavRow(label = stringResource(R.string.settings_privacy), onClick = onPrivacy, external = true)
                }
                NavRow(label = stringResource(R.string.settings_version), value = versionName, onClick = null)
            }
        }
    }
}
