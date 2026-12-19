package com.lumian.morningup.feature.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lumian.morningup.core.designsystem.component.MorningSettingsCard
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** FAQ 노션 공개 페이지(웹에 게시, 12-05). 주소는 여기 한 곳에만 둬요. */
const val FAQ_URL = "https://pointy-snowplow-dd6.notion.site/42db0422190d817bbb1cc9b77c9fdfc2"

/**
 * T6 자주 묻는 질문(12-05 사용자 "faq 노션은 외부링크 열기로"). 앱 안 화면 없이 폰 기본 브라우저로 노션 FAQ를 열어요.
 * 열 앱이 없으면 아무 일도 하지 않아요.
 */
fun openFaqExternally(context: Context, url: String = FAQ_URL) = openInBrowser(context, url)

/** 개인정보 처리방침 공개 페이지(TSK-527). 스토어에 적은 주소와 같아요. 주소는 여기 한 곳에만 둬요. */
const val PRIVACY_URL = "https://irna-plz.cc/privacy/"

/** T1-5 '개인정보 처리방침' 줄. 폰 기본 브라우저로 열고, 열 앱이 없으면 아무 일도 하지 않아요. */
fun openPrivacyExternally(context: Context) = openInBrowser(context, PRIVACY_URL)

private fun openInBrowser(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // 브라우저가 없는 폰: 조용히 넘어가요.
    }
}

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

/**
 * T1-5 앱 정보(12-05 FB-28-2, 시안 1861:39039). 구독 관리처럼 가운데 앱 로고 72, 16 아래 앱 이름(`Headline/Large`),
 * 8 아래 '버전 1.0.0'(`Body/Medium` `text/secondary`), 32 아래 줄마다 작은 카드(사이 8, 위아래 4, 그림자 없음).
 * 순서는 문의하기(메일 앱), 이용약관, 개인정보 처리방침(웹), 오픈소스 라이선스, 저작권이에요.
 * 이용약관과 저작권은 주소나 글이 정해지기 전에는 숨겨요. 개인정보 처리방침은 [openPrivacyExternally]로 열어요(TSK-527).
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
    onCopyright: (() -> Unit)? = null,
) {
    val colors = MorningTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundBase)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        MorningTopBar(
            title = stringResource(R.string.settings_app_info),
            onBack = onBack,
            backContentDescription = stringResource(R.string.settings_back),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = MorningDimens.space32),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.img_app_info_logo),
                contentDescription = null,
                modifier = Modifier.size(AppLogoSize),
            )
            Spacer(Modifier.height(MorningDimens.space16))
            Text(
                text = stringResource(R.string.power_motion_app_name),
                style = MorningTheme.typography.headlineLarge,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(MorningDimens.space8))
            Text(
                text = stringResource(R.string.settings_version_value, versionName),
                style = MorningTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Column(
            modifier = Modifier.padding(
                start = MorningDimens.layoutScreenMargin,
                end = MorningDimens.layoutScreenMargin,
                top = MorningDimens.space32,
                bottom = MorningDimens.space32,
            ),
            verticalArrangement = Arrangement.spacedBy(MorningDimens.space8),
        ) {
            InfoRowCard {
                NavRow(label = stringResource(R.string.settings_support), onClick = onSupport, external = true)
            }
            if (onTerms != null) {
                InfoRowCard {
                    NavRow(label = stringResource(R.string.settings_terms), onClick = onTerms, external = true)
                }
            }
            if (onPrivacy != null) {
                InfoRowCard {
                    NavRow(label = stringResource(R.string.settings_privacy), onClick = onPrivacy, external = true)
                }
            }
            InfoRowCard { NavRow(label = stringResource(R.string.settings_licenses), onClick = onLicenses) }
            if (onCopyright != null) {
                InfoRowCard { NavRow(label = stringResource(R.string.settings_copyright), onClick = onCopyright) }
            }
        }
    }
}

/** 앱 정보 줄 하나를 담는 작은 카드: `surface/card`, 모서리 `radius/card`, 좌우 24 위아래 4, 그림자 없음. */
@Composable
private fun InfoRowCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(MorningDimens.radiusCard))
            .background(MorningTheme.colors.surfaceCard)
            .padding(horizontal = MorningDimens.space24, vertical = MorningDimens.space4),
    ) { content() }
}

private val AppLogoSize = 72.dp
