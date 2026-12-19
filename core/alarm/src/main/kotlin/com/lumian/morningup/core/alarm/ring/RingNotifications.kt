package com.lumian.morningup.core.alarm.ring

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.view.Display
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import com.lumian.morningup.core.alarm.R
import com.lumian.morningup.core.alarm.receiver.MissionEscapeReceiver
import com.lumian.morningup.core.model.engine.RingPhase
import com.lumian.morningup.core.model.engine.RingSession
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/** 미션이 있는 알람인지. 쉬는 중, 미루기 알림 본문과 버튼이 달라요(문구 최종안 11-29). 세션이 없으면 있다고 봐요. */
val RingSession?.hasMission: Boolean get() = this?.plan?.missions?.isNotEmpty() != false

/** 울림 화면(app의 RingActivity)을 여는 Intent. app 모듈이 채워 넣어요. */
fun interface RingScreenIntentFactory {
    fun create(context: Context): Intent
}

/**
 * 울리는 중 알림과 놓친 알람 알림. 소리와 진동은 [AlarmSoundPlayer]가 직접 내니 알림 통로는 조용하게 둬요.
 * 울리는 중 알림은 잠금 화면 위에 울림 화면을 띄우는 전체 화면 Intent를 달아요.
 */
@Singleton
class RingNotifications @Inject constructor(
    @ApplicationContext private val context: Context,
    private val screenIntent: RingScreenIntentFactory,
    private val diagnostics: AlarmDiagnostics,
    private val escape: MissionEscapeStore,
) {
    private val manager = NotificationManagerCompat.from(context)

    /** 지금 올라가 있는 울림 알림(ID 1 또는 2)의 재료. 미션 비상구를 붙이거나 뗄 때 같은 내용으로 다시 올려요. */
    private data class Shown(
        val phase: RingPhase?,
        val endsAt: Long?,
        val hasMission: Boolean,
        val snoozed: Boolean = false,
    )

    @Volatile
    private var shown: Shown? = null

    fun ensureChannels() {
        val high = NotificationManager.IMPORTANCE_HIGH
        val ringing = NotificationChannel(CHANNEL_RINGING, text(R.string.channel_ringing), high)
            .apply {
                description = text(R.string.channel_ringing_description)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }
        // 울리는 중 상태 알림(앞 서비스, ID 1). 울림 화면이 이미 맨 앞에 떠 있으니 배너 없이 알림창에만 둬요.
        val status = NotificationChannel(
            CHANNEL_STATUS,
            text(R.string.channel_status),
            NotificationManager.IMPORTANCE_LOW,
        )
            .apply {
                description = text(R.string.channel_status_description)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        // 쉬는 중, W2 기다림 알림은 배너 없이 알림창에만 조용히 남겨요.
        val waiting = NotificationChannel(
            CHANNEL_WAITING,
            text(R.string.channel_waiting),
            NotificationManager.IMPORTANCE_LOW,
        )
            .apply { description = text(R.string.channel_waiting_description) }
        val normal = NotificationManager.IMPORTANCE_DEFAULT
        val missed = NotificationChannel(CHANNEL_MISSED, text(R.string.channel_missed), normal)
            .apply { description = text(R.string.channel_missed_description) }
        val alarmAudio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val fallback = NotificationChannel(CHANNEL_FALLBACK, text(R.string.channel_fallback), high).apply {
            description = text(R.string.channel_fallback_description)
            // 디버그 빌드는 음소거라 대신 울림 알림도 소리 없이 만들어요(이미 만든 채널은 기기에 남은 값을 써요).
            if (RingMute.MUTED) {
                setSound(null, null)
            } else {
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), alarmAudio)
            }
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }
        // 미션 비상구(결정 149): 소리, 진동 없는 조용한 알림이지만 바로 답장 버튼이 보이게 기본 중요도예요.
        val escape = NotificationChannel(CHANNEL_ESCAPE, text(R.string.channel_escape), normal).apply {
            description = text(R.string.channel_escape_description)
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannels(listOf(ringing, status, waiting, missed, fallback, escape))
    }

    /**
     * 앞 서비스 알림(ID 1). 울리는 동안 알림창에 조용히 남아요(배너, 전체 화면 없음).
     * 화면을 깨우는 일은 [openScreenNow]가 하고, 그게 막히면 [alertRinging]이 배너와 전체 화면으로 대신해요.
     */
    fun ringing(
        phase: RingPhase?,
        phaseEndsAt: Long? = null,
        hasMission: Boolean = true,
        snoozed: Boolean = false,
    ): Notification {
        ensureChannels()
        shown = Shown(phase, phaseEndsAt, hasMission, snoozed)
        if (isWaiting(phase)) return waiting(phase, phaseEndsAt, hasMission, snoozed)
        return ringBuilder(CHANNEL_STATUS, phase)
            .setOnlyAlertOnce(true)
            .withEscape(text(phaseText(phase)))
            .build()
    }

    /**
     * 미션 비상구가 열렸거나 닫혔거나 바뀌었어요. 지금 올라가 있는 울림 알림을 같은 내용으로 다시 올려 붙이거나 떼요.
     * 올라간 알림이 없으면(울림이 끝남) 아무것도 하지 않고 false예요.
     */
    fun refreshEscape(): Boolean {
        val now = shown ?: return false
        if (!manager.areNotificationsEnabled()) {
            diagnostics.record("escape_blocked", detail = "notifications_off")
            return false
        }
        showRinging(now.phase, now.endsAt, now.hasMission, now.snoozed)
        return true
    }

    /**
     * 미션 비상구(결정 149~151)가 열려 있으면 이 알림을 '미션을 못 하겠으면' 문으로 바꿔요(N8, ISS-042: 따로 알림으로 두면
     * 안드로이드가 앱 알림을 하나로 묶어 접어요). 결정 171로 알림 안 바로 답장 칸은 없애고, 누르면 M5 '미션 포기'
     * 화면이 열려요. 소리 없는 기본 중요도 통로로 바꿔 알림창 위쪽에 펼쳐 보이게 하고, 밀어서 지우면 받는 곳이 다시 올려요.
     * 문구는 N8 최종안(11-29): 제목 '미션을 포기하시겠어요?', 버튼 '미션 포기하기'(누르면 본문과 같은 M5 화면).
     */
    private fun NotificationCompat.Builder.withEscape(base: String): NotificationCompat.Builder {
        if (escape.current() == null) return this
        val first = text(R.string.escape_text)
        val open = PendingIntent.getActivity(
            context,
            REQUEST_ESCAPE_OPEN,
            screenIntent.create(context).putExtra(EXTRA_OPEN_ESCAPE, true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // 안드로이드 14부터는 밀어서 지울 수 없는 알림도 지워질 수 있어서, 지워지면 받는 곳이 같은 예문으로 다시 올려요.
        val dismissed = PendingIntent.getBroadcast(
            context,
            REQUEST_ESCAPE_DISMISSED,
            escapeIntent(MissionEscapeReceiver.ACTION_DISMISSED),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // 펼치면 지금 단계 글도 보여요.
        val body = listOf(first, "", base).joinToString("\n")
        return setChannelId(CHANNEL_ESCAPE)
            .setContentTitle(text(R.string.escape_title))
            .setContentText(first)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setOnlyAlertOnce(true)
            .setContentIntent(open)
            .setDeleteIntent(dismissed)
            .addAction(0, text(R.string.escape_action), open)
    }

    private fun escapeIntent(action: String) =
        Intent(context, MissionEscapeReceiver::class.java).setAction(action).setPackage(context.packageName)

    /**
     * 울림 화면을 바로 띄우지 못했거나 잠금 화면일 때만 올리는 깨우기 알림(ID 4).
     * 폰을 쓰는 중이면 위에서 배너로 내려오고, 잠금 화면이면 전체 화면 Intent로 울림 화면이 떠요.
     */
    @SuppressLint("MissingPermission")
    fun alertRinging(phase: RingPhase?) {
        ensureChannels()
        if (!manager.areNotificationsEnabled()) {
            // 알림이 꺼져 있으면 깨울 길이 없어요. 앱을 열면 홈이 울림 화면으로 보내요(ISS-188).
            diagnostics.record("ring_alert_blocked", detail = "notifications_off")
            return
        }
        val open = screenPendingIntent()
        // setSilent는 쓰지 않아요. 알림이 조용한 묶음에 들어가 전체 화면 Intent가 막혀요. 채널이 이미 조용해요.
        val notification = ringBuilder(CHANNEL_RINGING, phase)
            .setFullScreenIntent(open, true)
            .build()
        // 이미 떠 있는 알림을 고치기만 하면 꺼진 화면을 다시 깨우지 않아요. W2에 답하지 않아 바로 다시 울릴 때
        // 화면이 꺼진 채 소리만 났어요(11-17 시험 D). 지우고 새로 올려야 전체 화면 Intent가 다시 동작해요.
        manager.cancel(ALERT_NOTIFICATION_ID)
        manager.notify(ALERT_NOTIFICATION_ID, notification)
        diagnostics.record("ring_alert_posted", detail = phase?.name.orEmpty())
        watchAlert()
    }

    /**
     * ISS-071: 깨우기 알림(ID 4)은 상주 알림(ID 1)과 제목, 글이 같아 알림창에 같은 알림이 두 개로 보였어요.
     * 깨우기 알림은 화면을 띄우는 데만 쓰이니, 울림 화면이 맨 앞에 뜬 것을 보면 지워 하나만 남겨요.
     * 아직 안 떴으면(배너를 눌러야 열리면) 그대로 두고 조금 뒤 다시 봐요. 다시 울릴 때는 [alertRinging]이 새로 올려요(결정 73).
     */
    private val mainHandler = Handler(Looper.getMainLooper())
    private var alertChecks = 0
    private val alertCheck = object : Runnable {
        override fun run() {
            // ISS-189: 앱 홈이 맨 앞인 것만으로는 울림 화면이 뜬 게 아니에요. 울림 화면이 보일 때만 지워요.
            // 접힌 폰에서는 울림 화면이 꺼진 안쪽 화면에 떠 있으니 알림을 남겨요(ISS-236).
            if (ringScreenVisible() && mainDisplayOn()) {
                manager.cancel(ALERT_NOTIFICATION_ID)
                diagnostics.record("ring_alert_cleared", detail = "screen_in_front checks=$alertChecks")
            } else if (++alertChecks < ALERT_MAX_CHECKS) {
                mainHandler.postDelayed(this, ALERT_CHECK_MILLIS)
            }
        }
    }

    /**
     * ISS-236: 접는 폰을 접은 채 울리면 울림 화면은 안쪽 화면에 열려서 커버 화면에서는 안 보여요. 화면 열기가 성공한 데다
     * 폰이 잠겨 있지 않으면 깨우기 알림도 안 올려서, 커버 화면에 아무 안내가 없었어요. 안쪽 화면이 꺼져 있으면
     * 깨우기 알림을 올려요. 이미 떠 있으면 그대로 둬요.
     */
    fun alertIfMainDisplayOff(phase: RingPhase?) {
        if (mainDisplayOn() || manager.activeNotifications.any { it.id == ALERT_NOTIFICATION_ID }) return
        diagnostics.record("main_display_off", detail = phase?.name.orEmpty())
        alertRinging(phase)
    }

    private fun watchAlert() {
        mainHandler.removeCallbacks(alertCheck)
        alertChecks = 0
        mainHandler.postDelayed(alertCheck, ALERT_CHECK_MILLIS)
    }

    private fun stopWatchingAlert() = mainHandler.removeCallbacks(alertCheck)

    private fun ringBuilder(channel: String, phase: RingPhase?): NotificationCompat.Builder {
        val title = when (phase) {
            RingPhase.WakeCheckAsking -> R.string.wake_check_title
            RingPhase.RecheckAsking -> R.string.recheck_title
            else -> R.string.ring_title
        }
        return NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(text(title))
            .setContentText(text(phaseText(phase)))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(screenPendingIntent())
    }

    private fun screenPendingIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        screenIntent.create(context),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * 쉬는 중이나 W2 기다림 알림. 울리는 게 아니라서 제목을 따로 두고, 배너 없는 조용한 통로를 써요.
     * 쉬는 중(N10)이면 제목에 다시 울릴 시각을 적고, 누르면 울림 화면을 열어 지금 끌 수 있게 해요(결정 70).
     * W1 해제 뒤 기다림은 할 일이 없는 울림 화면 대신 앱 홈을 열어요.
     * 미루기로 쉬는 중([snoozed], N5)이면 '알람을 미뤘어요'에 '지금 미션 하기'(미션 없으면 '알람 해제') 버튼과
     * 줄어드는 시계를 달아요(결정 195, 219). 누르면 같은 울림 화면이에요.
     */
    private fun waiting(phase: RingPhase?, phaseEndsAt: Long?, hasMission: Boolean, snoozed: Boolean): Notification {
        if (phase == RingPhase.AwaitingRecheck) return recheckWaiting(phaseEndsAt)
        val resting = phase == RingPhase.Resting
        val target = if (resting) {
            screenIntent.create(context).putExtra(EXTRA_FROM_REST, true)
        } else {
            context.packageManager.getLaunchIntentForPackage(context.packageName)
        }
        val open = target?.let {
            PendingIntent.getActivity(context, 1, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val snoozing = resting && snoozed
        val title = when {
            snoozing -> text(R.string.snoozed_title)
            resting && phaseEndsAt != null -> context.getString(R.string.resting_title_at, clock12(phaseEndsAt))
            resting -> text(R.string.resting_title)
            else -> text(R.string.waiting_title)
        }
        // W1 기다림은 '오전 6:43에 다시 잠들었는지 확인할게요'에 줄어드는 시계를 같이 달아요(TSK-285, W2-1과 같은 모양).
        val wakeCheckAt = phaseEndsAt?.takeIf { phase == RingPhase.AwaitingWakeCheck }
        val body = when {
            snoozing && phaseEndsAt != null -> context.getString(
                if (hasMission) R.string.snoozed_text else R.string.snoozed_text_no_mission,
                clock12(phaseEndsAt),
            )
            resting -> text(if (hasMission) R.string.ring_text_resting else R.string.ring_text_resting_no_mission)
            wakeCheckAt != null -> context.getString(R.string.ring_text_waiting, clock12(wakeCheckAt))
            else -> text(phaseText(phase))
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_WAITING)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(open)
            .withEscape(body)
        val countdownTo = wakeCheckAt ?: phaseEndsAt?.takeIf { snoozing }
        if (countdownTo != null) {
            builder.setWhen(countdownTo).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        }
        if (snoozing && open != null) {
            val label = if (hasMission) R.string.snoozed_action_mission else R.string.snoozed_action_dismiss
            builder.addAction(0, text(label), open)
        }
        // W1 기다림에는 '재확인 해제' 버튼을 달아 W4를 열어요(TSK-266). 본문을 누르면 앱 홈 그대로예요.
        if (phase == RingPhase.AwaitingWakeCheck) builder.addReleaseAction()
        return builder.build()
    }

    /** W4 재확인 해제 화면을 여는 길(TSK-266). 알림에서 바로 끝내지 않고 10초 누르기 화면을 거쳐요. */
    private fun releasePendingIntent(): PendingIntent = PendingIntent.getActivity(
        context,
        REQUEST_RELEASE_OPEN,
        screenIntent.create(context).putExtra(EXTRA_OPEN_RELEASE, true),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun NotificationCompat.Builder.addReleaseAction(): NotificationCompat.Builder =
        addAction(0, text(R.string.recheck_release_action), releasePendingIntent())

    /**
     * W2 '일어났어요' 뒤 W3를 기다리는 동안의 조용한 알림 W2-1(결정 145 9번). 제목 '아직 깨어 계시죠?', 본문
     * '오전 6:43에 다시 잠들었는지 한 번 더 확인할게요…'에 줄어드는 시계를 달아요. 여러 번 묻기(결정 176)도 기다리는
     * 시간이 정해져 있어 같은 모양이에요. 본문과 동작 버튼 '재확인 해제' 모두 W4를 열어요(TSK-266).
     */
    private fun recheckWaiting(askAt: Long?): Notification {
        val open = releasePendingIntent()
        val body = askAt?.let { context.getString(R.string.recheck_waiting_text, clock12(it)) }
            ?: text(R.string.ring_text_recheck_waiting)
        val builder = NotificationCompat.Builder(context, CHANNEL_WAITING)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(text(R.string.recheck_waiting_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(open)
            .addReleaseAction()
        if (askAt != null) {
            builder.setWhen(askAt).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        }
        return builder.build()
    }

    /** 12시간제 시각. 예: 오전 6:43. */
    private fun clock12(millis: Long): String {
        val at = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
        val template = if (at.hour < NOON) R.string.clock_am else R.string.clock_pm
        return context.getString(template, at.format(DateTimeFormatter.ofPattern("h:mm")))
    }

    /**
     * 울리는 단계면 앞 서비스 알림(ID 1)을 고치고, 쉬는 중이나 W2 기다림이면 다른 ID(2)로 알림만 남겨요.
     * 다시 울릴 때 ID 1이 새 알림으로 올라와야 잠금 화면 위로 울림 화면이 떠요.
     */
    @SuppressLint("MissingPermission")
    fun showRinging(
        phase: RingPhase?,
        phaseEndsAt: Long? = null,
        hasMission: Boolean = true,
        snoozed: Boolean = false,
    ) {
        if (!manager.areNotificationsEnabled()) {
            diagnostics.record("notifications_disabled")
            return
        }
        // 깨우기 알림은 울림(D0)이나 W2 동안만 남기고, 미션을 시작하거나 쉬면 지워요.
        if (phase != RingPhase.Ringing && phase?.isAsking != true) {
            stopWatchingAlert()
            manager.cancel(ALERT_NOTIFICATION_ID)
        }
        if (isWaiting(phase)) {
            manager.notify(WAITING_NOTIFICATION_ID, ringing(phase, phaseEndsAt, hasMission, snoozed))
        } else {
            manager.cancel(WAITING_NOTIFICATION_ID)
            manager.notify(RING_NOTIFICATION_ID, ringing(phase))
        }
    }

    fun cancelRinging() {
        shown = null
        stopWatchingAlert()
        manager.cancel(RING_NOTIFICATION_ID)
        manager.cancel(ESCAPE_NOTIFICATION_ID)
        manager.cancel(WAITING_NOTIFICATION_ID)
        manager.cancel(ALERT_NOTIFICATION_ID)
    }

    /**
     * 마지막 수단: 울림 서비스를 띄우지 못했을 때 알림 소리(폰 기본 알람음)와 전체 화면 Intent로 깨워요.
     * 알람 소리 통로를 쓰는 별도 채널이라 무음 모드에서도 들려요.
     */
    @SuppressLint("MissingPermission")
    fun fallbackAlert() {
        ensureChannels()
        val open = PendingIntent.getActivity(
            context,
            0,
            screenIntent.create(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_FALLBACK)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(text(R.string.ring_title))
            .setContentText(text(R.string.ring_text_ringing))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(open)
            .setFullScreenIntent(open, true)
            .setAutoCancel(true)
            .build()
            .apply { flags = flags or Notification.FLAG_INSISTENT }
        if (manager.areNotificationsEnabled()) manager.notify(FALLBACK_NOTIFICATION_ID, notification)
    }

    /**
     * 알림만으로는 울림 화면이 안 뜨는 경우가 있어요(폰을 쓰는 중이면 위에서 내려오는 알림만, 일부 기기는 잠금 화면에서도).
     * 화면을 켜고, '다른 앱 위에 표시'가 허용돼 있거나 우리 앱이 맨 앞이면 울림 화면을 바로 맨 앞에 띄워요.
     * 막히면 알림이 그대로 대신해요.
     */
    @Suppress("DEPRECATION")
    fun openScreenNow(): Boolean {
        val power = context.getSystemService(PowerManager::class.java)
        val screenOff = power?.isInteractive == false
        power?.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "morningup:ring_screen",
        )?.acquire(SCREEN_WAKE_MILLIS)
        // ISS-070: 우리 앱 화면이 맨 앞이면 '다른 앱 위에 표시' 없이도 화면을 띄울 수 있어요. 전에는 이 권한만 봐서
        // 앱 홈을 연 채 울리거나 W2 대답 시간이 지나 다시 울려도 알림만 남고 2분 뒤 놓친 알람이 됐어요.
        val front = appInFront()
        if (!Settings.canDrawOverlays(context) && !front) {
            diagnostics.record("screen_open_skipped", detail = "no_overlay")
            return false
        }
        // 위 깨우기 잠금은 폰이 '화면 켜기' 권한이 없다고 거절해요(targetSdk 34부터). 그래서 화면은 울림 화면의
        // turnScreenOn이 켜는데, 이건 화면이 새로 열릴 때만 동작해요. W2에 답하지 않아 다시 울릴 때는 화면이 이미
        // 열려 있어서 꺼진 채 소리만 났어요(11-17 시험 D). 화면이 꺼져 있으면 울림 화면을 닫고 새로 열어요(결정 73).
        val intent = screenIntent.create(context)
        if (screenOff) intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
        return try {
            context.startActivity(intent)
            diagnostics.record("screen_opened", detail = listOfNotNull("fresh".takeIf { screenOff }, "front".takeIf { front }).joinToString(" "))
            true
        } catch (e: RuntimeException) {
            diagnostics.record("screen_open_failed", detail = e.javaClass.simpleName)
            false
        }
    }

    /** 울림 화면(RingActivity)이 지금 보이는지(ISS-189). 시험에서 바꿔 끼워요. */
    internal var ringScreenVisible: () -> Boolean = { RingScreenPresence.visible }

    /** 기본(안쪽) 화면이 켜져 있는지. 접는 폰을 접으면 꺼져요. 모르면 켜진 것으로 봐요. 시험에서 바꿔 끼워요. */
    internal var mainDisplayOn: () -> Boolean = {
        val state = context.getSystemService(DisplayManager::class.java)?.getDisplay(Display.DEFAULT_DISPLAY)?.state
        state == null || state == Display.STATE_ON || state == Display.STATE_UNKNOWN
    }

    /** 우리 앱 화면이 지금 맨 앞(사용자가 보는 중)인지. 울림 서비스만 돌 때는 맨 앞이 아니에요. 시험에서 바꿔 끼워요. */
    internal var appInFront: () -> Boolean = {
        val info = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(info)
        info.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }

    /**
     * 쉬기 시작할 때 화면 아래 짧은 안내(결정 70). 화면이 켜져 있을 때만 보여요.
     * 예: '3분 뒤 2번째 알람이 울려요'. 끌 때까지 울리는 알람은 번째를 빼요.
     */
    fun restToast(minutes: Int, nextNumber: Int?) {
        val message = if (nextNumber != null) {
            context.getString(R.string.rest_toast_numbered, minutes, nextNumber)
        } else {
            context.getString(R.string.rest_toast, minutes)
        }
        Handler(Looper.getMainLooper()).post { Toast.makeText(context, message, Toast.LENGTH_LONG).show() }
    }

    /** 안드로이드 14부터 사용자가 전체 화면 알림 권한을 끌 수 있어요. 꺼져 있으면 잠금 화면 위로 울림 화면이 안 떠요. */
    fun canShowFullScreen(): Boolean = manager.canUseFullScreenIntent()

    private fun isWaiting(phase: RingPhase?) =
        phase == RingPhase.Resting || phase == RingPhase.AwaitingWakeCheck || phase == RingPhase.AwaitingRecheck

    /** 놓친 까닭: 아무도 안 끔, 폰이 꺼져 있었음, 앱이 강제로 닫혀 있었음(TSK-177 답 6). */
    enum class MissedReason { Ignored, PoweredOff, AppClosed }

    @SuppressLint("MissingPermission")
    fun missed(alarmId: Long, time: LocalTime, reason: MissedReason) {
        ensureChannels()
        if (!manager.areNotificationsEnabled()) return
        val label = time.format(DateTimeFormatter.ofPattern("H:mm"))
        val template = when (reason) {
            MissedReason.Ignored -> R.string.missed_text_ignored
            MissedReason.PoweredOff -> R.string.missed_text_powered_off
            MissedReason.AppClosed -> R.string.missed_text_app_closed
        }
        val body = context.getString(template, label)
        val notification = NotificationCompat.Builder(context, CHANNEL_MISSED)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(text(R.string.missed_title))
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openHome())
            .setGroup(GROUP_MISSED)
            .build()
        manager.notify(MISSED_NOTIFICATION_BASE + alarmId.toInt(), notification)
    }

    /** 강제 종료 흔적(TSK-177 답 6, 시안 N2). 앱을 다시 열어 알람을 다시 맞춘 뒤 한 번 띄워요. */
    @SuppressLint("MissingPermission")
    fun forceStopped() {
        ensureChannels()
        if (!manager.areNotificationsEnabled()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_MISSED)
            .setSmallIcon(R.drawable.ic_alarm_clock)
            .setContentTitle(text(R.string.force_stopped_title))
            .setContentText(text(R.string.force_stopped_text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openHome())
            .setGroup(GROUP_MISSED)
            .build()
        manager.notify(FORCE_STOPPED_NOTIFICATION_ID, notification)
    }

    /**
     * 놓친 알람, 강제 종료 알림을 누르면 앱 홈을 열어요(TSK-222, research/O-notifications 4절).
     * 이 알림들은 [GROUP_MISSED]로 따로 묶어, 울리는 중 알림(미션 포기 문)과 안드로이드가 한 묶음으로 접지 않게 해요.
     */
    private fun openHome(): PendingIntent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(
                context,
                REQUEST_MISSED_OPEN,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

    private fun phaseText(phase: RingPhase?): Int = when (phase) {
        null, RingPhase.Ringing -> R.string.ring_text_ringing
        RingPhase.InMission -> R.string.ring_text_mission
        RingPhase.Resting -> R.string.ring_text_resting
        RingPhase.AwaitingWakeCheck -> R.string.ring_text_waiting_unknown
        RingPhase.WakeCheckAsking -> R.string.ring_text_wake_check
        RingPhase.AwaitingRecheck -> R.string.ring_text_recheck_waiting
        RingPhase.RecheckAsking -> R.string.ring_text_recheck
    }

    private fun text(id: Int) = context.getString(id)

    companion object {
        const val CHANNEL_RINGING = "ringing"
        const val CHANNEL_STATUS = "ring_status"
        const val CHANNEL_WAITING = "waiting"
        const val CHANNEL_MISSED = "missed"
        const val CHANNEL_FALLBACK = "ringing_fallback"
        const val CHANNEL_ESCAPE = "mission_escape"

        /** 쉬는 중 알림을 눌러 울림 화면을 열었다는 표시. 쉬는 동안에도 울림 화면을 보여 줘요. */
        const val EXTRA_FROM_REST = "from_rest"

        /** W3 기다림 알림이나 홈 띠를 눌러 W3를 미리 열었다는 표시(결정 145). */
        const val EXTRA_OPEN_RECHECK = "open_recheck"

        /** 홈 띠 '해제'나 기다림 알림 '재확인 해제'로 W4 재확인 해제 화면을 열어요(TSK-266). */
        const val EXTRA_OPEN_RELEASE = "open_release"

        /** 미션 비상구 알림을 눌러 M5 '미션 포기'를 열어요(결정 171). */
        const val EXTRA_OPEN_ESCAPE = "open_escape"
        const val RING_NOTIFICATION_ID = 1
        const val WAITING_NOTIFICATION_ID = 2
        private const val FALLBACK_NOTIFICATION_ID = 3
        private const val ALERT_NOTIFICATION_ID = 4

        /**
         * 예전 따로 띄우던 미션 비상구 알림(지금은 울림 알림에 붙여요, ISS-042)과, 써서 끈 뒤 3초 보이는 '알람을 껐어요'(결정 149).
         */
        const val ESCAPE_NOTIFICATION_ID = 5
        const val ESCAPE_DONE_NOTIFICATION_ID = 6
        private const val FORCE_STOPPED_NOTIFICATION_ID = 7
        private const val MISSED_NOTIFICATION_BASE = 1000
        private const val SCREEN_WAKE_MILLIS = 10_000L

        /** 울림 화면이 떴는지 보는 간격과 횟수(ISS-071). 한 번 울리는 2분 동안 봐요. */
        internal const val ALERT_CHECK_MILLIS = 3_000L
        private const val ALERT_MAX_CHECKS = 40
        private const val NOON = 12
        private const val REQUEST_ESCAPE_OPEN = 50
        private const val REQUEST_ESCAPE_DISMISSED = 51
        private const val REQUEST_MISSED_OPEN = 52
        private const val REQUEST_RELEASE_OPEN = 53

        /** 놓친 알람과 강제 종료 알림 묶음 이름. 울림 알림과 따로 보이게 해요(TSK-222). */
        private const val GROUP_MISSED = "missed"
    }
}
