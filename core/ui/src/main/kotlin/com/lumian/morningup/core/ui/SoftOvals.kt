package com.lumian.morningup.core.ui

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * 피그마 레이어 흐림(또는 그림자 흐림)을 먹인 타원(하늘 빛 덩어리, 해와 달 halo, 별 빛 번짐, 잠들기 빛 등).
 * 피그마 흐림 값 r은 표준편차 r/2예요(SVG로 내보내면 stdDeviation r/2).
 *
 * API 26~27의 하드웨어 캔버스는 BlurMaskFilter를 무시해서, 흰 타원을 소프트웨어 비트맵에 미리 흐려 두고
 * 그릴 때 색만 입혀요. 흐린 모양은 작게 만들어 키워도 티가 안 나서, 표준편차가 [MAX_SIGMA_PX]쯤 되게 줄여 만들어요.
 * 같은 크기와 흐림은 한 번만 만들어요(크기가 매 프레임 바뀌는 모양에는 쓰지 않아요).
 */
class SoftOvals {
    private class Entry(val image: ImageBitmap, val pad: Float)

    private val cache = HashMap<Triple<Int, Int, Int>, Entry>()

    /** [topLeft], [size]는 흐리기 전 타원 자리예요. [blur]는 피그마 흐림 값(px). */
    fun draw(scope: DrawScope, color: Color, topLeft: Offset, size: Size, blur: Float, alpha: Float = 1f) {
        if (size.width <= 0f || size.height <= 0f) return
        val entry = cache.getOrPut(Triple(size.width.roundToInt(), size.height.roundToInt(), blur.roundToInt())) {
            make(size, blur)
        }
        val pad = entry.pad
        scope.drawImage(
            image = entry.image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(entry.image.width, entry.image.height),
            dstOffset = IntOffset((topLeft.x - pad).roundToInt(), (topLeft.y - pad).roundToInt()),
            dstSize = IntSize((size.width + pad * 2).roundToInt(), (size.height + pad * 2).roundToInt()),
            alpha = alpha,
            colorFilter = ColorFilter.tint(color),
        )
    }

    /** 가운데 [center], 지름 [diameter]인 흐린 원. */
    fun drawCircle(scope: DrawScope, color: Color, center: Offset, diameter: Float, blur: Float, alpha: Float = 1f) {
        val r = diameter / 2
        draw(scope, color, Offset(center.x - r, center.y - r), Size(diameter, diameter), blur, alpha)
    }

    private fun make(size: Size, blur: Float): Entry {
        val sigma = blur / 2f
        val pad = sigma * SIGMA_SPAN
        val scale = if (sigma > MAX_SIGMA_PX) MAX_SIGMA_PX / sigma else 1f
        val w = ceil((size.width + pad * 2) * scale).toInt().coerceAtLeast(1)
        val h = ceil((size.height + pad * 2) * scale).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            val s = sigma * scale
            // Skia는 흐림 반경을 sigma = 0.57735 × r + 0.5로 바꿔요. 그 식을 거꾸로 써요.
            if (s > SKIA_SIGMA_BIAS) {
                maskFilter = BlurMaskFilter((s - SKIA_SIGMA_BIAS) / SKIA_SIGMA_SCALE, BlurMaskFilter.Blur.NORMAL)
            }
        }
        val left = pad * scale
        android.graphics.Canvas(bitmap).drawOval(
            RectF(left, left, left + size.width * scale, left + size.height * scale),
            paint,
        )
        return Entry(bitmap.asImageBitmap(), pad)
    }

    private companion object {
        const val MAX_SIGMA_PX = 8f
        const val SIGMA_SPAN = 3f
        const val SKIA_SIGMA_SCALE = 0.57735f
        const val SKIA_SIGMA_BIAS = 0.5f
    }
}

@Composable
fun rememberSoftOvals(): SoftOvals = remember { SoftOvals() }
