package com.lumian.morningup.core.alarm.ring

import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingSession

/**
 * 울림 화면(app의 RingActivity)이 지금 보이는지(onStart~onStop). 같은 프로세스 안이라 값 하나로 충분해요.
 * 전에는 '우리 앱이 맨 앞'만 보고 울림 화면이 떴다고 여겨, 앱 홈이 보일 때도 깨우기 알림을 지웠어요(ISS-189).
 */
object RingScreenPresence {
    @Volatile
    var visible: Boolean = false
        private set

    fun started() {
        visible = true
    }

    fun stopped() {
        visible = false
    }

    /**
     * 앱(홈)을 열었을 때 울림 화면으로 보내야 하는 울림인지(ISS-188). 울리는 중, 미션 중, W2/W3를 묻는 중이에요.
     * 통화로 멈춘 확인과 쉬는 중, 기다림은 보내지 않아요.
     */
    fun needsScreen(session: RingSession?): Boolean {
        val phase = session?.phase ?: return false
        return phase == RingPhase.Ringing || phase == RingPhase.InMission ||
            (phase.isAsking && session.pausedLeftMillis == null)
    }
}
