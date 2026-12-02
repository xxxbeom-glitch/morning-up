package com.lumian.morningup.core.designsystem.component

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath

/**
 * Lucide 아이콘의 모양은 그대로 두고 선 굵기만 [width](24 칸 단위)로 바꿔요.
 * 피그마 아이콘 인스턴스를 키우면 선이 따로 정해져 있어서(예: 160에 선 8) 이것으로 맞춰요(ISS-112).
 */
fun ImageVector.withStroke(width: Float): ImageVector = rebuild("Stroke$width") { node ->
    PathStyle(fill = node.fill, stroke = node.stroke, strokeWidth = width)
}

/**
 * Lucide 아이콘을 선 없이 안쪽만 칠한 모양으로 바꿔요(피그마 `icon/pause-filled`처럼 '채움' 아이콘).
 * 색은 Icon의 tint가 덮어써요.
 */
fun ImageVector.fillOnly(): ImageVector = rebuild("FillOnly") {
    PathStyle(fill = SolidColor(Color.Black), stroke = null, strokeWidth = 0f)
}

/**
 * Lucide 아이콘의 선은 그대로 두고 안쪽도 같은 색으로 칠해요(피그마 `icon/shield-filled`, `icon/play`처럼 칠 + 선 2).
 * 색은 Icon의 tint가 덮어써요.
 */
fun ImageVector.filledWithStroke(): ImageVector = rebuild("Filled") { node ->
    PathStyle(fill = SolidColor(Color.Black), stroke = SolidColor(Color.Black), strokeWidth = node.strokeLineWidth)
}

private class PathStyle(
    val fill: Brush?,
    val stroke: Brush?,
    val strokeWidth: Float,
)

private fun ImageVector.rebuild(suffix: String, style: (VectorPath) -> PathStyle): ImageVector {
    val builder = ImageVector.Builder(
        name = "$name$suffix",
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight,
    )
    fun addAll(group: VectorGroup) {
        group.forEach { node ->
            when (node) {
                is VectorPath -> {
                    val s = style(node)
                    builder.addPath(
                        pathData = node.pathData,
                        pathFillType = node.pathFillType,
                        fill = s.fill,
                        stroke = s.stroke,
                        strokeLineWidth = s.strokeWidth,
                        strokeLineCap = node.strokeLineCap,
                        strokeLineJoin = node.strokeLineJoin,
                    )
                }
                is VectorGroup -> addAll(node)
            }
        }
    }
    addAll(root)
    return builder.build()
}
