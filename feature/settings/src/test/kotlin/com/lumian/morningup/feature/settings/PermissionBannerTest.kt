package com.lumian.morningup.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.lumian.morningup.core.designsystem.theme.MorningTheme
import com.lumian.morningup.core.model.PermissionBanner
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** H2-6, H2-7, H2-8 배너 글과 '그 밖에 n개 더'(결정 143, TSK-177 답 7, 시안 TSK-220). */
@RunWith(RobolectricTestRunner::class)
class PermissionBannerTest {
    @get:Rule
    val compose = createComposeRule()

    private var clicks = 0

    private fun show(banner: PermissionBanner, more: Int = 0) = compose.setContent {
        MorningTheme(darkTheme = false, reduceMotion = true) {
            PermissionBanner(banner, onClick = { clicks++ }, more = more)
        }
    }

    @Test
    fun twoOrMore_showsMergedBanner() {
        // H2-10(TSK-452): 꺼진 것이 3개면 '권한 3개가 꺼져 있어요' + 버튼형 '켜기'.
        show(PermissionBanner.AlarmsSilenced, more = 2)
        compose.onNodeWithText("권한 3개가 꺼져 있어요").assertExists()
        compose.onNodeWithText("알람이 울리지 않을 수 있어요").assertExists()
        compose.onNodeWithText("켜기").performClick()
        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun silenced_alone_showsView() {
        show(PermissionBanner.AlarmsSilenced)
        compose.onNodeWithText("방해 금지가 알람 소리를 막아요").assertExists()
        compose.onNodeWithText("보기").performClick()
        assertThat(clicks).isEqualTo(1)
    }

    @Test
    fun restricted_alone_hasNoMore() {
        show(PermissionBanner.BatteryRestricted)
        compose.onNodeWithText("배터리가 '제한'으로 되어 있어요").assertExists()
        compose.onNodeWithText("알람이 울리지 않을 수 있어요").assertExists()
        compose.onNodeWithText("켜기").assertExists()
    }

    @Test
    fun exactAlarm_texts() {
        show(PermissionBanner.ExactAlarm)
        compose.onNodeWithText("알람이 몇 분 늦게 울릴 수 있어요").assertExists()
        compose.onNodeWithText("'정확한 알람'을 켜 주세요").assertExists()
    }

    /** ISS-142: 글자 크기 2.0에서도 다섯 띠의 제목, 설명이 한 줄 말줄임으로 끝나고 글 링크와 겹치지 않아요. */
    @Test
    fun bigFont_singleBanners_ellipsizeOneLine_andKeepLink() {
        val cases = listOf(
            PermissionBanner.Notifications to ("알림이 꺼져 있어요" to "알람 화면과 '미션 포기' 알림이 안 뜰 수 있어요"),
            PermissionBanner.FullScreen to ("'전체 화면 알림'이 꺼져 있어요" to "잠금 화면에서 알람 창이 바로 안 뜰 수 있어요"),
            PermissionBanner.Overlay to ("'다른 앱 위에 표시'가 꺼져 있어요" to "홈 버튼을 누르면 알람 화면이 사라질 수 있어요"),
            PermissionBanner.Battery to ("배터리 사용 제한이 켜져 있어요" to "절전 때문에 알람이 울리지 않을 수 있어요"),
            PermissionBanner.BatteryRestricted to ("배터리가 '제한'으로 되어 있어요" to "알람이 울리지 않을 수 있어요"),
        )
        var current by mutableStateOf(cases.first().first)
        compose.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
                MorningTheme(darkTheme = false, reduceMotion = true) {
                    Box(Modifier.width(328.dp)) { PermissionBanner(current, onClick = {}) }
                }
            }
        }
        for ((banner, texts) in cases) {
            current = banner
            compose.waitForIdle()
            val (title, sub) = texts
            for (text in listOf(title, sub)) {
                val layout = layoutOf(text)
                assertThat(layout.lineCount).isEqualTo(1)
                // 넘치면 끝이 말줄임이어야 해요(그냥 잘리면 안 돼요). Robolectric은 말줄임 결과를 안 그려서 설정으로 봐요.
                assertWithMessage(text).that(layout.layoutInput.maxLines).isEqualTo(1)
                assertWithMessage(text).that(layout.layoutInput.overflow).isEqualTo(TextOverflow.Ellipsis)
            }
            val action = if (banner == PermissionBanner.Battery) "풀기" else "켜기"
            val link = compose.onNodeWithText(action, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val subBounds = compose.onNodeWithText(sub, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val bannerBounds = compose.onNodeWithTag(PERMISSION_BANNER_TAG).getUnclippedBoundsInRoot()
            assertThat((link.right - link.left).value).isGreaterThan(0f)
            assertThat(subBounds.right.value).isAtMost(link.left.value)
            assertThat(link.right.value).isAtMost(bannerBounds.right.value)
        }
    }

    private fun layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val node = compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        node.config[SemanticsActions.GetTextLayoutResult].action!!(results)
        return results.first()
    }
}
