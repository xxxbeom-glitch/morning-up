package com.lumian.morningup.core.alarm.ring

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.edit
import com.lumian.morningup.core.alarm.AlarmDiagnostics
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 설정 > 소리 '이어폰, 블루투스로 울리기'(TSK-276 3절, TSK-287). 처음 꺼짐 = 지금 동작 그대로(길을 정하지 않아요).
 * 켜면 울리기 시작할 때마다 연결된 유선, 블루투스 이어폰을 찾아 그쪽으로만 울리고, 없으면 폰 스피커예요.
 * 안전장치([SpeakerFallback]): 다시 울림 두 번째부터는 연결과 상관없이 폰 스피커로 울리고, 마지막 울림은 이어폰으로
 * 시작해도 잠시 뒤 폰 스피커로 바꿔요(ISS-063). 울리는 도중 이어폰이 끊겨도 폰 스피커로 바꿔요(ISS-232).
 *
 * ISS-232: 알람 소리 통로(USAGE_ALARM)는 이어폰이 꽂혀 있으면 안드로이드가 이어폰과 폰 스피커 둘 다로 내보내서,
 * 이어폰으로만 울릴 때는 미디어 통로(USAGE_MEDIA)로 열어요([RingRoute]). 미디어 볼륨이 0이면 이어폰에서 소리가 안
 * 나니 울리는 동안 알람 볼륨과 같은 비율로 맞추고 끝나면 돌려놔요. 도중에 이어폰이 끊기면 같은 이어폰이 다시
 * 연결될 때 돌려놔요. W2, W3 알림음([ChimePlayer])도 같은 규칙이에요.
 */
@Singleton
class AlarmOutputRoute @Inject constructor(
    @ApplicationContext private val context: Context,
    private val diagnostics: AlarmDiagnostics,
) {
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private val prefs by lazy { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    private val enabledState by lazy { MutableStateFlow(prefs.getBoolean(KEY_ENABLED, false)) }
    private val audio: AudioManager? get() = context.getSystemService(AudioManager::class.java)

    val enabled: StateFlow<Boolean> get() = enabledState.asStateFlow()

    fun setEnabled(on: Boolean) {
        prefs.edit { putBoolean(KEY_ENABLED, on) }
        enabledState.value = on
    }

    /** 이번 울림의 길과, 이어폰으로 울릴 때 고른 이어폰 장치. */
    class Decision(val route: RingRoute, val earphone: AudioDeviceInfo?)

    /**
     * 이번 울림을 낼 길을 정해요. [restsDone]은 이 울림 세션에서 다시 울림 사이에 쉰 횟수, [lastRing]은
     * 이번 울림이 끝나면 놓친 알람이 되는지, [forceSpeaker]는 이어폰으로 울리다 스피커로 바꾸는 중인지예요.
     */
    fun decide(restsDone: Int, lastRing: Boolean, forceSpeaker: Boolean = false): Decision {
        val enabled = routable()
        val earphone = if (enabled) earphone() else null
        val route = if (forceSpeaker && enabled) {
            RingRoute.Speaker
        } else {
            RingRoute.choose(enabled, earphone != null, restsDone, lastRing)
        }
        return Decision(route, earphone.takeIf { route is RingRoute.Earphone })
    }

    /** W2, W3 알림음과 미리듣기의 길. 설정이 켜져 있고 이어폰이 있을 때만 이어폰으로, 아니면 지금처럼이에요. */
    fun decideEarphoneOnly(): Decision {
        val earphone = if (routable()) earphone() else null
        val route = RingRoute.earphoneOnly(routable(), earphone != null)
        return Decision(route, earphone.takeIf { route is RingRoute.Earphone })
    }

    private fun routable() = enabledState.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    private fun outputs(): List<AudioDeviceInfo> =
        audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.toList().orEmpty()

    /**
     * 이어폰 장치. 안드로이드 13부터는 지금 미디어 소리가 실제로 나가는 장치에서만 골라요(ISS-232 S24+: 연결 목록에만
     * 있고 쓰이지 않는 블루투스 항목을 고르면 소리가 엉뚱한 데로 갈 수 있어요). 그 전에는 연결된 장치 목록에서 골라요.
     */
    private fun earphone(): AudioDeviceInfo? {
        val active = activeMediaDevices()
        val pool = if (EarphonePick.useActive(active.map { it.type })) active else outputs()
        return EarphonePick.indexOf(pool.map { it.type })?.let(pool::get)
    }

    private fun activeMediaDevices(): List<AudioDeviceInfo> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return emptyList()
        return runCatching { audio?.getAudioDevicesForAttributes(MEDIA) }.getOrNull().orEmpty()
    }

    /** [route]로 울릴 때 쓸 소리 속성. 이어폰으로만 울릴 때 말고는 지금까지처럼 알람 소리 통로예요. */
    fun attributesFor(route: RingRoute): AudioAttributes = if (route is RingRoute.Earphone) MEDIA else ALARM

    /** [player]를 [decision]의 장치로 보내요. 처음 꺼짐([RingRoute.System])이면 아무것도 안 해요. */
    fun applyTo(player: MediaPlayer, decision: Decision, restsDone: Int, lastRing: Boolean) {
        if (decision.route == RingRoute.System || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val target = decision.earphone ?: speaker()
        val ok = target != null && runCatching { player.setPreferredDevice(target) }.getOrDefault(false)
        val switchAfter = (decision.route as? RingRoute.Earphone)?.speakerAfterMillis
        diagnostics.record(
            "sound_route",
            detail = "route=${decision.route.javaClass.simpleName} type=${target?.type} rests=$restsDone " +
                "last=$lastRing ok=$ok speaker_after=${switchAfter ?: "-"}",
        )
    }

    private fun speaker(): AudioDeviceInfo? = audio?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        ?.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }

    /** 진단 기록 한 줄(미리듣기처럼 Hilt 밖에서 쓰는 쪽). */
    fun note(event: String, detail: String = "") = diagnostics.record(event, detail = detail)

    /**
     * 소리를 내는 동안의 소리 초점과 이어폰 볼륨(ISS-232 S24+). 소리를 열기 전에 [begin]으로 시작해 끝나면 [Session.end].
     * - 소리 초점(AUDIOFOCUS_GAIN_TRANSIENT)을 받아 다른 앱 음악을 잠시 멈추게 하고, 끝나면 놓아서 음악이 이어지게 해요.
     *   알람 앱이 보통 쓰는 잠깐 초점이에요. EXCLUSIVE는 음성 인식, 녹음용이라 쓰지 않아요. 초점을 못 받아도(통화 중 등)
     *   알람은 그대로 울려요.
     * - 이어폰으로 울릴 때는 음악이 멈출 틈([FOCUS_SETTLE_MILLIS])을 둔 뒤 미디어 볼륨을 맞춰요. 전에는 초점 없이 바로
     *   올려서 듣던 노래만 커지고 벨소리가 묻혔어요.
     * - 알람 통로(스피커)로 울릴 때도 같은 초점 규칙이에요.
     */
    fun begin(decision: Decision, label: String): Session = Session(decision, label)

    inner class Session internal constructor(private val decision: Decision, private val label: String) {
        private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributesFor(decision.route))
            .setOnAudioFocusChangeListener(
                { change -> diagnostics.record("audio_focus_change", detail = "$label $change") },
                mainHandler,
            )
            .build()
        private var held = false
        private var ended = false
        private val holdLater = Runnable { holdNow() }

        init {
            val result = runCatching { audio?.requestAudioFocus(focus) }.getOrNull()
            val routeName = decision.route.javaClass.simpleName
            diagnostics.record("audio_focus", detail = "$label route=$routeName result=$result")
            if (decision.earphone != null) mainHandler.postDelayed(holdLater, FOCUS_SETTLE_MILLIS)
        }

        private fun holdNow() {
            synchronized(this@AlarmOutputRoute) {
                val earphone = decision.earphone
                if (ended || held || earphone == null) return
                holdMediaVolume(earphone)
                held = true
            }
        }

        /** 볼륨을 돌려놓은 뒤 초점을 놓아요(음악이 원래 크기로 이어지게). 여러 번 불러도 한 번만 해요. */
        fun end() {
            synchronized(this@AlarmOutputRoute) {
                if (ended) return
                ended = true
                mainHandler.removeCallbacks(holdLater)
                if (held) {
                    held = false
                    releaseMediaVolume()
                }
                runCatching { audio?.abandonAudioFocusRequest(focus) }
            }
        }
    }

    private val book by lazy { MediaVolumeBook(loadPending()) }
    private var reconnectWatch: AudioDeviceCallback? = null

    /**
     * 이어폰 [device]로 울리는 동안 미디어 볼륨을 알람 볼륨과 같은 비율로 맞춰요. 잡은 쪽마다 [releaseMediaVolume]으로
     * 놓아요. 끊긴 채 돌려놓지 못한 볼륨이 이 이어폰 것이면 그 값을 원래 값으로 써요([MediaVolumeBook]).
     */
    @Synchronized
    fun holdMediaVolume(device: AudioDeviceInfo) {
        val a = audio ?: return
        val current = a.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = EarphonePick.mediaVolumeFor(
            alarm = a.getStreamVolume(AudioManager.STREAM_ALARM),
            alarmMax = a.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            mediaMax = a.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
        )
        val to = book.hold(keyOf(device), current, target)
        savePending()
        if (to == null) return
        runCatching { a.setStreamVolume(AudioManager.STREAM_MUSIC, to, 0) }
            .onSuccess { diagnostics.record("earphone_volume", detail = "$current->$to") }
            .onFailure {
                book.holdFailed()
                diagnostics.record("earphone_volume_failed", detail = it.javaClass.simpleName)
            }
    }

    /**
     * 맞춰 둔 미디어 볼륨을 돌려놔요. 울리는 동안 사용자가 직접 바꿨으면 그 값을 그대로 둬요. 그 이어폰이 끊겼으면
     * 폰 스피커 볼륨은 건드리지 않고, 같은 이어폰이 다시 연결될 때 돌려놔요.
     */
    @Synchronized
    fun releaseMediaVolume() {
        val a = audio ?: return
        val key = book.held?.key
        val connected = key != null && outputs().any { keyOf(it) == key }
        val to = book.release(connected, a.getStreamVolume(AudioManager.STREAM_MUSIC))
        if (to != null) {
            runCatching { a.setStreamVolume(AudioManager.STREAM_MUSIC, to, 0) }
            diagnostics.record("earphone_volume_restored", detail = "->$to")
        }
        savePending()
    }

    /** 끊긴 이어폰 볼륨이 남았으면 다시 연결될 때를 기다려요. 남은 게 없으면 기다리지 않아요. */
    private fun updateReconnectWatch() {
        val pending = book.pending
        if (pending == null) {
            reconnectWatch?.let { audio?.unregisterAudioDeviceCallback(it) }
            reconnectWatch = null
            return
        }
        if (reconnectWatch != null) return
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                val key = book.pending?.key ?: return
                if (addedDevices.any { keyOf(it) == key }) {
                    // 연결 직후에는 소리 길이 아직 바뀌는 중이라 잠시 뒤 그 이어폰 볼륨을 읽어요.
                    mainHandler.postDelayed({ restoreReconnected(key) }, RECONNECT_SETTLE_MILLIS)
                }
            }
        }
        reconnectWatch = callback
        audio?.registerAudioDeviceCallback(callback, mainHandler)
        diagnostics.record("earphone_volume_pending", detail = "${pending.to}->${pending.from}")
    }

    @Synchronized
    private fun restoreReconnected(key: String) {
        val a = audio ?: return
        if (outputs().none { keyOf(it) == key }) return
        val to = book.onConnected(key, a.getStreamVolume(AudioManager.STREAM_MUSIC))
        if (to != null) {
            runCatching { a.setStreamVolume(AudioManager.STREAM_MUSIC, to, 0) }
            diagnostics.record("earphone_volume_restored", detail = "reconnected ->$to")
        }
        savePending()
    }

    private fun keyOf(device: AudioDeviceInfo): String {
        val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) device.address else ""
        return "${device.type}:$address"
    }

    private fun loadPending(): MediaVolumeBook.Held? {
        val key = prefs.getString(KEY_PENDING_KEY, null) ?: return null
        return MediaVolumeBook.Held(key, prefs.getInt(KEY_PENDING_FROM, 0), prefs.getInt(KEY_PENDING_TO, 0))
    }

    /** 끊긴 이어폰 볼륨은 앱이 다시 켜져도 남게 저장하고, 다시 연결될 때를 기다려요. */
    private fun savePending() {
        val pending = book.pending
        prefs.edit {
            if (pending == null) {
                remove(KEY_PENDING_KEY)
                remove(KEY_PENDING_FROM)
                remove(KEY_PENDING_TO)
            } else {
                putString(KEY_PENDING_KEY, pending.key)
                putInt(KEY_PENDING_FROM, pending.from)
                putInt(KEY_PENDING_TO, pending.to)
            }
        }
        updateReconnectWatch()
    }

    private var watcher: AudioDeviceCallback? = null

    /** 울리는 도중 [device]가 끊기면 [onGone]을 불러요(ISS-232: 끊기면 폰 스피커로). */
    @Synchronized
    fun watchDisconnect(device: AudioDeviceInfo, handler: Handler, onGone: () -> Unit) {
        unwatch()
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                if (removedDevices.any { it.id == device.id }) {
                    diagnostics.record("earphone_disconnected", detail = "type=${device.type}")
                    onGone()
                }
            }
        }
        watcher = callback
        audio?.registerAudioDeviceCallback(callback, handler)
    }

    @Synchronized
    fun unwatch() {
        watcher?.let { audio?.unregisterAudioDeviceCallback(it) }
        watcher = null
    }

    companion object {
        /** Hilt 밖(화면의 미리듣기)에서 앱 하나뿐인 [AlarmOutputRoute]를 꺼내요. Hilt 앱이 아니면(일부 시험) null이에요. */
        fun from(context: Context): AlarmOutputRoute? = runCatching {
            EntryPointAccessors.fromApplication(context.applicationContext, OutputRouteEntryPoint::class.java)
                .alarmOutputRoute()
        }.getOrNull()

        private const val PREFS = "alarm_output"
        private const val KEY_ENABLED = "external_output"
        private const val KEY_PENDING_KEY = "earphone_volume_key"
        private const val KEY_PENDING_FROM = "earphone_volume_from"
        private const val KEY_PENDING_TO = "earphone_volume_to"
        private const val RECONNECT_SETTLE_MILLIS = 1_500L

        /** 초점을 받은 뒤 다른 앱 음악이 멈출 때까지 기다렸다가 이어폰 볼륨을 맞춰요. */
        const val FOCUS_SETTLE_MILLIS = 400L

        /** 알람 소리 통로: 무음 모드와 미디어 볼륨에 상관없이 들려요. 이어폰이 꽂혀 있으면 스피커로도 나와요. */
        val ALARM: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        /** 미디어 통로: 이어폰이 연결돼 있으면 이어폰으로만 나와요(ISS-232). */
        private val MEDIA: AudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface OutputRouteEntryPoint {
    fun alarmOutputRoute(): AlarmOutputRoute
}

/**
 * 벨소리, 볼륨 미리듣기의 소리 길(ISS-232). '이어폰, 블루투스로 울리기'가 켜져 있고 이어폰이 연결돼 있으면 이어폰으로만
 * 들려주고, 그동안 미디어 볼륨을 알람 볼륨 비율로 맞췄다가 [stopped]에서 돌려놔요. 그 밖에는 지금처럼 알람 소리 통로예요.
 * 어느 길이든 들려주는 동안 소리 초점을 받아 다른 앱 음악을 멈추게 해요([AlarmOutputRoute.begin]).
 * 이 설정은 알람마다가 아니라 앱 전체에 하나예요(설정 > 소리).
 */
class PreviewOutput(context: Context, private val route: AlarmOutputRoute? = AlarmOutputRoute.from(context)) {
    private var session: AlarmOutputRoute.Session? = null

    /** 미리듣기를 열 때 길을 정해요. [MediaPlayer.prepare] 전에 [attributes]를 써요. */
    fun decide(): AlarmOutputRoute.Decision =
        route?.decideEarphoneOnly() ?: AlarmOutputRoute.Decision(RingRoute.System, null)

    fun attributes(decision: AlarmOutputRoute.Decision): AudioAttributes =
        route?.attributesFor(decision.route) ?: AlarmOutputRoute.ALARM

    /** 준비한 소리를 [MediaPlayer.start] 하기 바로 전에 불러요. 초점을 받고 이어폰을 골라요. */
    fun begin(player: MediaPlayer, decision: AlarmOutputRoute.Decision, label: String) {
        val r = route ?: return
        session?.end()
        session = r.begin(decision, label)
        r.applyTo(player, decision, restsDone = 0, lastRing = false)
    }

    /** 미리듣기를 열지 못했을 때 기록을 남겨요(ISS-232: 소리가 안 났는지 알 수 있게). */
    fun failed(label: String, error: Throwable?) {
        route?.note("preview_failed", "$label ${error?.javaClass?.simpleName}")
        stopped()
    }

    /** 미리듣기가 멈추거나 끝나면 맞춘 볼륨을 돌려놓고 초점을 놓아요. */
    fun stopped() {
        session?.end()
        session = null
    }
}
