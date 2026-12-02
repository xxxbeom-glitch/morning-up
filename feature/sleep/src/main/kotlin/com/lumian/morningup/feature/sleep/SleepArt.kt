@file:Suppress("MagicNumber") // 피그마 art 원색과 타일 그림 자리 자체가 데이터예요.

package com.lumian.morningup.feature.sleep

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.lumian.morningup.core.ui.SoftOvals

/*
 * 잠들기 그림 색(피그마 `art/sleep`, `art/sleep-thumb`, `art/shader` 원색 모음, ISS-118).
 * Z1 `220:1507`, Z2 `220:3350`은 확정 구역에 있고 장 자체를 Dark 모드로 고정한 '늘 어두운' 화면이에요(라이트 앱에서도 같음).
 */

/** Z1 바탕 `art/sleep/0B0E1E` 0 → `0E0C13` 0.55 → `0E0C13` 1. */
internal val LoungeTop = Color(0xFF0B0E1E)
internal val LoungeBottom = Color(0xFF0E0C13)
internal const val LOUNGE_MID = 0.55f

/** Z1 아래 흐림 `art/sleep/0E0C13` 0% → 92%(0.55) → 100%. */
internal val LoungeFade = listOf(
    0f to LoungeBottom.copy(alpha = 0f),
    0.55f to LoungeBottom.copy(alpha = 0.92f),
    1f to LoungeBottom,
)

/** Z1 빛 덩어리(360x800 기준 왼쪽 위 x, y, 폭, 높이, 흐림, 색). 모두 100%. */
internal class Glow(val x: Float, val y: Float, val w: Float, val h: Float, val blur: Float, val color: Color)

internal val LoungeGlows = listOf(
    Glow(-120f, -80f, 340f, 300f, 90f, Color(0xFF1E2E66)), // glow/남색
    Glow(170f, 120f, 300f, 260f, 100f, Color(0xFF4A2C6E)), // glow/보라
    Glow(-60f, 520f, 320f, 260f, 110f, Color(0xFF3A2238)), // glow/자두
)

/** Z1 타일 아래 그림자 `art/sleep-thumb/0A0D1A` 0% → 65%(타일 150 중 아래 90). */
internal val TileShade = listOf(Color(0x000A0D1A), Color(0xA60A0D1A))

/** 타일 얼룩 자리 4가지(피그마 타일 150 기준 왼쪽 위 x, y, 지름). 바탕 그라데이션 방향도 같이 바뀌어요. */
internal enum class TileLayout(val blobs: List<Triple<Float, Float, Float>>, val from: Offset, val to: Offset) {
    A(
        listOf(Triple(53.6f, -53.6f, 139.3f), Triple(-53.6f, 53.6f, 128.6f), Triple(42.9f, 75f, 107.1f)),
        Offset(0f, 1f),
        Offset(1f, 0f),
    ),
    B(
        listOf(Triple(-42.9f, -32.1f, 139.3f), Triple(64.3f, 42.9f, 128.6f), Triple(-10.7f, 96.4f, 107.1f)),
        Offset(0.18f, 1f),
        Offset(0.82f, 0f),
    ),
    C(
        listOf(Triple(64.3f, 53.6f, 139.3f), Triple(-42.9f, -32.1f, 128.6f), Triple(21.4f, -64.3f, 107.1f)),
        Offset(0.3f, 1f),
        Offset(0.7f, 0f),
    ),
    D(
        listOf(Triple(-10.7f, -53.6f, 139.3f), Triple(53.6f, 64.3f, 128.6f), Triple(-64.3f, 53.6f, 107.1f)),
        Offset(0.1f, 1f),
        Offset(0.9f, 0f),
    ),
}

/**
 * 트랙 하나의 그림. [thumb]는 타일 바탕 `art/sleep-thumb` 2색(0 → 1), [shader]는 얼룩 `art/shader` 3색(피그마 순서),
 * [blur]는 타일 150 기준 얼룩 흐림, [breath]는 Z2 숨 빛 색(피그마에 있는 빗소리만, 나머지는 첫 얼룩 색을 밝게).
 */
internal class SleepArt(
    val thumb: Pair<Color, Color>,
    val shader: List<Color>,
    val layout: TileLayout,
    val blur: Float = 36.16f,
    val breath: Color? = null,
)

private fun art(
    t0: Long,
    t1: Long,
    s0: Long,
    s1: Long,
    s2: Long,
    layout: TileLayout,
    blur: Float = 36.16f,
    breath: Long? = null,
) =
    SleepArt(Color(t0) to Color(t1), listOf(Color(s0), Color(s1), Color(s2)), layout, blur, breath?.let { Color(it) })

private const val BLUR_LATE = 38.84f

/** 피그마 Z1 타일 16개(`tile/빗소리` `220:1533` 등). 타일 이름과 트랙 id는 같은 자리끼리 짝지었어요. */
internal val SleepArts: Map<String, SleepArt> = mapOf(
    "night_rain" to art(0xFF1B2A4A, 0xFF2E6F8E, 0xFF7FB8E6, 0xFFB39DDB, 0xFF3FA7A0, TileLayout.A, breath = 0xFFA0CDF0),
    "waves" to art(0xFF0F3550, 0xFF1F8A9A, 0xFF7EE0D6, 0xFF3E5BC2, 0xFFC7F0FF, TileLayout.B),
    "forest_birds" to art(0xFF1E3A2E, 0xFF5C8A5A, 0xFFE8C27A, 0xFF9FD39B, 0xFFF2A68C, TileLayout.C),
    "campfire" to art(0xFF2A1420, 0xFFB5452E, 0xFFFFB35C, 0xFFE0567A, 0xFFFFD9A0, TileLayout.D),
    // 깊은 밤 바탕 끝 색은 `fixed/plus-button-2`(#120E2E 다음 색)이에요.
    "deep_night" to art(0xFF120E2E, 0xFF3A2A7A, 0xFF7A5CFF, 0xFFE07AC8, 0xFF2B4FA8, TileLayout.A),
    "cloud_walk" to art(0xFF3A4A86, 0xFF9A8FD6, 0xFFFFC4E1, 0xFFA7D8FF, 0xFFF5E6FF, TileLayout.B),
    "slow_breath" to art(0xFF1E4A4A, 0xFF6A7FC8, 0xFFB4F0D8, 0xFFD6B8FF, 0xFF8FD6FF, TileLayout.C),
    "starry_field" to art(0xFF0C1230, 0xFF2A3570, 0xFFFFE08A, 0xFF6E7BFF, 0xFFC8A4FF, TileLayout.D),
    "quiet_room" to art(0xFF1A2236, 0xFF4A5E8E, 0xFFB8C7FF, 0xFF8E7CC3, 0xFFE2D4F0, TileLayout.A),
    "moon_walk" to art(0xFF1C2A3E, 0xFF6C88A8, 0xFFF4EBD0, 0xFF9CC3E6, 0xFFC9B6E4, TileLayout.B),
    "dawn_waltz" to art(0xFF1E2440, 0xFF7A6FB0, 0xFFF2C6D8, 0xFF8FB4E8, 0xFF5A4E9A, TileLayout.C, BLUR_LATE),
    "rain_sonata" to art(0xFF16283A, 0xFF4F7EA0, 0xFFBFE3F2, 0xFF9A8FD0, 0xFF2E5E7A, TileLayout.D, BLUR_LATE),
    "two_am" to art(0xFF1F2E36, 0xFF5E6E8A, 0xFFE8A87C, 0xFF7EC4B8, 0xFFC38FB0, TileLayout.C), // tile/빗속 창가
    "slow_afternoon" to art(0xFF4A2340, 0xFFE07A5F, 0xFFFFD38A, 0xFFF4A3B4, 0xFF9B6FD1, TileLayout.D), // tile/늦은 오후
    "alley_cafe" to art(0xFF2E1E1A, 0xFF9A6A4E, 0xFFF2C48A, 0xFFC77A6A, 0xFF6E8A7A, TileLayout.C, BLUR_LATE),
    "night_bus" to art(0xFF141A30, 0xFF4A3A6E, 0xFFFF9E7A, 0xFF5A7AE0, 0xFFE07AB0, TileLayout.D, BLUR_LATE),
)

private val FallbackArt = SleepArts.getValue("night_rain")

internal fun sleepArt(id: String): SleepArt = SleepArts[id] ?: FallbackArt

private const val TILE = 150f

/** Z1 타일 그림: 바탕 2색 그라데이션 위에 얼룩 3개를 흐리게 얹어요(피그마 `thumbnail`). */
internal fun DrawScope.drawTileArt(art: SleepArt, soft: SoftOvals) {
    val unit = size.width / TILE
    drawRect(
        Brush.linearGradient(
            listOf(art.thumb.first, art.thumb.second),
            start = Offset(size.width * art.layout.from.x, size.height * art.layout.from.y),
            end = Offset(size.width * art.layout.to.x, size.height * art.layout.to.y),
        ),
    )
    art.layout.blobs.forEachIndexed { i, (x, y, d) ->
        soft.draw(this, art.shader[i], Offset(x * unit, y * unit), Size(d * unit, d * unit), art.blur * unit)
    }
}
