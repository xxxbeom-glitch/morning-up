package com.lumian.morningup.feature.settings

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.lumian.morningup.core.designsystem.component.MorningSettingsCard
import com.lumian.morningup.core.designsystem.component.MorningTopBar
import com.lumian.morningup.core.designsystem.theme.MorningDimens
import com.lumian.morningup.core.designsystem.theme.MorningTheme

/** FAQ 노션 공개 페이지(웹에 게시, 12-05). 주소는 여기 한 곳에만 둬요. */
const val FAQ_URL = "https://pointy-snowplow-dd6.notion.site/42db0422190d817bbb1cc9b77c9fdfc2"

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
 * T6 자주 묻는 질문(결정 267, 12-05 사용자 "노션도 faq에 넣도록"). 머리 줄 아래에 노션 FAQ 페이지를 앱 안 WebView로
 * 열어요. 노션 안의 다른 글로 가도 앱 안에 머물고, 뒤로는 노션 안에서 먼저 돌아간 뒤 설정으로 나가요.
 * 인터넷이 없어 첫 페이지를 못 불러오면 가운데에 안내 한 줄만 보여요.
 */
@Composable
fun FaqPage(onBack: () -> Unit, modifier: Modifier = Modifier, url: String = FAQ_URL) {
    var offline by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    BackHandler(enabled = canGoBack) { webView?.goBack() }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MorningTheme.colors.backgroundBase)
            .statusBarsPadding(),
    ) {
        MorningTopBar(
            title = stringResource(R.string.settings_faq),
            onBack = { if (canGoBack) webView?.goBack() else onBack() },
            backContentDescription = stringResource(R.string.settings_back),
        )
        Box(Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        // 처음부터 화면 크기로 둬야 노션 본문이 빈 높이로 그려지지 않아요.
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        @SuppressLint("SetJavaScriptEnabled") // 노션 페이지는 스크립트로 그려져요.
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                                canGoBack = view.canGoBack()
                            }

                            override fun onReceivedError(
                                view: WebView,
                                request: WebResourceRequest,
                                error: WebResourceError,
                            ) {
                                if (request.isForMainFrame) offline = true
                            }
                        }
                        loadUrl(url)
                        webView = this
                    }
                },
            )
            if (offline) FaqOffline()
        }
    }
}

/** 인터넷이 없어 FAQ를 못 불러왔을 때 바탕 위 가운데 한 줄. */
@Composable
internal fun FaqOffline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(MorningTheme.colors.backgroundBase), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.settings_faq_offline),
            style = MorningTheme.typography.bodyMedium,
            color = MorningTheme.colors.textSecondary,
        )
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
