package com.lumian.morningup.feature.ring

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lumian.morningup.core.model.CrazyMode


/**
 * 지연 해제 시트 '미리보기'(FB-07, 결정 266, 기획 1-4). 캐치미 미리보기([TrickPreviewScreen])와 같은 소리 없는 D0에
 * 고른 지연 시간 그대로 버튼이 잠겼다 켜져요. 켜진 버튼을 누르면 바로 시트로 돌아가요(12-06 메모 17).
 * [delaySeconds]가 '안 함'(0)이면 첫 값 5초로 보여 줘요.
 */
@Composable
fun ZombiePreviewScreen(delaySeconds: Int, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val lock = remember {
        val seconds = CrazyMode.normalizeReleaseDelay(delaySeconds).takeIf { it > 0 } ?: CrazyMode.RELEASE_DELAY_FIRST
        ReleaseLock(seconds, System.currentTimeMillis())
    }
    TrickPreviewScreen(trick = null, onClose = onClose, modifier = modifier, releaseLock = lock)
}
