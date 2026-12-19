package com.lumian.morningup.core.alarm

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import com.lumian.morningup.core.model.engine.ClockAnchor
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** 지금 폰 시계의 기준점. 알 수 없으면 null이고, 그러면 시계 변경을 따라가지 않아요(ISS-238). */
fun interface ClockAnchorSource {
    fun current(): ClockAnchor?
}

class SystemClockAnchorSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val now: NowProvider,
) : ClockAnchorSource {
    override fun current(): ClockAnchor? {
        // 켠 횟수를 모르면 다시 켠 것과 시계 변경을 구분할 수 없어요.
        val boots = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
        if (boots < 0) return null
        return ClockAnchor(now.millis() - SystemClock.elapsedRealtime(), boots)
    }
}
