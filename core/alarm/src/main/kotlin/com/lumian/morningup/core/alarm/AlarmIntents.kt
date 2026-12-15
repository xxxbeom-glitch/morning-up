package com.lumian.morningup.core.alarm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.IntentCompat
import com.lumian.morningup.core.alarm.receiver.AlarmFireReceiver
import com.lumian.morningup.core.alarm.receiver.RingTimerReceiver
import com.lumian.morningup.core.alarm.ring.RingService
import com.lumian.morningup.core.model.engine.TimerKind

/** 알람 모듈이 주고받는 Intent 모양을 한 곳에 모아요. */
object AlarmIntents {
    const val ACTION_FIRE = "com.lumian.morningup.alarm.FIRE"
    const val ACTION_TIMER = "com.lumian.morningup.alarm.TIMER"
    const val ACTION_RESUME = "com.lumian.morningup.alarm.RESUME"
    const val EXTRA_ALARM_ID = "alarmId"
    const val EXTRA_TIMER_KIND = "timerKind"

    /** 이어가기([ACTION_RESUME])에 붙여요. 폰을 다시 켠 뒤라 울림 화면을 맨 앞으로 띄워야 해요(TSK-255). */
    const val EXTRA_AFTER_BOOT = "afterBoot"

    /** 상태 표시줄 알람 아이콘 → 앱. 이 ID의 편집 화면을 열어요. */
    const val EXTRA_EDIT_ALARM_ID = "com.lumian.morningup.extra.EDIT_ALARM_ID"

    /** 배터리 전날 밤 알림 → 앱. 나중용 권한 시트 PL2를 2단계로 열어요(필수가 꺼져 있으면 1단계). */
    const val EXTRA_OPEN_BATTERY_SHEET = "com.lumian.morningup.extra.OPEN_BATTERY_SHEET"

    /**
     * 우리 앱이 만든 알림에서 열었다는 표시(TSK-517). 첫 화면은 런처 입구라 다른 앱도 열 수 있어서,
     * [EXTRA_EDIT_ALARM_ID], [EXTRA_OPEN_BATTERY_SHEET]는 이 표시가 같이 있을 때만 받아요.
     * 값은 우리 앱이 만든 PendingIntent라 다른 앱은 만들 수 없어요(만든 앱 이름이 우리 앱인지로 확인). 보내지는 않아요.
     */
    const val EXTRA_INTERNAL_TOKEN = "com.lumian.morningup.extra.INTERNAL_TOKEN"
    private const val ACTION_INTERNAL_TOKEN = "com.lumian.morningup.alarm.INTERNAL_TOKEN"

    /** 울림 타이머는 한 칸뿐이라 요청 코드 하나를 계속 써요. 알람 ID(1부터)와 겹치지 않게 음수로 둬요. */
    const val TIMER_REQUEST_CODE = -1

    private const val FLAGS = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

    /** 알람 ID마다 다른 요청 코드라 같은 ID로 다시 예약하면 앞의 것을 바꿔요. */
    fun firePendingIntent(context: Context, alarmId: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        alarmId.toInt(),
        Intent(context, AlarmFireReceiver::class.java).setAction(ACTION_FIRE).putExtra(EXTRA_ALARM_ID, alarmId),
        FLAGS,
    )

    /** 종류를 Intent에 담아도 요청 코드가 같아서 늘 한 칸을 덮어써요. */
    fun timerPendingIntent(context: Context, kind: TimerKind?): PendingIntent = PendingIntent.getBroadcast(
        context,
        TIMER_REQUEST_CODE,
        Intent(context, RingTimerReceiver::class.java).setAction(ACTION_TIMER).apply {
            if (kind != null) putExtra(EXTRA_TIMER_KIND, kind.name)
        },
        FLAGS,
    )

    fun serviceIntent(context: Context, action: String): Intent =
        Intent(context, RingService::class.java).setAction(action)

    /** 알림에서 앱을 열 Intent에 우리 앱 표시를 붙여요. 편집 화면, 배터리 시트 값과 같이 써요. */
    fun markInternal(context: Context, intent: Intent): Intent = intent.putExtra(
        EXTRA_INTERNAL_TOKEN,
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(ACTION_INTERNAL_TOKEN).setPackage(context.packageName),
            PendingIntent.FLAG_IMMUTABLE,
        ),
    )

    /** 이 Intent가 우리 앱이 만든 알림에서 왔는지. 표시가 없거나, 다른 앱이 만든 것이거나, 읽다 실패하면 false예요. */
    fun isInternal(context: Context, intent: Intent?): Boolean {
        if (intent == null) return false
        return runCatching {
            IntentCompat.getParcelableExtra(intent, EXTRA_INTERNAL_TOKEN, PendingIntent::class.java)
                ?.creatorPackage == context.packageName
        }.getOrDefault(false)
    }

    fun timerKindOf(intent: Intent): TimerKind? =
        intent.getStringExtra(EXTRA_TIMER_KIND)?.let { name -> TimerKind.entries.firstOrNull { it.name == name } }
}
